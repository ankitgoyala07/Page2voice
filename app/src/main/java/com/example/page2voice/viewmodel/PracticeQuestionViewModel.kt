package com.example.page2voice.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.PracticeQuestionModel
import com.example.page2voice.repository.PracticeQuestionRepo
import com.example.page2voice.repository.PracticeQuestionRepoImpl

class PracticeQuestionViewModel(
    val repo: PracticeQuestionRepo = PracticeQuestionRepoImpl()
) : ViewModel() {

    private val _questions = MutableLiveData<List<PracticeQuestionModel>>()
    val questions: MutableLiveData<List<PracticeQuestionModel>> get() = _questions

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _generating = MutableLiveData<Boolean>()
    val generating: MutableLiveData<Boolean> get() = _generating

    fun getQuestions(
        documentId: String,
        documentTitle: String,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        _loading.value = true
        repo.getQuestions(documentId) { success, msg, list ->
            _loading.value = false
            if (success && list.isNotEmpty()) {
                _questions.value = list
                callback(true, msg)
            } else if (success) {
                generateMoreQuestions(documentId, documentTitle, 3, callback)
            } else {
                _questions.value = emptyList()
                callback(false, msg)
            }
        }
    }

    fun generateMoreQuestions(
        documentId: String,
        documentTitle: String,
        count: Int = 3,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val currentList = _questions.value.orEmpty()
        val nextStart = (currentList.maxOfOrNull { it.questionNumber } ?: 0) + 1
        _generating.value = true

        repo.generateQuestions(documentId, documentTitle, count, nextStart) { success, msg, newItems ->
            _generating.value = false
            if (success) {
                _questions.value = currentList + newItems
            }
            callback(success, msg)
        }
    }

    fun toggleBookmark(
        documentId: String,
        question: PracticeQuestionModel,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val nextBookmarked = !question.bookmarked
        val updated = _questions.value.orEmpty().map {
            if (it.id == question.id) it.copy(bookmarked = nextBookmarked) else it
        }
        _questions.value = updated
        repo.toggleBookmark(documentId, question.id, nextBookmarked, callback)
    }

    fun clearQuestions(
        documentId: String,
        callback: (Boolean, String) -> Unit
    ) {
        repo.clearQuestions(documentId) { success, msg ->
            if (success) {
                _questions.value = emptyList()
            }
            callback(success, msg)
        }
    }
}
