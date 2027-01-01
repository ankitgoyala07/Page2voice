package com.example.page2voice.model

data class PracticeQuestionModel(
    val id: String = "",
    val documentId: String = "",
    val documentTitle: String = "My Scanned Document",
    val questionNumber: Int = 1,
    val topicTag: String = "Key Concept",
    val questionText: String = "",
    val suggestedAnswer: String = "",
    val sourceLabel: String = "Scanned Document",
    val confidence: String = "High Confidence",
    val bookmarked: Boolean = false,
    val createdAt: Long = 0L
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "documentId" to documentId,
            "documentTitle" to documentTitle,
            "questionNumber" to questionNumber,
            "topicTag" to topicTag,
            "questionText" to questionText,
            "suggestedAnswer" to suggestedAnswer,
            "sourceLabel" to sourceLabel,
            "confidence" to confidence,
            "bookmarked" to bookmarked,
            "createdAt" to createdAt
        )
    }
}
