package com.example.page2voice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.repository.DocumentRepo
import androidx.lifecycle.MutableLiveData

class ScanViewModel(val repo: DocumentRepo) : ViewModel() {
    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _error = MutableLiveData<String?>()
    val error: MutableLiveData<String?> get() = _error

    private val _savedDocumentId = MutableLiveData<String?>()
    val savedDocumentId: MutableLiveData<String?> get() = _savedDocumentId

}

class ScanViewModelFactory(private val repo: DocumentRepo) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanViewModel(repo) as T
    }
}