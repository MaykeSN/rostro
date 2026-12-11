package app.rostro.feature.people.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.data.model.Person
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PersonEdit(val person: Person, val name: String, val note: String, val confirmDelete: Boolean = false)

data class PeopleUiState(
    val loading: Boolean = true,
    val people: List<Person> = emptyList(),
    val query: String = "",
    val editing: PersonEdit? = null,
) {
    val visible: List<Person>
        get() = if (query.isBlank()) people else people.filter { it.name.contains(query.trim(), ignoreCase = true) }
}

class PeopleViewModel(private val store: IPersonStore) : ViewModel() {
    private val _state = MutableStateFlow(PeopleUiState())
    val state: StateFlow<PeopleUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            store.revision.collect {
                val list = withContext(Dispatchers.IO) { store.list() }
                _state.update { it.copy(loading = false, people = list) }
            }
        }
    }

    fun search(query: String) = _state.update { it.copy(query = query) }

    fun open(person: Person) = _state.update { it.copy(editing = PersonEdit(person, person.name, person.note.orEmpty())) }

    fun close() = _state.update { it.copy(editing = null) }

    fun edit(name: String, note: String) = _state.update { s -> s.copy(editing = s.editing?.copy(name = name, note = note)) }

    fun askDelete() = _state.update { s -> s.copy(editing = s.editing?.copy(confirmDelete = true)) }

    fun cancelDelete() = _state.update { s -> s.copy(editing = s.editing?.copy(confirmDelete = false)) }

    fun save() {
        val edit = _state.value.editing ?: return
        if (edit.name.trim().length < 2) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.update(edit.person.id, edit.name.trim(), edit.note.trim().ifBlank { null }) }
            close()
        }
    }

    fun delete() {
        val edit = _state.value.editing ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.delete(edit.person.id) }
            close()
        }
    }
}
