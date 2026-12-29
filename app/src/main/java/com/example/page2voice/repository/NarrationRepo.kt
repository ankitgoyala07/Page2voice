package com.example.page2voice.repository

interface NarrationRepo {
    fun speak(text: String, language: String, speed: Float, pitch: Float, callback: (Boolean, String) -> Unit)
    fun stop()
    fun release()
}