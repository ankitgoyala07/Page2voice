package com.example.page2voice.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.DocumentCard
import com.example.page2voice.repository.HomeRepo
import com.example.page2voice.repository.HomeRepoImpl

class HomeViewModel(val repo: HomeRepo = HomeRepoImpl()) : ViewModel() {

    private val _documents = mutableStateListOf<DocumentCard>()
    val documents: List<DocumentCard> get() = _documents

    var userFirstName by mutableStateOf("Reader")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var started = false

    fun loadHomeData() {
        if (started) return
        started = true
        isLoading = true

        repo.getCurrentUserFirstName { firstName ->
            userFirstName = firstName
        }

        repo.observeDocuments { success, message, list ->
            isLoading = false
            if (success) {
                errorMessage = null
                _documents.clear()
                _documents.addAll(list)
            } else {
                errorMessage = message
            }
        }
    }

    fun refreshUserName() {
        repo.getCurrentUserFirstName { firstName ->
            userFirstName = firstName
        }
    }

    fun togglePlayPause(document: DocumentCard) {
        val index = _documents.indexOfFirst {
            (document.id.isNotEmpty() && it.id == document.id) || it.title == document.title
        }
        if (index == -1) return

        val nextPlaying = !_documents[index].isNowPlaying
        for (i in _documents.indices) {
            val item = _documents[i]
            val shouldPlay = i == index && nextPlaying
            if (item.isNowPlaying != shouldPlay) {
                _documents[i] = item.copy(isNowPlaying = shouldPlay)
                if (item.id.isNotEmpty()) {
                    repo.updatePlaybackState(item.id, shouldPlay)
                }
            }
        }
    }

    fun uploadPdf(context: Context, uri: Uri, callback: (Boolean, String) -> Unit) {
        repo.uploadPdfDocument(context, uri, callback)
    }

    fun deleteDocument(documentId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteDocument(documentId, callback)
    }

    override fun onCleared() {
        repo.stopObserving()
        super.onCleared()
    }
}
