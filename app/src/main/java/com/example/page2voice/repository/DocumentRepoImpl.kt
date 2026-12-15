package com.example.page2voice.repository

import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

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
}