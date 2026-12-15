package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class DocumentRepoImpl : DocumentRepo {
    val database = FirebaseDatabase.getInstance()
    val docRef = database.getReference("documents")
    val pageRef = database.getReference("pages")
    val auth = FirebaseAuth.getInstance()

    override fun createDocument(
        document: DocumentModel,
        pages: List<PageModel>,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in", null)
            return
        }

        val docId = docRef.child(uid).push().key.toString()
        document.id = docId
        document.pageCount = pages.size

        // one map = one write, so the document and its pages are saved together
        val data = HashMap<String, Any?>()
        data["documents/$uid/$docId"] = document.toMap()

        for (page in pages) {
            val pageId = pageRef.child(uid).child(docId).push().key.toString()
            page.id = pageId
            data["pages/$uid/$docId/$pageId"] = page.toMap()
        }

        database.reference.updateChildren(data).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Document saved successfully", docId)
            } else {
                callback(false, "${it.exception?.message}", null)
            }
        }
    }

    override fun getPages(
        documentId: String,
        callback: (Boolean, String, List<PageModel>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in", emptyList())
            return
        }

        pageRef.child(uid).child(documentId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val allPages = mutableListOf<PageModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(PageModel::class.java)
                        if (data != null) {
                            data.id = child.key.toString()
                            allPages.add(data)
                        }
                    }
                    allPages.sortBy { it.pageIndex }
                    callback(true, "Pages fetched", allPages)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, emptyList())
                }
            })
    }

    override fun updateLanguage(
        documentId: String,
        language: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }
        docRef.child(uid).child(documentId).child("language").setValue(language)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Language saved successfully")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
    }

    override fun updateStatus(
        documentId: String,
        status: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }
        docRef.child(uid).child(documentId).child("status").setValue(status)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Status updated successfully")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
    }

    override fun savePageOcr(
        documentId: String,
        pageId: String,
        text: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }
        val data = mapOf<String, Any?>(
            "ocrText" to text,
            "ocrStatus" to "DONE",
            "errorReason" to null
        )
        pageRef.child(uid).child(documentId).child(pageId).updateChildren(data)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "OCR saved successfully")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
    }

    override fun markPageFailed(
        documentId: String,
        pageId: String,
        reason: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }
        val data = mapOf<String, Any?>(
            "ocrStatus" to "FAILED",
            "errorReason" to reason
        )
        pageRef.child(uid).child(documentId).child(pageId).updateChildren(data)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Page marked as failed")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
    }
}