package com.example.page2voice.repository

import com.example.page2voice.model.NoteModel

interface NoteRepo {
    fun createNote(note: NoteModel, callback: (Boolean, String) -> Unit)
    fun getNotes(callback: (Boolean, String, List<NoteModel>) -> Unit)
    fun updateNote(note: NoteModel, callback: (Boolean, String) -> Unit)
    fun deleteNote(id: String, callback: (Boolean, String) -> Unit)
}
