package com.example.page2voice.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import com.example.page2voice.model.ScannedPageModel
import com.example.page2voice.repository.ScanRepo

class ScanViewModel(val repo: ScanRepo) : ViewModel() {

    val pages: SnapshotStateList<ScannedPageModel> get() = repo.getPages()

    fun addCapturedFile(filePath: String, retakeIndex: Int = -1): Int {
        val newPage = ScannedPageModel(filePath = filePath)
        return if (retakeIndex in pages.indices) {
            repo.replacePageAt(retakeIndex, newPage)
            retakeIndex
        } else {
            repo.addPage(newPage)
        }
    }

    fun addBitmap(context: Context, bitmap: Bitmap, retakeIndex: Int = -1): Int {
        val newPage = repo.saveBitmap(context, bitmap)
        return if (retakeIndex in pages.indices) {
            repo.replacePageAt(retakeIndex, newPage)
            retakeIndex
        } else {
            repo.addPage(newPage)
        }
    }

    fun importUris(context: Context, uris: List<Uri>, retakeIndex: Int = -1): Int {
        val imported = uris.mapNotNull { repo.copyUri(context, it) }
        if (imported.isEmpty()) return -1
        if (retakeIndex in pages.indices && imported.size == 1) {
            repo.replacePageAt(retakeIndex, imported.first())
            return retakeIndex
        }
        var lastIndex = -1
        imported.forEach { lastIndex = repo.addPage(it) }
        return lastIndex
    }

    fun removePage(index: Int) = repo.removePageAt(index)

    fun rotateLeft(index: Int) = repo.rotatePageAt(index, -90)

    fun rotateRight(index: Int) = repo.rotatePageAt(index, 90)

    fun moveLeft(index: Int): Int {
        if (index <= 0) return index
        repo.movePage(index, index - 1)
        return index - 1
    }

    fun moveRight(index: Int): Int {
        if (index >= pages.lastIndex) return index
        repo.movePage(index, index + 1)
        return index + 1
    }

    fun clearAll() = repo.clearAll()

    fun decodeBitmap(filePath: String, maxDimension: Int = 1440, rotationDegrees: Int = 0): Bitmap? =
        repo.decodeBitmap(filePath, maxDimension, rotationDegrees)
}
