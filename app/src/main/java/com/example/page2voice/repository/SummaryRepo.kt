package com.example.page2voice.repository

import com.example.page2voice.model.DocumentCard
import com.example.page2voice.model.SummaryModel

interface SummaryRepo {
    fun getUserDocuments(callback: (Boolean, String, List<DocumentCard>) -> Unit)
    fun getSavedSummaries(callback: (Boolean, String, List<SummaryModel>) -> Unit)
    fun getSummaryById(summaryId: String, callback: (Boolean, String, SummaryModel?) -> Unit)
    fun generateSummary(
        documentId: String,
        documentTitle: String,
        pageCount: Int,
        variationIndex: Int = 0,
        callback: (Boolean, String, SummaryModel?) -> Unit
    )
    fun deleteSummary(summaryId: String, callback: (Boolean, String) -> Unit)
}
