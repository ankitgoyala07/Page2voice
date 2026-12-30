package com.example.page2voice.repository

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

class NarrationRepoImpl(context: Context) : NarrationRepo {
    private val main = Handler(Looper.getMainLooper())
    private var ready = false
    private var currentId = 0
    private var onFinished: (Boolean, String) -> Unit = { _, _ -> }
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) {
        ready = it == TextToSpeech.SUCCESS
        if (ready) {
            configureAudio()
        }
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) {}
            override fun onDone(id: String) = finish(id, true, "Done")
            @Deprecated("Deprecated in Java")
            override fun onError(id: String) = finish(id, false, "Could not read the text")
        })
    }

    private fun configureAudio() {
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
    }

    // Ignore old sentences and return the result on the main thread
    private fun finish(id: String, success: Boolean, message: String) {
        main.post { if (id == currentId.toString()) onFinished(success, message) }
    }

    override fun speak(text: String, language: String, speed: Float, pitch: Float, callback: (Boolean, String) -> Unit) {
        if (!ready) return callback(false, "Voice is not ready")
        val locale = when (language) {
            "en" -> Locale.US
            "ne" -> Locale.forLanguageTag("ne-NP")
            else -> Locale.forLanguageTag(language)
        }
        val langResult = tts.setLanguage(locale)
        if (langResult < TextToSpeech.LANG_AVAILABLE) {
            return callback(false, "Language not available on this phone")
        }
        selectBestVoice(locale)
        val cleanText = text.replace(Regex("\\s+"), " ").trim()
        if (cleanText.isEmpty()) {
            return callback(true, "Done")
        }
        onFinished = callback
        tts.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
        tts.setPitch(pitch.coerceIn(0.80f, 1.05f))
        val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, (++currentId).toString())
        if (result != TextToSpeech.SUCCESS) callback(false, "Could not read the text")
    }

    private fun selectBestVoice(locale: Locale) {
        val available = runCatching { tts.voices }.getOrNull().orEmpty()
        val matching = available.filter {
            it.locale.language == locale.language && !it.isNetworkConnectionRequired
        }
        val best = matching
            .sortedWith(
                compareByDescending<Voice> { it.locale.country == locale.country }
                    .thenByDescending { it.quality }
                    .thenBy { it.latency }
            )
            .firstOrNull()
        if (best != null) {
            tts.voice = best
        }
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