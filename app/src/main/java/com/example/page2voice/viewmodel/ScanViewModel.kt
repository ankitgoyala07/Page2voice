package com.example.page2voice.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.model.DocumentModel
import com.example.page2voice.model.PageModel
import com.example.page2voice.model.ScannedPageModel
import com.example.page2voice.repository.DocumentRepo
import com.example.page2voice.repository.DocumentRepoImpl
import com.example.page2voice.repository.ScanRepo
import com.example.page2voice.repository.ScanRepoImpl

class ScanViewModel(
    val scanRepo: ScanRepo = ScanRepoImpl(),
    private val documentRepo: DocumentRepo? = null
) : ViewModel() {

    constructor(repo: DocumentRepo) : this(ScanRepoImpl(), repo)

    private val activeDocumentRepo: DocumentRepo by lazy {
        documentRepo ?: DocumentRepoImpl()
    }

    val pages: SnapshotStateList<ScannedPageModel> get() = scanRepo.getPages()

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _error = MutableLiveData<String?>()
    val error: MutableLiveData<String?> get() = _error

    private val _savedDocumentId = MutableLiveData<String?>()
    val savedDocumentId: MutableLiveData<String?> get() = _savedDocumentId

    private val _documentPages = MutableLiveData<List<PageModel>?>()
    val documentPages: MutableLiveData<List<PageModel>?> get() = _documentPages

    // Local scan session actions
    fun addCapturedFile(filePath: String, retakeIndex: Int = -1): Int {
        val newPage = ScannedPageModel(filePath = filePath)
        return if (retakeIndex in pages.indices) {
            scanRepo.replacePageAt(retakeIndex, newPage)
            retakeIndex
        } else {
            scanRepo.addPage(newPage)
        }
    }

    fun addBitmap(context: Context, bitmap: Bitmap, retakeIndex: Int = -1): Int {
        val newPage = scanRepo.saveBitmap(context, bitmap)
        return if (retakeIndex in pages.indices) {
            scanRepo.replacePageAt(retakeIndex, newPage)
            retakeIndex
        } else {
            scanRepo.addPage(newPage)
        }
    }

    fun importUris(context: Context, uris: List<Uri>, retakeIndex: Int = -1): Int {
        val imported = uris.mapNotNull { scanRepo.copyUri(context, it) }
        if (imported.isEmpty()) return -1
        if (retakeIndex in pages.indices && imported.size == 1) {
            scanRepo.replacePageAt(retakeIndex, imported.first())
            return retakeIndex
        }
        var lastIndex = -1
        imported.forEach { lastIndex = scanRepo.addPage(it) }
        return lastIndex
    }

    fun removePage(index: Int) = scanRepo.removePageAt(index)
    fun remove(index: Int) = scanRepo.removePageAt(index)

    fun rotateLeft(index: Int) = scanRepo.rotatePageAt(index, -90)
    fun rotateRight(index: Int) = scanRepo.rotatePageAt(index, 90)
    fun rotate(index: Int, degrees: Int) = scanRepo.rotatePageAt(index, degrees)

    fun moveLeft(index: Int): Int {
        if (index <= 0) return index
        scanRepo.movePage(index, index - 1)
        return index - 1
    }

    fun moveRight(index: Int): Int {
        if (index >= pages.lastIndex) return index
        scanRepo.movePage(index, index + 1)
        return index + 1
    }

    fun move(from: Int, to: Int) = scanRepo.movePage(from, to)

    fun clearAll() = scanRepo.clearAll()

    fun decodeBitmap(filePath: String, maxDimension: Int = 1440, rotationDegrees: Int = 0): Bitmap? =
        scanRepo.decodeBitmap(filePath, maxDimension, rotationDegrees)

    // Firebase document actions
    fun saveSession(onResult: (Boolean, String, String?) -> Unit = { _, _, _ -> }) {
        if (_loading.value == true || pages.isEmpty()) return
        _loading.value = true

        val pageModels = pages.mapIndexed { i, p ->
            PageModel(pageIndex = i, imagePath = p.filePath, rotation = p.rotationDegrees)
        }

        activeDocumentRepo.createDocument(DocumentModel(), pageModels) { success, msg, docId ->
            _loading.value = false
            if (success) {
                _savedDocumentId.value = docId
            } else {
                _error.value = msg
            }
            onResult(success, msg, docId)
        }
    }

    fun getPages(documentId: String) {
        _loading.value = true
        activeDocumentRepo.getPages(documentId) { success, msg, list ->
            _loading.value = false
            if (success) {
                _documentPages.value = list
            } else {
                _documentPages.value = emptyList()
                _error.value = msg
            }
        }
    }

    fun saveLanguage(documentId: String, language: String, callback: (Boolean, String) -> Unit) {
        activeDocumentRepo.updateLanguage(documentId, language, callback)
    }

    fun onNavigated() { _savedDocumentId.value = null }
    fun onErrorShown() { _error.value = null }
}

class ScanViewModelFactory(private val repo: DocumentRepo) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ScanViewModel(repo) as T
    }
}
