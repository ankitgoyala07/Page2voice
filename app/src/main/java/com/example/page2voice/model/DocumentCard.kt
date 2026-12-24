package com.example.page2voice.model

data class DocumentCard(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val progress: Float = 0f,
    val timeLeft: String = "Not started",
    val isNowPlaying: Boolean = false,
    val fileType: String = "Scanned",
    val pageCount: Int = 0,
    val createdAt: Long = 0L
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "subtitle" to subtitle,
            "progress" to progress,
            "timeLeft" to timeLeft,
            "isNowPlaying" to isNowPlaying,
            "fileType" to fileType,
            "pageCount" to pageCount,
            "createdAt" to createdAt
        )
    }
}
