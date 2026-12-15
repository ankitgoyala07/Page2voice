package com.example.page2voice.model

data class DocumentModel (
    var id: String = "",
    var title: String = "My Scanned Document",
    var language: String = "en",
    var pageCount: Int = 0,
    var status: String = "DRAFT",
    var createdAt: Long = System.currentTimeMillis(),
)