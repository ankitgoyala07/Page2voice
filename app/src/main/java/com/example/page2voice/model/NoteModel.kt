package com.example.page2voice.model

data class NoteModel(
    val id: String = "",
    val documentId: String = "",
    val documentTitle: String = "",
    val type: String = "NOTE",
    val content: String = "",
    val highlightedText: String = "",
    val color: String = "",
    val pageIndex: Int? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
