package com.example.page2voice.model

data class LibraryDocument(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val createdAt: Long = 0L,
    val documentType: String = "LIBRARY"
)
