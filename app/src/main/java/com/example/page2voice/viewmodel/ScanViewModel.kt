package com.example.page2voice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.repository.DocumentRepo

class ScanViewModel(val repo: DocumentRepo) : ViewModel() {

}

class ScanViewModelFactory(private val repo: DocumentRepo) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanViewModel(repo) as T
    }
}