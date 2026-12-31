package com.example.page2voice.repository

import com.example.page2voice.model.PracticeQuestionModel

interface PracticeQuestionRepo {
    fun getQuestions(
        documentId: String,
        callback: (Boolean, String, List<PracticeQuestionModel>) -> Unit
    )

    fun generateQuestions(
        documentId: String,
        documentTitle: String,
        count: Int,
        startNumber: Int,
        callback: (Boolean, String, List<PracticeQuestionModel>) -> Unit
    )

    fun toggleBookmark(
        documentId: String,
        questionId: String,
        bookmarked: Boolean,
        callback: (Boolean, String) -> Unit
    )

    fun clearQuestions(
        documentId: String,
        callback: (Boolean, String) -> Unit
    )
}
