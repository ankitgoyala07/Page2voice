package com.example.page2voice.repository

import com.example.page2voice.model.ListeningSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ListeningSessionRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    data class Subscription(
        val reference: DatabaseReference,
        val listener: ValueEventListener
    )

    fun observeSessions(
        onSessionsChanged: (List<ListeningSession>) -> Unit,
        onError: (String) -> Unit
    ): Subscription? {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            onError("Sign in to view your listening history.")
            return null
        }

        val reference = database.getReference("listeningSessions").child(userId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sessions = snapshot.children.mapNotNull { child ->
                    child.getValue(ListeningSession::class.java)?.copy(id = child.key.orEmpty())
                }.sortedByDescending { it.startedAt }
                onSessionsChanged(sessions)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }
        reference.addValueEventListener(listener)
        return Subscription(reference, listener)
    }

    fun removeObserver(subscription: Subscription) {
        subscription.reference.removeEventListener(subscription.listener)
    }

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
