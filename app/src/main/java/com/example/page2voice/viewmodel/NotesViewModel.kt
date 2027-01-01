package com.example.page2voice.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.NoteModel
import com.example.page2voice.repository.NoteRepo
import com.example.page2voice.repository.NoteRepoImpl

class NotesViewModel : ViewModel() {
    private val repo: NoteRepo = NoteRepoImpl()
    private var documentId: String? = null

    var notes by mutableStateOf<List<NoteModel>>(emptyList())
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    fun getNotes(documentId: String? = null) {
        this.documentId = documentId
        loading = true
        error = null
        repo.getNotes { success, message, allNotes ->
            notes = if (documentId.isNullOrBlank()) allNotes else allNotes.filter { it.documentId == documentId }
            error = if (success) null else message
            loading = false
        }
    }

    fun createNote(note: NoteModel, callback: (Boolean, String) -> Unit) {
        repo.createNote(note) { success, message ->
            if (success) getNotes(documentId)
            callback(success, message)
        }
    }

    fun updateNote(note: NoteModel, callback: (Boolean, String) -> Unit) {
        repo.updateNote(note) { success, message ->
            if (success) getNotes(documentId)
            callback(success, message)
        }
    }

    fun deleteNote(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteNote(id) { success, message ->
            if (success) getNotes(documentId)
            callback(success, message)
        }
    }
}
