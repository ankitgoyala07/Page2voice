package com.example.page2voice.model

data class DocumentModel (
    var id: String = "",
    var title: String = "My Scanned Document",
    var language: String = "en",
    var pageCount: Int = 0,
    var status: String = "DRAFT",
    var createdAt: Long = System.currentTimeMillis(),
){
    fun toMap(): Map<String, Any?>{
        return mapOf(
            "title" to title,
            "language" to language,
            "pageCount" to pageCount,
            "status" to status,
            "createdAt" to createdAt,
        )
    }
}