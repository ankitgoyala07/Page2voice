package com.example.page2voice.model

data class ListeningSession(
    val id: String = "",
    val documentTitle: String = "",
    val startedAt: Long = 0L,
    val durationSeconds: Long = 0L
)
