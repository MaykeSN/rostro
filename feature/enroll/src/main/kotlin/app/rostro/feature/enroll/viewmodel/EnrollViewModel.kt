package app.rostro.feature.enroll.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rostro.core.camera.CameraHub
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.ml.pipeline.EnrollCapture
import app.rostro.core.ml.pipeline.FacePipeline
import app.rostro.core.ml.pipeline.PipelineFactory
import app.rostro.core.ml.store.ModelStore
import app.rostro.core.recognition.enroll.EnrollmentPolicy
import app.rostro.core.recognition.enroll.EnrollmentVerdict
import app.rostro.feature.enroll.state.EnrollIssue
import app.rostro.feature.enroll.state.EnrollUiState
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EnrollViewModel(
    private val camera: CameraHub,
    private val pipelines: PipelineFactory,
    private val models: ModelStore,
    private val people: IPersonStore,
) : ViewModel() {
    private val _state = MutableStateFlow<EnrollUiState>(EnrollUiState.Loading)
    val state: StateFlow<EnrollUiState> = _state.asStateFlow()

    val poses: List<String> = EnrollmentPolicy.poses

    private val sink: (Bitmap) -> Unit = ::onFrame
    @Volatile private var pipeline: FacePipeline? = null
    private val captureRequested = AtomicBoolean(false)
    private val vectors = mutableListOf<FloatArray>()
    private var avatar: ByteArray? = null
    private var active = false

    fun onEnter() {
        active = true
        reset()
        _state.value = EnrollUiState.Loading
        viewModelScope.launch {
            val ready = try {
                ensurePipeline()
            } catch (error: Throwable) {
                Log.e(TAG, "falha ao carregar o modelo", error)
                _state.value = EnrollUiState.Failed("Não foi possível carregar o modelo: ${error.message}")
                return@launch
            }
            if (!ready) {
                _state.value = EnrollUiState.NoModel
                return@launch
            }
            if (!active) return@launch
            _state.value = EnrollUiState.Details()
            camera.acquire(sink)
        }
    }

    fun onLeave() {
        active = false
        reset()
        camera.release(sink)
    }

    fun onPermissionDenied() {
        if (!active) return
        camera.release(sink)
        _state.value = EnrollUiState.Failed("Sem permissão de câmera. Libere a câmera nas configurações do Android.")
    }

    fun editDetails(name: String, note: String) {
        _state.update { if (it is EnrollUiState.Details) it.copy(name = name, note = note) else it }
    }

    fun begin() {
        val details = _state.value as? EnrollUiState.Details ?: return
        if (!EnrollmentPolicy.isValidName(details.name)) return
        reset()
        _state.value = EnrollUiState.Capturing(details.name.trim(), details.note.trim(), 0, poses.size, false, false, null, null)
    }

    fun capture() {
        val current = _state.value as? EnrollUiState.Capturing ?: return
        if (current.busy) return
        _state.value = current.copy(busy = true, notice = null)
        captureRequested.set(true)
    }

    fun finishEarly() {
        val current = _state.value as? EnrollUiState.Capturing ?: return
        if (current.busy || current.shots < MIN_SHOTS) return
        evaluate(current.name, current.note)
    }

    fun retake() {
        val name = when (val current = _state.value) {
            is EnrollUiState.Review -> current.name
            is EnrollUiState.Capturing -> current.name
            else -> return
        }
        val note = (_state.value as? EnrollUiState.Capturing)?.note ?: pendingNote
        reset()
        _state.value = EnrollUiState.Capturing(name, note, 0, poses.size, false, false, null, null)
    }

    fun backToDetails() {
        val current = _state.value as? EnrollUiState.Capturing
        reset()
        _state.value = EnrollUiState.Details(current?.name.orEmpty(), current?.note.orEmpty())
    }

    fun saveAnyway() {
        val review = _state.value as? EnrollUiState.Review ?: return
        if (review.issue !is EnrollIssue.Similar) return
        save(review.name, pendingNote)
    }

    fun startOver() {
        reset()
        _state.value = EnrollUiState.Details()
    }

    private var pendingNote: String = ""

    private fun evaluate(name: String, note: String) {
        val current = pipeline ?: return
        val photos = synchronized(vectors) { vectors.toList() }
        if (photos.isEmpty()) return
        pendingNote = note
        _state.value = EnrollUiState.Saving(name)
        viewModelScope.launch {
            val spec = current.spec
            val verdict = withContext(Dispatchers.IO) {
                EnrollmentPolicy.evaluate(photos, people.gallery(spec.space), spec.maxSpread, spec.similarThreshold)
            }
            when (verdict) {
                EnrollmentVerdict.Ok -> save(name, note)
                is EnrollmentVerdict.Inconsistent -> _state.value = EnrollUiState.Review(name, EnrollIssue.Inconsistent(verdict.spread), photos.size)
                is EnrollmentVerdict.Similar -> _state.value = EnrollUiState.Review(name, EnrollIssue.Similar(verdict.name, verdict.distance), photos.size)
            }
        }
    }

    private fun save(name: String, note: String) {
        val current = pipeline ?: return
        val photos = synchronized(vectors) { vectors.toList() }
        val photo = avatar
        _state.value = EnrollUiState.Saving(name)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { people.create(name, note.ifBlank { null }, photo, current.spec.space, photos) }
            }
            _state.value = result.fold(
                onSuccess = { EnrollUiState.Done(it, name, photo, photos.size) },
                onFailure = {
                    Log.e(TAG, "falha ao salvar", it)
                    EnrollUiState.Failed("Não foi possível salvar no banco local: ${it.message}")
                },
            )
        }
    }

    private fun onFrame(frame: Bitmap) {
        try {
            val current = pipeline ?: return
            val capturing = _state.value as? EnrollUiState.Capturing ?: return
            if (!captureRequested.compareAndSet(true, false)) {
                val seen = runCatching { current.detect(frame) != null }.getOrDefault(false)
                _state.update { if (it is EnrollUiState.Capturing && it.faceSeen != seen) it.copy(faceSeen = seen) else it }
                return
            }
            val next = try {
                when (val capture = current.captureForEnrollment(frame)) {
                    EnrollCapture.NoFace -> capturing.copy(busy = false, faceSeen = false, notice = "Nenhum rosto na imagem. Centralize e tente de novo.")
                    is EnrollCapture.BadPose -> capturing.copy(busy = false, faceSeen = true, notice = capture.hint)
                    is EnrollCapture.Ready -> {
                        val shots = synchronized(vectors) {
                            vectors.add(capture.embedding)
                            vectors.size
                        }
                        if (avatar == null) avatar = capture.thumbnail
                        capturing.copy(shots = shots, busy = false, faceSeen = true, notice = null, lastThumb = capture.thumbnail)
                    }
                }
            } catch (error: Throwable) {
                Log.w(TAG, "falha na captura", error)
                capturing.copy(busy = false, notice = "Erro na captura: ${error.message}")
            }
            _state.update { if (it is EnrollUiState.Capturing) next else it }
            if (next.shots >= next.total) viewModelScope.launch { evaluate(next.name, next.note) }
        } finally {
            frame.recycle()
        }
    }

    private fun reset() {
        captureRequested.set(false)
        synchronized(vectors) { vectors.clear() }
        avatar = null
    }

    private suspend fun ensurePipeline(): Boolean {
        pipeline = withContext(Dispatchers.Default) { pipelines.obtain() }
        return pipeline != null
    }

    override fun onCleared() {
        camera.release(sink)
        pipeline = null
    }

    private companion object {
        const val TAG = "RostroEnroll"
        const val MIN_SHOTS = 2
    }
}
