package app.rostro.feature.hub.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.data.contract.IRecognitionLog
import app.rostro.core.data.model.RecognitionEntry
import app.rostro.core.ml.model.ActiveModel
import app.rostro.core.ml.store.ModelStore
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ModelStatus {
    data object Checking : ModelStatus
    data object Missing : ModelStatus
    data class Installing(val fileName: String?) : ModelStatus
    data class Ready(val model: ActiveModel) : ModelStatus
}

data class HubUiState(
    val people: Int = 0,
    val today: Int = 0,
    val recent: List<RecognitionEntry> = emptyList(),
    val model: ModelStatus = ModelStatus.Checking,
    val notice: String? = null,
)

class HubViewModel(
    private val people: IPersonStore,
    private val log: IRecognitionLog,
    private val models: ModelStore,
) : ViewModel() {
    private val _state = MutableStateFlow(HubUiState())
    val state: StateFlow<HubUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(people.revision, log.revision) { _, _ -> }.collect {
                val (count, today, recent) = withContext(Dispatchers.IO) {
                    Triple(people.count(), log.countSince(startOfToday()), log.recent(RECENT))
                }
                _state.update { it.copy(people = count, today = today, recent = recent) }
            }
        }
        viewModelScope.launch {
            val existing = withContext(Dispatchers.IO) { models.active() }
            if (existing != null) {
                _state.update { it.copy(model = ModelStatus.Ready(existing)) }
                return@launch
            }
            _state.update { it.copy(model = ModelStatus.Installing(null)) }
            val bundled = withContext(Dispatchers.IO) { runCatching { models.ensureBundled() } }
            _state.update {
                it.copy(
                    model = bundled.getOrNull()?.let { m -> ModelStatus.Ready(m) } ?: ModelStatus.Missing,
                    notice = bundled.exceptionOrNull()?.let { e -> "Modelo embutido inválido: ${e.message}" },
                )
            }
        }
    }

    fun importModel(uri: Uri) {
        val previous = _state.value.model
        _state.update { it.copy(model = ModelStatus.Installing(uri.lastPathSegment), notice = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { models.import(uri) } }
            result.onFailure { Log.w(TAG, "importacao falhou", it) }
            _state.update {
                it.copy(
                    model = result.getOrNull()?.let { m -> ModelStatus.Ready(m) } ?: previous.takeIf { p -> p is ModelStatus.Ready } ?: ModelStatus.Missing,
                    notice = result.fold(
                        onSuccess = { m -> "Modelo ${m.spec.name} ativo. Cadastros de outro modelo não são comparados com ele." },
                        onFailure = { e -> e.message ?: "Falha ao importar o modelo." },
                    ),
                )
            }
        }
    }

    fun dismissNotice() = _state.update { it.copy(notice = null) }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private companion object {
        const val TAG = "RostroHub"
        const val RECENT = 4
    }
}
