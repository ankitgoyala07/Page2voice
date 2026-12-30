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
        val registrations: List<Pair<DatabaseReference, ValueEventListener>>
    )

    private fun currentUserId(): String? = auth.currentUser?.uid

    fun observeDocuments(
        onDocumentsChanged: (List<LibraryDocument>) -> Unit,
        onError: (String) -> Unit
    ): Subscription? {
        val userId = currentUserId()
        if (userId == null) {
            onError("Sign in to view and manage your library.")
            return null
        }

        val libraryReference = database.getReference("libraryDocuments").child(userId)
        val scannedReference = database.getReference("documents").child(userId)
        var libraryDocuments = emptyList<LibraryDocument>()
        var scannedDocuments = emptyList<LibraryDocument>()

        fun publishDocuments() {
            onDocumentsChanged((libraryDocuments + scannedDocuments).sortedByDescending { it.createdAt })
        }

        val libraryListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                libraryDocuments = snapshot.children.mapNotNull { child ->
                    child.getValue(LibraryDocument::class.java)?.copy(id = child.key.orEmpty())
                }
                publishDocuments()
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        val scannedListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                scannedDocuments = snapshot.children.mapNotNull { child ->
                    val title = child.child("title").getValue(String::class.java) ?: return@mapNotNull null
                    LibraryDocument(
                        id = child.key.orEmpty(),
                        title = title,
                        createdAt = child.child("createdAt").getValue(Long::class.java) ?: 0L,
                        documentType = "SCANNED"
                    )
                }
                publishDocuments()
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        libraryReference.addValueEventListener(libraryListener)
        scannedReference.addValueEventListener(scannedListener)
        return Subscription(
            listOf(libraryReference to libraryListener, scannedReference to scannedListener)
        )
    }

    fun removeObserver(subscription: Subscription) {
        subscription.registrations.forEach { (reference, listener) ->
            reference.removeEventListener(listener)
        }
    }

    fun createDocument(
        title: String,
        author: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val userId = currentUserId()
        if (userId == null) {
            onComplete(false, "Sign in to create a library entry.")
            return
        }

        val reference = database.getReference("libraryDocuments").child(userId)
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

    fun renameDocument(
        document: LibraryDocument,
        newTitle: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val userId = currentUserId()
        if (userId == null) {
            onComplete(false, "Sign in to rename a document.")
            return
        }
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) {
            onComplete(false, "Document name cannot be empty.")
            return
        }
        val root = if (document.documentType.equals("SCANNED", ignoreCase = true)) {
            "documents"
        } else {
            "libraryDocuments"
        }
        database.getReference(root).child(userId).child(document.id).child("title")
            .setValue(trimmed)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true, "Document renamed.")
                } else {
                    onComplete(false, task.exception?.localizedMessage ?: "Could not rename the document.")
                }
            }
    }

    fun deleteDocument(document: LibraryDocument, onComplete: (Boolean, String) -> Unit) {
        val userId = currentUserId()
        if (userId == null) {
            onComplete(false, "Sign in to delete a library entry.")
            return
        }

        if (document.documentType.equals("SCANNED", ignoreCase = true)) {
            val updates = hashMapOf<String, Any?>(
                "documents/$userId/${document.id}" to null,
                "pages/$userId/${document.id}" to null,
                "progress/$userId/${document.id}" to null
            )
            database.reference.updateChildren(updates).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true, "Removed from your library.")
                } else {
                    onComplete(false, task.exception?.localizedMessage ?: "Could not delete the document.")
                }
            }
        } else {
            database.getReference("libraryDocuments").child(userId).child(document.id).removeValue()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        onComplete(true, "Removed from your library.")
                    } else {
                        onComplete(false, task.exception?.localizedMessage ?: "Could not delete the entry.")
                    }
                }
        }
    }

    fun deleteDocument(id: String, onComplete: (Boolean, String) -> Unit) {
        deleteDocument(LibraryDocument(id = id, documentType = "LIBRARY"), onComplete)
    }
}
