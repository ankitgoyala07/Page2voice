package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.ReadingProgressModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ReaderRepoImpl : ReaderRepo {
    val database = FirebaseDatabase.getInstance()
    val docRef = database.getReference("documents")
    val progressRef = database.getReference("progress")
    val auth = FirebaseAuth.getInstance()

    override fun getDocument(documentId: String, callback: (Boolean, String, DocumentModel?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in", null)
            return
        }
        docRef.child(uid).child(documentId).get().addOnCompleteListener {
            val document = if (it.isSuccessful) it.result.getValue(DocumentModel::class.java) else null
            if (document != null) {
                document.id = documentId
                callback(true, "Document fetched", document)
            } else {
                callback(false, it.exception?.message ?: "Document not found", null)
            }
        }
    }

    override fun getProgress(documentId: String, callback: (Boolean, String, ReadingProgressModel) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in", ReadingProgressModel())
            return
        }
        progressRef.child(uid).child(documentId).get().addOnCompleteListener {
            if (it.isSuccessful) {
                val progress = it.result.getValue(ReadingProgressModel::class.java)
                callback(true, "Progress fetched", progress ?: ReadingProgressModel())
            } else {
                callback(false, "${it.exception?.message}", ReadingProgressModel())
            }
        }
    }

    override fun saveProgress(documentId: String, progress: ReadingProgressModel, callback: (Boolean, String) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }
        progressRef.child(uid).child(documentId).setValue(progress.toMap()).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Progress saved")
            else callback(false, "${it.exception?.message}")
        }
    }
}