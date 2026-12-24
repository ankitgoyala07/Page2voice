package com.example.page2voice.repository

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.page2voice.model.DocumentCard
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeRepoImpl : HomeRepo {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    private val usersRef: DatabaseReference by lazy { database.getReference("users") }
    private val docsRef: DatabaseReference by lazy { database.getReference("documents") }
    private val pagesRef: DatabaseReference by lazy { database.getReference("pages") }

    private var activeDocsRef: DatabaseReference? = null
    private var activeListener: ValueEventListener? = null

    override fun getCurrentUserFirstName(callback: (String) -> Unit) {
        val user = runCatching { auth.currentUser }.getOrNull()
        if (user == null) {
            callback("Reader")
            return
        }

        val fallbackName = user.displayName?.trim()?.substringBefore(" ")?.ifEmpty { null }
            ?: user.email?.substringBefore("@")?.ifEmpty { null }
            ?: "Reader"

        usersRef.child(user.uid).child("fullName")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val fullName = snapshot.getValue(String::class.java)?.trim().orEmpty()
                    val firstName = fullName.substringBefore(" ").ifEmpty { fallbackName }
                    callback(firstName)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(fallbackName)
                }
            })
    }

    override fun observeDocuments(callback: (Boolean, String, List<DocumentCard>) -> Unit) {
        stopObserving()
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null) {
            callback(false, "Please log in to view your documents.", emptyList())
            return
        }

        val ref = docsRef.child(uid)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    val id = child.key ?: return@mapNotNull null
                    val title = child.child("title").getValue(String::class.java)?.ifBlank { null }
                        ?: "Untitled Document"
                    val pageCount = (child.child("pageCount").value as? Number)?.toInt() ?: 0
                    val fileType = child.child("fileType").getValue(String::class.java)
                        ?: if (title.endsWith(".pdf", ignoreCase = true)) "PDF" else "Scanned"
                    val language = child.child("language").getValue(String::class.java)?.uppercase() ?: "EN"
                    val defaultSubtitle = if (pageCount > 0) {
                        val pageLabel = if (pageCount == 1) "1 page" else "$pageCount pages"
                        "$fileType • $pageLabel • $language"
                    } else {
                        "$fileType Document"
                    }
                    val subtitle = child.child("subtitle").getValue(String::class.java)?.ifBlank { null }
                        ?: defaultSubtitle
                    val progress = ((child.child("progress").value as? Number)?.toFloat() ?: 0f)
                        .coerceIn(0f, 1f)
                    val estimatedMin = (pageCount * 2).coerceAtLeast(1)
                    val timeLeft = child.child("timeLeft").getValue(String::class.java)?.ifBlank { null }
                        ?: "$estimatedMin min left"
                    val isNowPlaying = child.child("isNowPlaying").getValue(Boolean::class.java) ?: false
                    val createdAt = (child.child("createdAt").value as? Number)?.toLong() ?: 0L

                    DocumentCard(
                        id = id,
                        title = title,
                        subtitle = subtitle,
                        progress = progress,
                        timeLeft = timeLeft,
                        isNowPlaying = isNowPlaying,
                        fileType = fileType,
                        pageCount = pageCount,
                        createdAt = createdAt
                    )
                }.sortedByDescending { it.createdAt }

                callback(true, "Documents loaded", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        }

        ref.addValueEventListener(listener)
        activeDocsRef = ref
        activeListener = listener
    }

    override fun stopObserving() {
        val listener = activeListener ?: return
        activeDocsRef?.removeEventListener(listener)
        activeListener = null
        activeDocsRef = null
    }

    override fun uploadPdfDocument(context: Context, uri: Uri, callback: (Boolean, String) -> Unit) {
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null) {
            callback(false, "Please log in to upload a PDF.")
            return
        }

        val fileName = getDisplayName(context, uri)
        val pageCount = readPdfPageCount(context, uri)
        val pageLabel = if (pageCount == 1) "1 page" else "$pageCount pages"
        val estimatedMin = (pageCount * 2).coerceAtLeast(1)

        val newRef = docsRef.child(uid).push()
        val docId = newRef.key
        if (docId == null) {
            callback(false, "Could not create document entry.")
            return
        }

        val card = DocumentCard(
            id = docId,
            title = fileName,
            subtitle = "PDF • $pageLabel",
            progress = 0f,
            timeLeft = "$estimatedMin min left",
            isNowPlaying = false,
            fileType = "PDF",
            pageCount = pageCount,
            createdAt = System.currentTimeMillis()
        )

        val payload = card.toMap().toMutableMap().apply {
            this["language"] = "en"
            this["status"] = "READY"
        }

        newRef.setValue(payload).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, "Uploaded \"$fileName\"")
            } else {
                callback(false, task.exception?.localizedMessage ?: "Failed to upload PDF.")
            }
        }
    }

    override fun updatePlaybackState(
        documentId: String,
        isNowPlaying: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null || documentId.isBlank()) {
            callback(false, "User not logged in.")
            return
        }

        docsRef.child(uid).child(documentId).child("isNowPlaying").setValue(isNowPlaying)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, if (isNowPlaying) "Now playing" else "Paused")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Could not update playback.")
                }
            }
    }

    override fun deleteDocument(documentId: String, callback: (Boolean, String) -> Unit) {
        val uid = runCatching { auth.currentUser?.uid }.getOrNull()
        if (uid == null || documentId.isBlank()) {
            callback(false, "User not logged in.")
            return
        }

        docsRef.child(uid).child(documentId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                pagesRef.child(uid).child(documentId).removeValue()
                callback(true, "Document removed")
            } else {
                callback(false, task.exception?.localizedMessage ?: "Could not delete document.")
            }
        }
    }

    private fun getDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)?.trim()
                        if (!name.isNullOrEmpty()) return name
                    }
                }
            }
        }
        return "Uploaded Document.pdf"
    }

    private fun readPdfPageCount(context: Context, uri: Uri): Int {
        return runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount.coerceAtLeast(1)
                }
            } ?: 1
        }.getOrDefault(1)
    }
}
