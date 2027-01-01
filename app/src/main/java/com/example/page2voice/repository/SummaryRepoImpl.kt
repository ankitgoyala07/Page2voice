package com.example.page2voice.repository

import android.os.Handler
import android.os.Looper
import com.example.page2voice.BuildConfig
import com.example.page2voice.model.DocumentCard
import com.example.page2voice.model.LibraryDocument
import com.example.page2voice.model.SummaryModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SummaryRepoImpl : SummaryRepo {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { FirebaseDatabase.getInstance() }
    private val docsRef by lazy { database.getReference("documents") }
    private val pagesRef by lazy { database.getReference("pages") }
    private val summariesRef by lazy { database.getReference("summaries") }
    private val libraryRef by lazy { database.getReference("libraryDocuments") }
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun getUserDocuments(callback: (Boolean, String, List<DocumentCard>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in first", emptyList())
            return
        }

        docsRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<DocumentCard>()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val title = child.child("title").getValue(String::class.java)?.ifBlank { null }
                        ?: "My Scanned Document"
                    val pageCount = (child.child("pageCount").value as? Number)?.toInt() ?: 0
                    val fileType = child.child("fileType").getValue(String::class.java) ?: "Scanned"
                    val createdAt = (child.child("createdAt").value as? Number)?.toLong() ?: 0L

                    list.add(
                        DocumentCard(
                            id = id,
                            title = title,
                            subtitle = "$fileType • $pageCount pages",
                            pageCount = pageCount,
                            fileType = fileType,
                            createdAt = createdAt
                        )
                    )
                }
                list.sortByDescending { it.createdAt }
                callback(true, "Documents loaded", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    override fun getSavedSummaries(callback: (Boolean, String, List<SummaryModel>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in first", emptyList())
            return
        }

        summariesRef.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<SummaryModel>()
                for (child in snapshot.children) {
                    val item = child.getValue(SummaryModel::class.java)
                    if (item != null) {
                        list.add(item.copy(id = child.key.orEmpty()))
                    }
                }
                list.sortByDescending { it.createdAt }
                callback(true, "Summaries loaded", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    override fun getSummaryById(summaryId: String, callback: (Boolean, String, SummaryModel?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in first", null)
            return
        }

        summariesRef.child(uid).child(summaryId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val item = snapshot.getValue(SummaryModel::class.java)
                    if (item != null) {
                        callback(true, "Summary loaded", item.copy(id = snapshot.key.orEmpty()))
                    } else {
                        callback(false, "Summary not found", null)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, null)
                }
            })
    }

    override fun generateSummary(
        documentId: String,
        documentTitle: String,
        pageCount: Int,
        variationIndex: Int,
        callback: (Boolean, String, SummaryModel?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in to summarize", null)
            return
        }

        if (documentId.isBlank()) {
            runSummaryAndSave(uid, "", documentTitle, pageCount, "", variationIndex, callback)
            return
        }

        pagesRef.child(uid).child(documentId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val pageTexts = snapshot.children
                        .map { child ->
                            val idx = (child.child("pageIndex").value as? Number)?.toInt() ?: 0
                            val text = child.child("ocrText").getValue(String::class.java).orEmpty().trim()
                            idx to text
                        }
                        .sortedBy { it.first }
                        .map { it.second }
                        .filter { it.isNotEmpty() }

                    val combinedText = pageTexts.joinToString("\n\n")
                    val actualPages = if (pageCount > 0) pageCount else pageTexts.size.coerceAtLeast(1)
                    runSummaryAndSave(uid, documentId, documentTitle, actualPages, combinedText, variationIndex, callback)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, null)
                }
            })
    }

    override fun deleteSummary(summaryId: String, callback: (Boolean, String) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null || summaryId.isBlank()) {
            callback(false, "User not logged in")
            return
        }

        summariesRef.child(uid).child(summaryId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                libraryRef.child(uid).child(summaryId).removeValue()
                callback(true, "Summary deleted")
            } else {
                callback(false, task.exception?.localizedMessage ?: "Failed to delete summary")
            }
        }
    }

    private fun runSummaryAndSave(
        uid: String,
        documentId: String,
        documentTitle: String,
        pageCount: Int,
        sourceText: String,
        variationIndex: Int,
        callback: (Boolean, String, SummaryModel?) -> Unit
    ) {
        Thread {
            val geminiText = if (BuildConfig.GEMINI_API_KEY.isNotBlank() && sourceText.isNotBlank()) {
                callGeminiApi(documentTitle, sourceText, variationIndex)
            } else {
                null
            }

            val finalText = geminiText ?: buildOfflineSummary(documentTitle, sourceText, pageCount, variationIndex)
            val engine = if (geminiText != null) "Gemini AI" else "On-device"
            val wordCount = finalText.split(Regex("\\s+")).count { it.isNotBlank() }
            val minutes = (wordCount / 180).coerceAtLeast(1)

            val newRef = summariesRef.child(uid).push()
            val id = newRef.key ?: System.currentTimeMillis().toString()
            val summary = SummaryModel(
                id = id,
                documentId = documentId,
                documentTitle = documentTitle,
                pageCount = pageCount,
                summaryText = finalText,
                readTimeLabel = "$minutes min read",
                engineUsed = engine,
                createdAt = System.currentTimeMillis()
            )

            mainHandler.post {
                saveSummaryToFirebase(uid, summary, callback)
            }
        }.start()
    }

    private fun saveSummaryToFirebase(
        uid: String,
        summary: SummaryModel,
        callback: (Boolean, String, SummaryModel?) -> Unit
    ) {
        summariesRef.child(uid).child(summary.id).setValue(summary.toMap())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val libraryEntry = LibraryDocument(
                        id = summary.id,
                        title = "Summary: ${summary.documentTitle}",
                        author = summary.engineUsed,
                        createdAt = summary.createdAt,
                        documentType = "SUMMARY"
                    )
                    libraryRef.child(uid).child(summary.id).setValue(libraryEntry)
                    callback(true, "Summary generated (${summary.engineUsed})", summary)
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Failed to save summary", summary)
                }
            }
    }

    private fun callGeminiApi(title: String, sourceText: String, variationIndex: Int): String? {
        return runCatching {
            val styleHint = if (variationIndex % 2 == 0) {
                "Write a clear 2-paragraph study summary highlighting the main concepts."
            } else {
                "Write concise bullet-point key takeaways for quick exam revision."
            }
            val prompt = "$styleHint\n\nDocument Title: $title\n\nText:\n${sourceText.take(6000)}"

            val body = JSONObject().put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )

            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${BuildConfig.GEMINI_API_KEY}"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return null

            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(response)
            val text = json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
            text.ifBlank { null }
        }.getOrNull()
    }

    private fun buildOfflineSummary(
        title: String,
        sourceText: String,
        pageCount: Int,
        variationIndex: Int
    ): String {
        val cleanText = sourceText.replace(Regex("\\s+"), " ").trim()
        if (cleanText.isEmpty()) {
            val pageText = if (pageCount == 1) "1 page" else "$pageCount pages"
            return if (variationIndex % 2 == 0) {
                "This summary covers \"$title\" ($pageText). No OCR text was found in this document yet.\n\nScan pages and run Extract Text first so Page2Voice can generate a detailed summary of your content."
            } else {
                "• Document: $title ($pageText)\n• Status: Ready for OCR text extraction\n• Tip: Scan your pages and tap Extract Text to summarize the full text."
            }
        }

        val sentences = cleanText.split(Regex("(?<=[.!?।])\\s+"))
            .map { it.trim() }
            .filter { it.length > 20 }

        if (sentences.isEmpty()) return cleanText.take(500)

        val wordFreq = mutableMapOf<String, Int>()
        cleanText.lowercase().split(Regex("[^a-z0-9\\u0900-\\u097F]+"))
            .filter { it.length > 3 }
            .forEach { w -> wordFreq[w] = (wordFreq[w] ?: 0) + 1 }

        val ranked = sentences.mapIndexed { idx, sentence ->
            val score = sentence.lowercase().split(Regex("[^a-z0-9\\u0900-\\u097F]+"))
                .sumOf { wordFreq[it] ?: 0 }
            Triple(idx, sentence, score)
        }

        val pickCount = minOf(4, sentences.size)
        val selected = if (variationIndex % 2 == 0) {
            ranked.sortedByDescending { it.third }.take(pickCount).sortedBy { it.first }.map { it.second }
        } else {
            ranked.sortedByDescending { it.third }.drop(1).take(pickCount).ifEmpty { ranked.take(pickCount) }
                .sortedBy { it.first }.map { it.second }
        }

        return if (variationIndex % 2 == 0) {
            val mid = (selected.size + 1) / 2
            val p1 = selected.take(mid).joinToString(" ")
            val p2 = selected.drop(mid).joinToString(" ")
            if (p2.isNotBlank()) "$p1\n\n$p2" else p1
        } else {
            selected.joinToString("\n\n") { "• $it" }
        }
    }
}
