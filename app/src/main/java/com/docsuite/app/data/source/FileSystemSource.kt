package com.docsuite.app.data.source

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import com.docsuite.app.domain.model.DocumentType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import javax.inject.Inject

/**
 * Handles all file system operations through SAF (Storage Access Framework)
 * and ContentResolver for scoped-storage compliance.
 */
class FileSystemSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Resolves a content URI to file metadata (name, size, MIME type).
     * Works with SAF URIs and MediaStore URIs.
     */
    fun getFileMetadata(uri: Uri): FileMetadata? {
        return try {
            val cursor: Cursor? = context.contentResolver.query(
                uri, null, null, null, null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                    val name = if (nameIndex >= 0) it.getString(nameIndex) else "Unknown"
                    val size = if (sizeIndex >= 0) it.getLong(sizeIndex) else 0L
                    val mimeType = context.contentResolver.getType(uri) ?: guessMimeType(name)
                    FileMetadata(name = name, sizeBytes = size, mimeType = mimeType)
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Opens an InputStream for the given URI.
     * Caller is responsible for closing the stream.
     */
    fun openInputStream(uri: Uri): InputStream? {
        return try {
            context.contentResolver.openInputStream(uri)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Persists URI permission so the app can access the file across reboots.
     */
    fun persistUriPermission(uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // Write permission may not be available; try read-only
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Permission could not be persisted; file will work for this session only
            }
        }
    }

    /**
     * Returns the app's internal cache directory for temporary file operations.
     */
    fun getCacheDir(): File = context.cacheDir

    /**
     * Returns a dedicated thumbnails directory inside internal storage.
     */
    fun getThumbnailsDir(): File {
        val dir = File(context.filesDir, "thumbnails")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Returns a dedicated directory for exported/converted files.
     */
    fun getOutputDir(): File {
        val dir = File(context.filesDir, "output")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun guessMimeType(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "pdf" -> "application/pdf"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "doc" -> "application/msword"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "ppt" -> "application/vnd.ms-powerpoint"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "xls" -> "application/vnd.ms-excel"
            "txt", "md", "csv", "log" -> "text/plain"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "application/octet-stream"
        }
    }

    data class FileMetadata(
        val name: String,
        val sizeBytes: Long,
        val mimeType: String
    )
}
