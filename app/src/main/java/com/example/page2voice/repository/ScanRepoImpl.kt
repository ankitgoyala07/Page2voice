package com.example.page2voice.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.page2voice.model.ScannedPageModel
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ScanRepoImpl : ScanRepo {

    companion object {
        private val sharedPages = mutableStateListOf<ScannedPageModel>()

        fun createOutputFile(context: Context): File {
            val dir = File(context.cacheDir, "scanned_pages").apply { mkdirs() }
            return File(dir, "page_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        }

        fun decodeScaledBitmap(
            filePath: String,
            maxDimension: Int = 1440,
            rotationDegrees: Int = 0
        ): Bitmap? {
            val file = File(filePath)
            if (!file.exists()) return null
            return try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(filePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

                var sampleSize = 1
                val longest = maxOf(bounds.outWidth, bounds.outHeight)
                while (longest / sampleSize > maxDimension * 2) sampleSize *= 2

                val decoded = BitmapFactory.decodeFile(
                    filePath,
                    BitmapFactory.Options().apply { inSampleSize = sampleSize }
                ) ?: return null

                if (rotationDegrees % 360 == 0) {
                    decoded
                } else {
                    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                    val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                    if (rotated !== decoded) decoded.recycle()
                    rotated
                }
            } catch (_: Throwable) {
                null
            }
        }
    }

    override fun getPages(): SnapshotStateList<ScannedPageModel> = sharedPages

    override fun addPage(page: ScannedPageModel): Int {
        sharedPages.add(page)
        return sharedPages.lastIndex
    }

    override fun replacePageAt(index: Int, newPage: ScannedPageModel) {
        if (index in sharedPages.indices) {
            val old = sharedPages[index]
            sharedPages[index] = newPage
            runCatching { File(old.filePath).delete() }
        } else {
            sharedPages.add(newPage)
        }
    }

    override fun removePageAt(index: Int) {
        if (index in sharedPages.indices) {
            val removed = sharedPages.removeAt(index)
            runCatching { File(removed.filePath).delete() }
        }
    }

    override fun rotatePageAt(index: Int, deltaDegrees: Int) {
        if (index in sharedPages.indices) {
            val current = sharedPages[index]
            val nextRotation = ((current.rotationDegrees + deltaDegrees) % 360 + 360) % 360
            sharedPages[index] = current.copy(rotationDegrees = nextRotation)
        }
    }

    override fun movePage(fromIndex: Int, toIndex: Int) {
        if (fromIndex in sharedPages.indices && toIndex in sharedPages.indices && fromIndex != toIndex) {
            val item = sharedPages.removeAt(fromIndex)
            sharedPages.add(toIndex, item)
        }
    }

    override fun clearAll() {
        val toDelete = sharedPages.toList()
        sharedPages.clear()
        toDelete.forEach { runCatching { File(it.filePath).delete() } }
    }

    override fun saveBitmap(context: Context, bitmap: Bitmap): ScannedPageModel {
        val file = createOutputFile(context)
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out) }
        return ScannedPageModel(filePath = file.absolutePath)
    }

    override fun copyUri(context: Context, uri: Uri): ScannedPageModel? {
        return try {
            val file = createOutputFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            } ?: return null
            if (file.length() <= 0L) {
                file.delete()
                return null
            }
            ScannedPageModel(filePath = file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    override fun decodeBitmap(
        filePath: String,
        maxDimension: Int,
        rotationDegrees: Int
    ): Bitmap? = decodeScaledBitmap(filePath, maxDimension, rotationDegrees)
}
