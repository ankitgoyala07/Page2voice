package com.example.page2voice.repository

import com.example.page2voice.model.ListeningSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class ListeningSessionRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    fun saveSession(session: ListeningSession, onComplete: (Boolean, String?) -> Unit = { _, _ -> }) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            onComplete(false, "Sign in to save listening history.")
            return
        }

        val reference: DatabaseReference = database.getReference("listeningSessions")
            .child(userId)
            .child(session.id)
        reference.setValue(session).addOnCompleteListener { task ->
            onComplete(task.isSuccessful, task.exception?.localizedMessage)
        }
    }
}
