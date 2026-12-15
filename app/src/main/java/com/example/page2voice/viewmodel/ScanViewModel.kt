package com.example.page2voice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.repository.DocumentRepo
import androidx.lifecycle.MutableLiveData
import com.example.page2voice.model.ScanSessionStore
import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel

class ScanViewModel(val repo: DocumentRepo) : ViewModel() {
    val pages = ScanSessionStore.pages
    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _error = MutableLiveData<String?>()
    val error: MutableLiveData<String?> get() = _error

    private val _savedDocumentId = MutableLiveData<String?>()
    val savedDocumentId: MutableLiveData<String?> get() = _savedDocumentId


    private val _documentPages = MutableLiveData<List<PageModel>?>()
    val documentPages: MutableLiveData<List<PageModel>?> get() = _documentPages


    // Page actions (in memory, before saving)
    fun rotate(index: Int, degrees: Int) {
        ScanSessionStore.rotatePageAt(index, degrees)
    }

    fun move(from: Int, to: Int) {
        ScanSessionStore.movePage(from, to)
    }

    fun remove(index: Int) {
        ScanSessionStore.removePageAt(index)
    }

    fun clearAll() {
        ScanSessionStore.clearAll()
    }

    // Review screen: Continue button
    fun saveSession() {
        if (_loading.value == true || pages.isEmpty()) return
        _loading.value = true

        val pageModels = pages.mapIndexed { i, p ->
            PageModel(pageIndex = i, imagePath = p.filePath, rotation = p.rotationDegrees)
        }

        repo.createDocument(DocumentModel(), pageModels) { success, msg, docId ->
            _loading.value = false
            if (success) {
                _savedDocumentId.value = docId
            } else {
                _error.value = msg
            }
        }
    }

    // Later screens: load pages of a saved document
    fun getPages(documentId: String) {
        _loading.value = true
        repo.getPages(documentId) { success, msg, list ->
            _loading.value = false
            if (success) {
                _documentPages.value = list
            } else {
                _documentPages.value = emptyList()
                _error.value = msg
            }
        }
    }


    // SelectLanguage screen
    fun saveLanguage(documentId: String, language: String, callback: (Boolean, String) -> Unit) {
        repo.updateLanguage(documentId, language, callback)
    }


    // Reset one-time events
    fun onNavigated() { _savedDocumentId.value = null }
    fun onErrorShown() { _error.value = null }
}

class ScanViewModelFactory(private val repo: DocumentRepo) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanViewModel(repo) as T
    }
}