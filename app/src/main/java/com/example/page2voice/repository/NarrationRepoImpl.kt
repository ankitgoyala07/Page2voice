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

    override fun speak(
        text: String,
        language: String,
        speed: Float,
        pitch: Float,
        voiceName: String,
        callback: (Boolean, String) -> Unit
    ) {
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
        val preferMale = voiceName.contains("Male", ignoreCase = true) ||
            voiceName.equals("David", ignoreCase = true)
        val matchedMaleVoice = selectBestVoice(locale, preferMale)
        val cleanText = text.replace(Regex("\\s+"), " ").trim()
        if (cleanText.isEmpty()) {
            return callback(true, "Done")
        }
        onFinished = callback
        tts.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
        // Keep pitch at 1.0f to avoid robotic/radio pitch-shifting distortion
        val effectivePitch = if (preferMale && !matchedMaleVoice) 0.96f else pitch.coerceIn(0.95f, 1.05f)
        tts.setPitch(effectivePitch)
        val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, (++currentId).toString())
        if (result != TextToSpeech.SUCCESS) callback(false, "Could not read the text")
    }

    private fun selectBestVoice(locale: Locale, preferMale: Boolean): Boolean {
        val available = runCatching { tts.voices }.getOrNull().orEmpty()
        val matching = available.filter {
            it.locale.language == locale.language && !it.isNetworkConnectionRequired
        }
        val maleTokens = listOf("male", "iol", "iom", "gbd", "tpd", "sfg")
        val femaleTokens = listOf("female", "iog", "sfg-f", "tpf", "gba", "gbc")

        fun isMaleVoice(v: Voice): Boolean {
            val name = v.name.lowercase()
            val features = v.features.orEmpty().joinToString(" ").lowercase()
            return maleTokens.any { name.contains(it) || features.contains(it) } &&
                !name.contains("female")
        }

        fun isFemaleVoice(v: Voice): Boolean {
            val name = v.name.lowercase()
            val features = v.features.orEmpty().joinToString(" ").lowercase()
            return femaleTokens.any { name.contains(it) || features.contains(it) }
        }

        val best = matching
            .sortedWith(
                compareByDescending<Voice> {
                    if (preferMale) isMaleVoice(it) else isFemaleVoice(it)
                }
                    .thenByDescending { it.locale.country == locale.country }
                    .thenByDescending { it.quality }
                    .thenBy { it.latency }
            )
            .firstOrNull()
        if (best != null) {
            tts.voice = best
            return isMaleVoice(best)
        }
        return false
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