package app.rostro.feature.history.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rostro.core.data.contract.IRecognitionLog
import app.rostro.core.data.model.RecognitionEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HistoryUiState(
    val loading: Boolean = true,
    val entries: List<RecognitionEntry> = emptyList(),
    val confirmClear: Boolean = false,
    val onlyUnknown: Boolean = false,
) {
    val visible: List<RecognitionEntry> get() = if (onlyUnknown) entries.filter { !it.known } else entries
    val knownCount: Int get() = entries.count { it.known }
    val unknownCount: Int get() = entries.size - knownCount
}

class HistoryViewModel(private val log: IRecognitionLog) : ViewModel() {
    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            log.revision.collect {
                val entries = withContext(Dispatchers.IO) { log.recent(LIMIT) }
                _state.update { it.copy(loading = false, entries = entries) }
            }
        }
    }

    fun toggleUnknown() = _state.update { it.copy(onlyUnknown = !it.onlyUnknown) }

    fun askClear() = _state.update { it.copy(confirmClear = true) }

    fun cancelClear() = _state.update { it.copy(confirmClear = false) }

    fun clear() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { log.clear() }
            _state.update { it.copy(confirmClear = false) }
        }
    }

    private companion object {
        const val LIMIT = 500
    }
}
