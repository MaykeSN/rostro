package app.rostro.feature.recognize.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rostro.core.camera.CameraHub
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.data.contract.IRecognitionLog
import app.rostro.core.data.model.Person
import app.rostro.core.ml.pipeline.FacePipeline
import app.rostro.core.ml.pipeline.PipelineFactory
import app.rostro.core.ml.store.ModelStore
import app.rostro.core.recognition.matcher.FaceMatcher
import app.rostro.core.recognition.matcher.IdentityVoter
import app.rostro.core.recognition.matcher.MatchResult
import app.rostro.core.recognition.matcher.Vote
import app.rostro.feature.recognize.state.FaceFrame
import app.rostro.feature.recognize.state.Reading
import app.rostro.feature.recognize.state.RecognizeUiState
import app.rostro.feature.recognize.state.Sighting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecognizeViewModel(
    private val camera: CameraHub,
    private val pipelines: PipelineFactory,
    private val models: ModelStore,
    private val people: IPersonStore,
    private val log: IRecognitionLog,
) : ViewModel() {
    private val _state = MutableStateFlow<RecognizeUiState>(RecognizeUiState.Loading)
    val state: StateFlow<RecognizeUiState> = _state.asStateFlow()

    private val sink: (Bitmap) -> Unit = ::onFrame
    private val voter = IdentityVoter()

    @Volatile private var pipeline: FacePipeline? = null
    @Volatile private var matcher: FaceMatcher? = null
    @Volatile private var directory: Map<Long, Person> = emptyMap()
    private val lastConfidence = HashMap<Long, Int>()
    private var lastLogged: Long? = NONE
    private var lastLoggedAt = 0L
    private var galleryJob: Job? = null
    private var active = false

    fun onEnter() {
        active = true
        voter.reset()
        lastLogged = NONE
        _state.value = RecognizeUiState.Loading
        viewModelScope.launch {
            val ready = try {
                ensurePipeline()
            } catch (error: Throwable) {
                Log.e(TAG, "falha ao carregar o modelo", error)
                _state.value = RecognizeUiState.Failed("Não foi possível carregar o modelo: ${error.message}")
                return@launch
            }
            if (!ready) {
                _state.value = RecognizeUiState.NoModel
                return@launch
            }
            if (!active) return@launch
            val current = pipeline ?: return@launch
            _state.value = RecognizeUiState.Live(null, Reading.NoFace, 0, current.spec.name, emptyList(), null, threshold = current.spec.matchThreshold)
            watchGallery(current)
            camera.acquire(sink)
        }
    }

    fun onLeave() {
        active = false
        galleryJob?.cancel()
        camera.release(sink)
    }

    fun onPermissionDenied() {
        if (!active) return
        camera.release(sink)
        _state.value = RecognizeUiState.Failed("Sem permissão de câmera. Libere a câmera nas configurações do Android.")
    }

    private fun watchGallery(current: FacePipeline) {
        galleryJob?.cancel()
        galleryJob = viewModelScope.launch {
            people.revision.collect {
                val (gallery, list) = withContext(Dispatchers.IO) { people.gallery(current.spec.space) to people.list() }
                directory = list.associateBy { it.id }
                matcher = FaceMatcher(gallery, current.spec.matchThreshold, current.spec.matchMargin)
                voter.reset()
                val count = gallery.map { it.personId }.distinct().size
                _state.update { if (it is RecognizeUiState.Live) it.copy(galleryPeople = count) else it }
            }
        }
    }

    private fun onFrame(frame: Bitmap) {
        try {
            val current = pipeline ?: return
            val gallery = matcher ?: return
            val started = System.nanoTime()
            val read = current.read(frame)
            if (read == null) {
                voter.reset()
                _state.update { if (it is RecognizeUiState.Live) it.copy(face = null, reading = Reading.NoFace) else it }
                return
            }
            val match = gallery.match(read.embedding)
            val matchedId = (match as? MatchResult.Known)?.personId
            if (match is MatchResult.Known) lastConfidence[match.personId] = match.confidence
            val reading = when (val vote = voter.push(matchedId)) {
                is Vote.Confirmed -> {
                    val person = directory[vote.personId]
                    Reading.Known(vote.personId, person?.name ?: "—", lastConfidence[vote.personId] ?: 0, person?.avatar)
                }
                Vote.Unknown -> Reading.Unknown
                Vote.Undecided -> Reading.Searching
            }
            val box = read.detection.box
            val face = FaceFrame(box.x, box.y, box.width, box.height, read.frameWidth, read.frameHeight)
            val latency = (System.nanoTime() - started) / 1_000_000
            val sighting = maybeLog(reading, (match as? MatchResult.Known)?.distance)
            _state.update {
                if (it !is RecognizeUiState.Live) return@update it
                it.copy(
                    face = face,
                    reading = reading,
                    latencyMs = latency,
                    nearest = when (match) {
                        is MatchResult.Known -> match.distance
                        is MatchResult.Unknown -> match.nearestDistance
                    },
                    sightings = if (sighting != null) (listOf(sighting) + it.sightings).take(MAX_SIGHTINGS) else it.sightings,
                )
            }
        } catch (error: Throwable) {
            Log.w(TAG, "falha ao ler quadro", error)
        } finally {
            frame.recycle()
        }
    }

    /** Registra no histórico quando a identidade confirmada muda (ou após um intervalo). */
    private fun maybeLog(reading: Reading, distance: Float?): Sighting? {
        val now = System.currentTimeMillis()
        val (id, name, confidence, avatar) = when (reading) {
            is Reading.Known -> Quad(reading.personId, reading.name, reading.confidence, reading.avatar)
            Reading.Unknown -> Quad(null, null, null, null)
            else -> return null
        }
        val repeat = id == lastLogged && now - lastLoggedAt < REPEAT_MS
        if (repeat) return null
        lastLogged = id
        lastLoggedAt = now
        runCatching { log.add(id, name, confidence, distance, now) }.onFailure { Log.w(TAG, "falha ao gravar historico", it) }
        return Sighting(id, name, avatar, confidence, now)
    }

    private suspend fun ensurePipeline(): Boolean {
        pipeline = withContext(Dispatchers.Default) { pipelines.obtain() }
        return pipeline != null
    }

    override fun onCleared() {
        camera.release(sink)
        pipeline = null
    }

    private data class Quad(val id: Long?, val name: String?, val confidence: Int?, val avatar: ByteArray?)

    private companion object {
        const val TAG = "RostroRecognize"
        const val REPEAT_MS = 30_000L
        const val MAX_SIGHTINGS = 8
        const val NONE = Long.MIN_VALUE
    }
}
