package com.example.page2voice.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ScannedPage(
    val id: String = UUID.randomUUID().toString(),
    val filePath: String,
    val rotationDegrees: Int = 0,
    val capturedAt: Long = System.currentTimeMillis()
)

object ScanSessionStore {
    private val _pages = mutableStateListOf<ScannedPage>()
    val pages: SnapshotStateList<ScannedPage> get() = _pages

    fun createOutputFile(context: Context): File {
        val dir = File(context.cacheDir, "scanned_pages").apply { mkdirs() }
        return File(dir, "page_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
    }

    fun saveBitmapAsPage(context: Context, bitmap: Bitmap): ScannedPage {
        val file = createOutputFile(context)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        return ScannedPage(filePath = file.absolutePath)
    }

    fun copyUriAsPage(context: Context, uri: Uri): ScannedPage? {
        return try {
            val file = createOutputFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (file.length() <= 0L) {
                file.delete()
                return null
            }
            ScannedPage(filePath = file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    fun addPage(page: ScannedPage): Int {
        _pages.add(page)
        return _pages.lastIndex
    }

    fun replacePageAt(index: Int, newPage: ScannedPage) {
        if (index in _pages.indices) {
            val old = _pages[index]
            _pages[index] = newPage
            runCatching { File(old.filePath).delete() }
        } else {
            _pages.add(newPage)
        }
    }

    fun removePageAt(index: Int) {
        if (index in _pages.indices) {
            val removed = _pages.removeAt(index)
            runCatching { File(removed.filePath).delete() }
        }
    }

    fun rotatePageAt(index: Int, deltaDegrees: Int) {
        if (index in _pages.indices) {
            val current = _pages[index]
            val nextRotation = ((current.rotationDegrees + deltaDegrees) % 360 + 360) % 360
            _pages[index] = current.copy(rotationDegrees = nextRotation)
        }
    }

    fun movePage(fromIndex: Int, toIndex: Int) {
        if (fromIndex in _pages.indices && toIndex in _pages.indices && fromIndex != toIndex) {
            val item = _pages.removeAt(fromIndex)
            _pages.add(toIndex, item)
        }
    }

    fun clearAll() {
        val toDelete = _pages.toList()
        _pages.clear()
        toDelete.forEach { page ->
            runCatching { File(page.filePath).delete() }
        }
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
            while (longest / sampleSize > maxDimension * 2) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(filePath, opts) ?: return null
            if (rotationDegrees % 360 == 0) {
                decoded
            } else {
                val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                val rotated = Bitmap.createBitmap(
                    decoded, 0, 0, decoded.width, decoded.height, matrix, true
                )
                if (rotated !== decoded) decoded.recycle()
                rotated
            }
        } catch (_: Throwable) {
            null
        }
    }
}
