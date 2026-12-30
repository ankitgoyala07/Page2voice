package com.example.page2voice.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.model.PageModel
import com.example.page2voice.repository.DocumentRepo
import com.example.page2voice.repository.OcrRepo

class OcrViewModel(val documentRepo: DocumentRepo, val ocrRepo: OcrRepo) : ViewModel() {
    private val _isSuccess = MutableLiveData<Boolean?>()
    val isSuccess: MutableLiveData<Boolean?> get() = _isSuccess
    var errorMessage = ""
        private set
    var failedPage = 0
        private set
    var readablePageCount = 0
        private set
    private var started = false
    private var cancelled = false

    val currentPage = MutableLiveData(0)
    val pageCount = MutableLiveData(0)
    val progress = MutableLiveData(0f)

    fun startOcr(documentId: String, language: String) {
        if (started) return   // don't run twice if the screen rotates
        started = true
        runOcr(documentId, language)
    }

    fun retry(documentId: String, language: String) {
        started = true
        _isSuccess.value = null
        currentPage.value = 0
        runOcr(documentId, language)
    }

    private fun runOcr(documentId: String, language: String) {
        cancelled = false
        failedPage = 0
        readablePageCount = 0
        errorMessage = ""
        progress.value = 0f

        documentRepo.getPages(documentId) { success, msg, pages ->
            if (cancelled) return@getPages
            when {
                !success -> finish(documentId, msg)
                pages.isEmpty() -> finish(documentId, "No pages found")
                else -> {
                    pageCount.value = pages.size
                    processPage(documentId, language, pages, 0, null)
                }
            }
        }
    }

    fun cancel() {
        cancelled = true
    }

    // one page at a time
    private fun processPage(
        documentId: String, language: String,
        pages: List<PageModel>, index: Int, failure: String?
    ) {
        if (cancelled) return
        if (index == pages.size) {
            progress.value = 1f
            finish(documentId, failure)
            return
        }
        pageCount.value = pages.size
        currentPage.value = index + 1
        val page = pages[index]

        ocrRepo.recognizeText(page, language) { success, msg, text ->
            if (cancelled) return@recognizeText
            if (success) {
                readablePageCount++
            } else if (failedPage == 0) {
                failedPage = index + 1
            }
            progress.value = (index + 1f) / pages.size
            val next: (Boolean, String) -> Unit = { saved, saveMsg ->
                val newFailure = if (!success) msg else if (!saved) saveMsg else failure
                processPage(documentId, language, pages, index + 1, newFailure)
            }
            if (success) documentRepo.savePageOcr(documentId, page.id, text, next)
            else documentRepo.markPageFailed(documentId, page.id, msg, next)
        }
    }

    private fun finish(documentId: String, failure: String?) {
        if (cancelled) return
        val status = if (failure == null) "DONE" else "FAILED"
        documentRepo.updateStatus(documentId, status) { saved, saveMsg ->
            if (cancelled) return@updateStatus
            errorMessage = failure ?: if (saved) "" else saveMsg
            _isSuccess.value = failure == null && saved
        }
    }
}

class OcrViewModelFactory(
    private val documentRepo: DocumentRepo,
    private val ocrRepo: OcrRepo
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OcrViewModel(documentRepo, ocrRepo) as T
    }
}
