package com.example.page2voice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.page2voice.model.ListeningSession
import com.example.page2voice.repository.ListeningSessionRepository
import java.util.UUID

class ListeningSessionViewModel(
    private val repository: ListeningSessionRepository = ListeningSessionRepository()
) : ViewModel() {
    private val _historyItems = mutableStateListOf<ListeningSession>()
    val historyItems: List<ListeningSession> get() = _historyItems

    var isHistorySignedIn by mutableStateOf(false)
        private set

    var isHistoryLoading by mutableStateOf(false)
        private set

    var historyError by mutableStateOf<String?>(null)
        private set

    private var historySubscription: ListeningSessionRepository.Subscription? = null

    private var activeSessionId: String? = null
    private var activeTitle: String = ""
    private var startedAt: Long = 0L
    private var segmentStartedAt: Long = 0L

    fun startListening(documentTitle: String) {
        if (activeSessionId != null) return
        activeSessionId = UUID.randomUUID().toString()
        activeTitle = documentTitle
        startedAt = System.currentTimeMillis()
        segmentStartedAt = startedAt
    }

    fun startOrResumeListening(documentTitle: String) {
        startListening(documentTitle)
    }

    fun pauseListening() {
        val sessionId = activeSessionId ?: return
        val sessionTitle = activeTitle
        val listenedSeconds = ((System.currentTimeMillis() - segmentStartedAt) / 1000L).coerceAtLeast(0L)
        activeSessionId = null
        activeTitle = ""
        if (listenedSeconds > 0L) {
            repository.saveSession(
                ListeningSession(
                    id = sessionId,
                    documentTitle = sessionTitle,
                    startedAt = startedAt,
                    durationSeconds = listenedSeconds
                )
            )
        }
    }

    fun stopListening() {
        pauseListening()
    }

    fun loadListeningHistory() {
        historySubscription?.let(repository::removeObserver)
        historySubscription = null
        isHistoryLoading = true
        historyError = null
        _historyItems.clear()

        val subscription = repository.observeSessions(
            onSessionsChanged = { sessions ->
                isHistorySignedIn = true
                isHistoryLoading = false
                historyError = null
                _historyItems.clear()
                _historyItems.addAll(sessions)
            },
            onError = { message ->
                historyError = message
                isHistoryLoading = false
            }
        )
        historySubscription = subscription
        isHistorySignedIn = subscription != null
        if (subscription == null) isHistoryLoading = false
    }

    override fun onCleared() {
        historySubscription?.let(repository::removeObserver)
        historySubscription = null
        super.onCleared()
    }
}
