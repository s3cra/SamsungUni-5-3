package com.samsung.uni5_3

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PhotoItem(
    val file: File,
    val createdAt: Long,
)

class PhotoStorage(private val context: Context) {
    private val photosDir: File =
        requireNotNull(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)) {
            "Pictures directory is unavailable"
        }.apply { mkdirs() }

    fun createPhotoFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return File(photosDir, "IMG_${stamp}.jpg")
    }

    fun loadPhotos(): List<PhotoItem> =
        photosDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.extension.equals("jpg", ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
            .map { PhotoItem(it, it.lastModified()) }

    fun exportToGallery(photo: PhotoItem): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, photo.file.name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/samsung-uni-5-3")
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return runCatching {
            resolver.openOutputStream(uri)?.use { output ->
                photo.file.inputStream().use { input -> input.copyTo(output) }
            }
        }.isSuccess
    }
}
