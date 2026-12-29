package com.example.page2voice.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class NarrationRepoImpl(context: Context) : NarrationRepo {
    private val main = Handler(Looper.getMainLooper())
    private var ready = false
    private var currentId = 0
    private var onFinished: (Boolean, String) -> Unit = { _, _ -> }
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) {
        ready = it == TextToSpeech.SUCCESS
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) {}
            override fun onDone(id: String) = finish(id, true, "Done")
            @Deprecated("Deprecated in Java")
            override fun onError(id: String) = finish(id, false, "Could not read the text")
        })
    }

    // Ignore old sentences and return the result on the main thread
    private fun finish(id: String, success: Boolean, message: String) {
        main.post { if (id == currentId.toString()) onFinished(success, message) }
    }

    override fun speak(text: String, language: String, speed: Float, pitch: Float, callback: (Boolean, String) -> Unit) {
        if (!ready) return callback(false, "Voice is not ready")
        if (tts.setLanguage(Locale.forLanguageTag(language)) < TextToSpeech.LANG_AVAILABLE) {
            return callback(false, "Language not available on this phone")
        }
        onFinished = callback
        tts.setSpeechRate(speed)
        tts.setPitch(pitch)
        val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, (++currentId).toString())
        if (result != TextToSpeech.SUCCESS) callback(false, "Could not read the text")
    }

    override fun stop() {
        currentId++
        tts.stop()
    }

    override fun release() {
        stop()
        tts.shutdown()
    }
}