package com.example.page2voice.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.page2voice.model.ScannedPage

class ScanRepoImpl : ScanRepo {

    override fun getPages(): SnapshotStateList<ScannedPage> = ScanSessionStore.pages

    override fun addPage(page: ScannedPage): Int = ScanSessionStore.addPage(page)

    override fun replacePageAt(index: Int, newPage: ScannedPage) =
        ScanSessionStore.replacePageAt(index, newPage)

    override fun removePageAt(index: Int) = ScanSessionStore.removePageAt(index)

    override fun rotatePageAt(index: Int, deltaDegrees: Int) =
        ScanSessionStore.rotatePageAt(index, deltaDegrees)

    override fun movePage(fromIndex: Int, toIndex: Int) =
        ScanSessionStore.movePage(fromIndex, toIndex)

    override fun clearAll() = ScanSessionStore.clearAll()

    override fun saveBitmap(context: Context, bitmap: Bitmap): ScannedPage =
        ScanSessionStore.saveBitmapAsPage(context, bitmap)

    override fun copyUri(context: Context, uri: Uri): ScannedPage? =
        ScanSessionStore.copyUriAsPage(context, uri)

    override fun decodeBitmap(
        filePath: String,
        maxDimension: Int,
        rotationDegrees: Int
    ): Bitmap? = ScanSessionStore.decodeScaledBitmap(filePath, maxDimension, rotationDegrees)
}
