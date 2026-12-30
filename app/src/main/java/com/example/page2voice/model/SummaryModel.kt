package com.example.page2voice.model

data class SummaryModel(
    val id: String = "",
    val documentId: String = "",
    val documentTitle: String = "My Scanned Document",
    val pageCount: Int = 0,
    val summaryText: String = "",
    val readTimeLabel: String = "1 min read",
    val engineUsed: String = "On-device",
    val createdAt: Long = 0L
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "documentId" to documentId,
            "documentTitle" to documentTitle,
            "pageCount" to pageCount,
            "summaryText" to summaryText,
            "readTimeLabel" to readTimeLabel,
            "engineUsed" to engineUsed,
            "createdAt" to createdAt
        )
    }
}
