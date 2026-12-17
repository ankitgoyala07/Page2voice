package com.example.page2voice.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.page2voice.model.ScannedPage

interface ScanRepo {
    fun getPages(): SnapshotStateList<ScannedPage>
    fun addPage(page: ScannedPage): Int
    fun replacePageAt(index: Int, newPage: ScannedPage)
    fun removePageAt(index: Int)
    fun rotatePageAt(index: Int, deltaDegrees: Int)
    fun movePage(fromIndex: Int, toIndex: Int)
    fun clearAll()
    fun saveBitmap(context: Context, bitmap: Bitmap): ScannedPage
    fun copyUri(context: Context, uri: Uri): ScannedPage?
    fun decodeBitmap(filePath: String, maxDimension: Int = 1440, rotationDegrees: Int = 0): Bitmap?
}
