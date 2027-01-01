package com.example.page2voice.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.DocumentCard
import com.example.page2voice.model.SummaryModel
import com.example.page2voice.repository.SummaryRepo
import com.example.page2voice.repository.SummaryRepoImpl

class SummaryViewModel(val repo: SummaryRepo = SummaryRepoImpl()) : ViewModel() {

    private val _documents = MutableLiveData<List<DocumentCard>>()
    val documents: MutableLiveData<List<DocumentCard>> get() = _documents

    private val _allSummaries = MutableLiveData<List<SummaryModel>>()
    val allSummaries: MutableLiveData<List<SummaryModel>> get() = _allSummaries

    private val _summary = MutableLiveData<SummaryModel?>()
    val summary: MutableLiveData<SummaryModel?> get() = _summary

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    fun getUserDocuments() {
        _loading.value = true
        repo.getUserDocuments { success, _, list ->
            _loading.value = false
            _documents.value = if (success) list else emptyList()
        }
    }

    fun getSavedSummaries() {
        _loading.value = true
        repo.getSavedSummaries { success, _, list ->
            _loading.value = false
            _allSummaries.value = if (success) list else emptyList()
        }
    }

    fun getSummaryById(summaryId: String) {
        _loading.value = true
        repo.getSummaryById(summaryId) { success, _, data ->
            _loading.value = false
            _summary.value = if (success) data else null
        }
    }

    fun generateSummary(
        documentId: String,
        documentTitle: String,
        pageCount: Int,
        variationIndex: Int = 0,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        _loading.value = true
        repo.generateSummary(documentId, documentTitle, pageCount, variationIndex) { success, msg, data ->
            _loading.value = false
            if (success && data != null) {
                _summary.value = data
            }
            callback(success, msg)
        }
    }

    fun deleteSummary(summaryId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteSummary(summaryId, callback)
    }
}
