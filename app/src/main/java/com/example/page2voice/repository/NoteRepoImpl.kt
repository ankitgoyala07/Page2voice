package com.example.page2voice.repository

import com.example.page2voice.model.NoteModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NoteRepoImpl : NoteRepo {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private val notesReference
        get() = auth.currentUser?.uid?.let { database.getReference("userNotes").child(it) }

    override fun createNote(note: NoteModel, callback: (Boolean, String) -> Unit) {
        val reference = notesReference
        if (reference == null) {
            callback(false, "Sign in to save a note.")
            return
        }
        val noteReference = reference.push()
        val id = noteReference.key
        if (id == null) {
            callback(false, "Could not create note.")
            return
        }
        val now = System.currentTimeMillis()
        noteReference.setValue(note.copy(id = id, createdAt = now, updatedAt = now))
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Note saved.")
                else callback(false, it.exception?.localizedMessage ?: "Could not save note.")
            }
    }

    override fun getNotes(callback: (Boolean, String, List<NoteModel>) -> Unit) {
        val reference = notesReference
        if (reference == null) {
            callback(false, "Sign in to view notes.", emptyList())
            return
        }
        reference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notes = snapshot.children.mapNotNull { child ->
                    child.getValue(NoteModel::class.java)?.copy(id = child.key.orEmpty())
                }.sortedByDescending { it.createdAt }
                callback(true, "Notes loaded.", notes)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    override fun updateNote(note: NoteModel, callback: (Boolean, String) -> Unit) {
        val reference = notesReference
        if (reference == null || note.id.isBlank()) {
            callback(false, "Could not update note.")
            return
        }
        reference.child(note.id).setValue(note.copy(updatedAt = System.currentTimeMillis()))
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Note updated.")
                else callback(false, it.exception?.localizedMessage ?: "Could not update note.")
            }
    }

    override fun deleteNote(id: String, callback: (Boolean, String) -> Unit) {
        val reference = notesReference
        if (reference == null || id.isBlank()) {
            callback(false, "Could not delete note.")
            return
        }
        reference.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Note deleted.")
            else callback(false, it.exception?.localizedMessage ?: "Could not delete note.")
        }
    }
}
