package com.example.page2voice.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.page2voice.model.ScannedPageModel

interface ScanRepo {
    fun getPages(): SnapshotStateList<ScannedPageModel>
    fun addPage(page: ScannedPageModel): Int
    fun replacePageAt(index: Int, newPage: ScannedPageModel)
    fun removePageAt(index: Int)
    fun rotatePageAt(index: Int, deltaDegrees: Int)
    fun movePage(fromIndex: Int, toIndex: Int)
    fun clearAll()
    fun saveBitmap(context: Context, bitmap: Bitmap): ScannedPageModel
    fun copyUri(context: Context, uri: Uri): ScannedPageModel?
    fun decodeBitmap(filePath: String, maxDimension: Int = 1440, rotationDegrees: Int = 0): Bitmap?
}
