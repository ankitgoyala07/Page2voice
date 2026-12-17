package com.example.page2voice.repository

import com.example.page2voice.model.LibraryDocument
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LibraryDocumentRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    data class Subscription(
        val reference: DatabaseReference,
        val listener: ValueEventListener
    )

    private fun currentUserDocuments(): DatabaseReference? {
        val userId = auth.currentUser?.uid ?: return null
        return database.getReference("libraryDocuments").child(userId)
    }

    fun observeDocuments(
        onDocumentsChanged: (List<LibraryDocument>) -> Unit,
        onError: (String) -> Unit
    ): Subscription? {
        val reference = currentUserDocuments()
        if (reference == null) {
            onError("Sign in to view and manage your library.")
            return null
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val documents = snapshot.children.mapNotNull { child ->
                    child.getValue(LibraryDocument::class.java)?.copy(id = child.key.orEmpty())
                }.sortedByDescending { it.createdAt }
                onDocumentsChanged(documents)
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

    fun createDocument(
        title: String,
        author: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val reference = currentUserDocuments()
        if (reference == null) {
            onComplete(false, "Sign in to create a library entry.")
            return
        }

        val documentReference = reference.push()
        val id = documentReference.key
        if (id == null) {
            onComplete(false, "Could not create a document ID. Please try again.")
            return
        }

        val document = LibraryDocument(
            id = id,
            title = title.trim(),
            author = author.trim(),
            createdAt = System.currentTimeMillis()
        )
        documentReference.setValue(document).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onComplete(true, "Added to your library.")
            } else {
                onComplete(false, task.exception?.localizedMessage ?: "Could not create the entry.")
            }
        }
    }

    fun deleteDocument(id: String, onComplete: (Boolean, String) -> Unit) {
        val reference = currentUserDocuments()
        if (reference == null) {
            onComplete(false, "Sign in to delete a library entry.")
            return
        }

        reference.child(id).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onComplete(true, "Removed from your library.")
            } else {
                onComplete(false, task.exception?.localizedMessage ?: "Could not delete the entry.")
            }
        }
    }
}
