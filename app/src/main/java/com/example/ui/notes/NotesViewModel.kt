
package com.example.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.NoteEntity
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val query: StateFlow<String> = searchQuery.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<NoteEntity>> =
        searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    repository.getAllNotes()
                } else {
                    repository.searchNotes(query)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun createNote(
        title: String,
        content: String,
        category: String = "Personal"
    ) {
        if (title.isBlank() && content.isBlank()) {
            _errorMessage.value = "Please enter a title or some note content."
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.createNote(
                    title = title.ifBlank { "Untitled Note" },
                    content = content,
                    category = category
                )
            }.onSuccess {
                _errorMessage.value = null
            }.onFailure {
                _errorMessage.value = "Unable to save the note. Please try again."
            }
        }
    }

    fun updateNote(
        note: NoteEntity,
        title: String,
        content: String,
        category: String
    ) {
        if (title.isBlank() && content.isBlank()) {
            _errorMessage.value = "Please enter a title or some note content."
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.updateNote(
                    note = note,
                    title = title.ifBlank { "Untitled Note" },
                    content = content,
                    category = category
                )
            }.onSuccess {
                _errorMessage.value = null
            }.onFailure {
                _errorMessage.value = "Unable to update the note. Please try again."
            }
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            runCatching {
                repository.deleteNote(note)
            }.onSuccess {
                _errorMessage.value = null
            }.onFailure {
                _errorMessage.value = "Unable to delete the note. Please try again."
            }
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            runCatching {
                repository.togglePin(note)
            }.onFailure {
                _errorMessage.value = "Unable to update the pinned status."
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
