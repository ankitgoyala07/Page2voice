package com.example.page2voice.viewmodel

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel
import com.example.page2voice.model.ReadingProgressModel
import com.example.page2voice.repository.DocumentRepo
import com.example.page2voice.repository.NarrationRepo
import com.example.page2voice.repository.ReaderRepo

class ReaderViewModel(
    private val documentRepo: DocumentRepo,
    private val readerRepo: ReaderRepo,
    private val narrationRepo: NarrationRepo
) : ViewModel() {
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    private val _document = MutableLiveData<DocumentModel?>()
    val document: LiveData<DocumentModel?> get() = _document

    private val _pages = MutableLiveData<List<PageModel>>(emptyList())
    val pages: LiveData<List<PageModel>> get() = _pages

    private val _progress = MutableLiveData(ReadingProgressModel())
    val progress: LiveData<ReadingProgressModel> get() = _progress

    private val _isPlaying = MutableLiveData(false)
    val isPlaying: LiveData<Boolean> get() = _isPlaying

    private val _timer = MutableLiveData("30m")
    val timer: LiveData<String> get() = _timer

    private var countDown: CountDownTimer? = null
    private val current get() = _progress.value ?: ReadingProgressModel()

    // Sentences of the current page
    val sentences: List<String>
        get() = _pages.value?.getOrNull(current.pageIndex)?.ocrText.orEmpty()
            .split(Regex("(?<=[.!?।])\\s+")).filter { it.isNotBlank() }

    fun load(documentId: String) {
        if (_loading.value == true || _document.value != null) return
        _loading.value = true
        readerRepo.getDocument(documentId) { success, msg, doc ->
            if (!success) return@getDocument fail(msg)
            documentRepo.getPages(documentId) { ok, pageMsg, list ->
                if (!ok) return@getPages fail(pageMsg)
                readerRepo.getProgress(documentId) { found, progressMsg, saved ->
                    if (!found) return@getProgress fail(progressMsg)
                    _document.value = doc
                    _pages.value = list
                    _progress.value = saved
                    _loading.value = false
                }
            }
        }
    }

    private fun fail(message: String) {
        _loading.value = false
        _error.value = message
    }

    fun playPause() {
        if (_isPlaying.value == true) pause() else play()
    }

    fun play() {
        if (sentences.isEmpty()) {
            _error.value = "No text on this page"
            return
        }
        if (_isPlaying.value != true) startTimer()
        _isPlaying.value = true
        speakCurrent()
    }

    fun pause() {
        narrationRepo.stop()
        countDown?.cancel()
        _isPlaying.value = false
        save()
    }

    fun seekTo(index: Int) {
        val last = maxOf(sentences.lastIndex, 0)
        _progress.value = current.copy(sentenceIndex = index.coerceIn(0, last))
        if (_isPlaying.value == true) speakCurrent()
    }

    fun skip(step: Int) = seekTo(current.sentenceIndex + step)

    fun selectPage(index: Int) {
        if (index !in _pages.value.orEmpty().indices) return
        pause()
        _progress.value = current.copy(pageIndex = index, sentenceIndex = 0)
        save()
    }

    fun setSpeed(label: String) {
        change(current.copy(speed = label.removeSuffix("x").toDouble()))
    }

    fun setVoice(name: String) {
        change(current.copy(voice = name))
    }

    private fun change(newProgress: ReadingProgressModel) {
        _progress.value = newProgress
        if (_isPlaying.value == true) speakCurrent()
        save()
    }

    fun selectTimer(label: String) {
        _timer.value = label
        if (_isPlaying.value == true) startTimer()
    }

    private fun startTimer() {
        countDown?.cancel()
        val millis = (_timer.value ?: "30m").removeSuffix("m").toLong() * 60_000
        countDown = object : CountDownTimer(millis, millis) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                pause()
            }
        }.start()
    }

    private fun speakCurrent() {
        val text = sentences.getOrNull(current.sentenceIndex) ?: return pause()
        // Keep pitch at 1.0f (or subtle natural variation) to avoid radio distortion
        val pitch = when (current.voice) {
            "Aria" -> 1.03f
            "River" -> 0.97f
            else -> 1.0f
        }
        val language = _document.value?.language ?: "en"
        narrationRepo.speak(text, language, current.speed.toFloat(), pitch, current.voice) { success, msg ->
            if (!success) {
                pause()
                _error.value = msg
            } else if (current.sentenceIndex < sentences.lastIndex) {
                skip(1)
            } else if (current.pageIndex < _pages.value.orEmpty().lastIndex) {
                _progress.value = current.copy(pageIndex = current.pageIndex + 1, sentenceIndex = 0)
                save()
                speakCurrent()
            } else {
                pause()
            }
        }
    }

    private fun save() {
        val id = _document.value?.id ?: return
        readerRepo.saveProgress(id, current) { success, msg ->
            if (!success) _error.value = msg
        }
    }

    fun onErrorShown() {
        _error.value = null
    }

    override fun onCleared() {
        countDown?.cancel()
        save()
        narrationRepo.release()
    }
}

class ReaderViewModelFactory(
    private val documentRepo: DocumentRepo,
    private val readerRepo: ReaderRepo,
    private val narrationRepo: NarrationRepo
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ReaderViewModel(documentRepo, readerRepo, narrationRepo) as T
    }
}