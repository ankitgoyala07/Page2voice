package com.example.page2voice.repository

interface NarrationRepo {
    fun speak(
        text: String,
        language: String,
        speed: Float,
        pitch: Float,
        voiceName: String = "",
        callback: (Boolean, String) -> Unit
    )
    fun stop()
    fun release()
}