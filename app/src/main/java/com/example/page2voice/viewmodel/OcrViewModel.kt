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
    private var started = false

    val currentPage = MutableLiveData(0)
    val pageCount = MutableLiveData(0)

    fun startOcr(documentId: String, language: String) {
        if (started) return   // don't run twice if the screen rotates
        started = true

        documentRepo.getPages(documentId) { success, msg, pages ->
            when {
                !success -> finish(documentId, msg)
                pages.isEmpty() -> finish(documentId, "No pages found")
                else -> processPage(documentId, language, pages, 0, null)
            }
        }
    }

    // one page at a time
    private fun processPage(
        documentId: String, language: String,
        pages: List<PageModel>, index: Int, failure: String?
    ) {
        if (index == pages.size) {
            finish(documentId, failure)
            return
        }
        pageCount.value = pages.size
        currentPage.value = index + 1
        val page = pages[index]

        ocrRepo.recognizeText(page, language) { success, msg, text ->
            val next: (Boolean, String) -> Unit = { saved, saveMsg ->
                val newFailure = if (!success) msg else if (!saved) saveMsg else failure
                processPage(documentId, language, pages, index + 1, newFailure)
            }
            if (success) documentRepo.savePageOcr(documentId, page.id, text, next)
            else documentRepo.markPageFailed(documentId, page.id, msg, next)
        }
    }

    private fun finish(documentId: String, failure: String?) {
        val status = if (failure == null) "DONE" else "FAILED"
        documentRepo.updateStatus(documentId, status) { saved, saveMsg ->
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
