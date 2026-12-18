package com.example.page2voice.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoicePreviewManager(context: Context) {

    private var ttsEngine: TextToSpeech? = null
    private var ttsReady: Boolean = false

    init {
        ttsEngine = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
    }

    fun speakSample(voiceOption: String, onNotReady: () -> Unit = {}) {
        val engine = ttsEngine
        if (engine == null || !ttsReady) {
            onNotReady()
            return
        }
        when {
            voiceOption.contains("UK") -> {
                engine.language = Locale.UK
                engine.setPitch(1.08f)
                engine.setSpeechRate(0.98f)
            }
            voiceOption.contains("IN") -> {
                engine.language = Locale.Builder().setLanguage("en").setRegion("IN").build()
                engine.setPitch(1.0f)
                engine.setSpeechRate(1.02f)
            }
            voiceOption.contains("Maya") -> {
                engine.language = Locale.US
                engine.setPitch(1.18f)
                engine.setSpeechRate(1.0f)
            }
            else -> {
                engine.language = Locale.US
                engine.setPitch(0.94f)
                engine.setSpeechRate(1.0f)
            }
        }
        engine.speak(
            "Hello! This is Page2Voice previewing $voiceOption.",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "voice_preview"
        )
    }

    fun stop() {
        runCatching { ttsEngine?.stop() }
    }

    fun release() {
        runCatching {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        }
        ttsEngine = null
        ttsReady = false
    }
}
