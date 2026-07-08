package com.docsuite.app.util

import android.net.Uri

/**
 * Utility functions for file operations.
 */
object FileUtils {

    /**
     * Returns a human-readable MIME type label.
     */
    fun getMimeTypeLabel(mimeType: String): String = when (mimeType) {
        Constants.MIME_PDF -> "PDF Document"
        Constants.MIME_DOCX, Constants.MIME_DOC -> "Word Document"
        Constants.MIME_PPTX, Constants.MIME_PPT -> "PowerPoint"
        Constants.MIME_XLSX, Constants.MIME_XLS -> "Excel Spreadsheet"
        Constants.MIME_TXT -> "Text File"
        else -> when {
            mimeType.startsWith("image/") -> "Image"
            mimeType.startsWith("text/") -> "Text File"
            else -> "Document"
        }
    }

    /**
     * Extracts file extension from a filename or URI string.
     */
    fun getExtension(name: String): String {
        return name.substringAfterLast('.', "").lowercase()
    }

    /**
     * Returns the icon resource name for a given MIME type.
     * Used for mapping to Material icons in the UI.
     */
    fun getFileIconRes(mimeType: String): String = when (mimeType) {
        Constants.MIME_PDF -> "ic_pdf"
        Constants.MIME_DOCX, Constants.MIME_DOC -> "ic_docx"
        Constants.MIME_PPTX, Constants.MIME_PPT -> "ic_pptx"
        Constants.MIME_XLSX, Constants.MIME_XLS -> "ic_xlsx"
        Constants.MIME_TXT -> "ic_txt"
        else -> when {
            mimeType.startsWith("image/") -> "ic_image"
            else -> "ic_file"
        }
    }

    /**
     * Formats a timestamp into a relative or absolute date string.
     */
    fun formatTimestamp(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60_000 -> "Just now"
            diff < 3_600_000 -> "${diff / 60_000}m ago"
            diff < 86_400_000 -> "${diff / 3_600_000}h ago"
            diff < 604_800_000 -> "${diff / 86_400_000}d ago"
            else -> {
                val sdf = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
                sdf.format(java.util.Date(timestamp))
            }
        }
    }
}
