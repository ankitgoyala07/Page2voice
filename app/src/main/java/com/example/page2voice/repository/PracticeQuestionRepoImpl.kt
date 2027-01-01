package com.example.page2voice.repository

import android.os.Handler
import android.os.Looper
import com.example.page2voice.BuildConfig
import com.example.page2voice.model.PracticeQuestionModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class PracticeQuestionRepoImpl : PracticeQuestionRepo {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { FirebaseDatabase.getInstance() }
    private val pagesRef by lazy { database.getReference("pages") }
    private val questionsRef by lazy { database.getReference("practiceQuestions") }
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun getQuestions(
        documentId: String,
        callback: (Boolean, String, List<PracticeQuestionModel>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in first", emptyList())
            return
        }

        val docKey = documentId.ifBlank { "default" }
        questionsRef.child(uid).child(docKey)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<PracticeQuestionModel>()
                    for (child in snapshot.children) {
                        val item = child.getValue(PracticeQuestionModel::class.java)
                        if (item != null) {
                            list.add(item.copy(id = child.key.orEmpty()))
                        }
                    }
                    list.sortBy { it.questionNumber }
                    callback(true, "Questions loaded", list)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, emptyList())
                }
            })
    }

    override fun generateQuestions(
        documentId: String,
        documentTitle: String,
        count: Int,
        startNumber: Int,
        callback: (Boolean, String, List<PracticeQuestionModel>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in to generate questions", emptyList())
            return
        }

        if (documentId.isBlank()) {
            createAndSaveQuestions(uid, "default", documentTitle, "", count, startNumber, callback)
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
                    createAndSaveQuestions(uid, documentId, documentTitle, combinedText, count, startNumber, callback)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, error.message, emptyList())
                }
            })
    }

    override fun toggleBookmark(
        documentId: String,
        questionId: String,
        bookmarked: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null || questionId.isBlank()) {
            callback(false, "User not logged in")
            return
        }

        val docKey = documentId.ifBlank { "default" }
        questionsRef.child(uid).child(docKey).child(questionId).child("bookmarked")
            .setValue(bookmarked)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, if (bookmarked) "Question bookmarked" else "Bookmark removed")
                } else {
                    callback(false, task.exception?.localizedMessage ?: "Could not update bookmark")
                }
            }
    }

    override fun clearQuestions(
        documentId: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "User not logged in")
            return
        }

        val docKey = documentId.ifBlank { "default" }
        questionsRef.child(uid).child(docKey).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, "Practice questions cleared")
            } else {
                callback(false, task.exception?.localizedMessage ?: "Could not clear questions")
            }
        }
    }

    private fun createAndSaveQuestions(
        uid: String,
        docKey: String,
        documentTitle: String,
        sourceText: String,
        count: Int,
        startNumber: Int,
        callback: (Boolean, String, List<PracticeQuestionModel>) -> Unit
    ) {
        Thread {
            val geminiList = if (BuildConfig.GEMINI_API_KEY.isNotBlank() && sourceText.isNotBlank()) {
                callGeminiQuestions(docKey, documentTitle, sourceText, count, startNumber)
            } else {
                null
            }

            val rawList = geminiList ?: buildOfflineQuestions(docKey, documentTitle, sourceText, count, startNumber)
            val engine = if (geminiList != null) "Gemini AI" else "On-device"

            val updates = HashMap<String, Any?>()
            val savedModels = mutableListOf<PracticeQuestionModel>()
            val baseTime = System.currentTimeMillis()

            for ((offset, item) in rawList.withIndex()) {
                val id = questionsRef.child(uid).child(docKey).push().key ?: "${baseTime}_$offset"
                val model = item.copy(id = id, createdAt = baseTime + offset)
                updates[id] = model.toMap()
                savedModels.add(model)
            }

            mainHandler.post {
                questionsRef.child(uid).child(docKey).updateChildren(updates)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            callback(true, "Generated ${savedModels.size} questions ($engine)", savedModels)
                        } else {
                            callback(false, task.exception?.localizedMessage ?: "Failed to save questions", emptyList())
                        }
                    }
            }
        }.start()
    }

    private fun callGeminiQuestions(
        documentId: String,
        title: String,
        sourceText: String,
        count: Int,
        startNumber: Int
    ): List<PracticeQuestionModel>? {
        return runCatching {
            val prompt = "Create $count short-answer exam practice questions starting at question number $startNumber from this document. " +
                "Return ONLY a JSON array where each item has keys: topicTag, questionText, suggestedAnswer, sourceLabel.\n\n" +
                "Document Title: $title\n\nText:\n${sourceText.take(6000)}"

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
            val text = JSONObject(response)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val array = JSONArray(text)
            val result = mutableListOf<PracticeQuestionModel>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val qText = obj.optString("questionText").trim()
                val aText = obj.optString("suggestedAnswer").trim()
                if (qText.isNotEmpty() && aText.isNotEmpty()) {
                    result.add(
                        PracticeQuestionModel(
                            documentId = documentId,
                            documentTitle = title,
                            questionNumber = startNumber + result.size,
                            topicTag = obj.optString("topicTag", "Key Concept").ifBlank { "Key Concept" },
                            questionText = qText,
                            suggestedAnswer = aText,
                            sourceLabel = obj.optString("sourceLabel", title).ifBlank { title },
                            confidence = "Gemini AI"
                        )
                    )
                }
            }
            result.ifEmpty { null }
        }.getOrNull()
    }

    private fun buildOfflineQuestions(
        documentId: String,
        title: String,
        sourceText: String,
        count: Int,
        startNumber: Int
    ): List<PracticeQuestionModel> {
        val cleanText = sourceText.replace(Regex("\\s+"), " ").trim()
        val sentences = cleanText.split(Regex("(?<=[.!?।])\\s+"))
            .map { it.trim() }
            .filter { it.length > 25 }

        val tags = listOf("Core Concept", "Key Idea", "Application", "Analysis", "Revision", "Summary Check")
        val templates = listOf(
            "Explain the main idea discussed regarding \"%s\" in %s.",
            "Why is \"%s\" significant according to %s?",
            "How does %s describe \"%s\" and its impact?",
            "Summarize the key point about \"%s\" from %s.",
            "What conclusion can be drawn about \"%s\" in %s?",
            "Compare or explain the concept of \"%s\" covered in %s."
        )

        val result = mutableListOf<PracticeQuestionModel>()
        for (i in 0 until count) {
            val qNum = startNumber + i
            val tag = tags[(qNum - 1) % tags.size]
            if (sentences.isNotEmpty()) {
                val sentence = sentences[(qNum - 1) % sentences.size]
                val keyword = sentence.split(Regex("\\s+"))
                    .firstOrNull { it.length > 5 && it.all { ch -> ch.isLetter() } }
                    ?: "this topic"
                val template = templates[(qNum - 1) % templates.size]
                val question = if ((qNum - 1) % templates.size == 2) {
                    template.format(title, keyword.lowercase())
                } else {
                    template.format(keyword.lowercase(), title)
                }
                result.add(
                    PracticeQuestionModel(
                        documentId = documentId,
                        documentTitle = title,
                        questionNumber = qNum,
                        topicTag = tag,
                        questionText = question,
                        suggestedAnswer = sentence,
                        sourceLabel = "Source: $title",
                        confidence = "On-device"
                    )
                )
            } else {
                val fallbackPrompts = listOf(
                    "What is the primary goal or theme of \"$title\"?" to
                        "Scan pages and run Extract Text on \"$title\" so Page2Voice can generate detailed answers directly from your document.",
                    "Which key concepts from \"$title\" are most important to review?" to
                        "Focus on core definitions, main arguments, and supporting examples across the document.",
                    "How can the ideas in \"$title\" be applied in practice?" to
                        "Connect each chapter's main takeaway to real-world examples or exam scenarios."
                )
                val (q, a) = fallbackPrompts[(qNum - 1) % fallbackPrompts.size]
                result.add(
                    PracticeQuestionModel(
                        documentId = documentId,
                        documentTitle = title,
                        questionNumber = qNum,
                        topicTag = tag,
                        questionText = q,
                        suggestedAnswer = a,
                        sourceLabel = "Source: $title",
                        confidence = "On-device"
                    )
                )
            }
        }
        return result
    }
}
