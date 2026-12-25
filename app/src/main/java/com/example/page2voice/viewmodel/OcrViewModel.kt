package com.example.page2voice.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
