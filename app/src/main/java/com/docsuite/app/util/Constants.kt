package com.docsuite.app.util

object Constants {
    // MIME Types
    const val MIME_PDF = "application/pdf"
    const val MIME_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    const val MIME_PPTX = "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    const val MIME_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    const val MIME_DOC = "application/msword"
    const val MIME_PPT = "application/vnd.ms-powerpoint"
    const val MIME_XLS = "application/vnd.ms-excel"
    const val MIME_TXT = "text/plain"

    // All supported MIME types for the file picker
    val SUPPORTED_MIME_TYPES = arrayOf(
        MIME_PDF,
        MIME_DOCX, MIME_DOC,
        MIME_PPTX, MIME_PPT,
        MIME_XLSX, MIME_XLS,
        MIME_TXT,
        "image/jpeg", "image/png", "image/webp", "image/bmp"
    )

    // Navigation argument keys
    const val ARG_DOCUMENT_ID = "documentId"
    const val ARG_DOCUMENT_URI = "documentUri"
    const val ARG_FOLDER_ID = "folderId"

    // PDF rendering
    const val PDF_PAGE_CACHE_SIZE = 10
    const val PDF_THUMBNAIL_SIZE = 300
    const val PDF_MAX_ZOOM = 5.0f
    const val PDF_MIN_ZOOM = 0.5f

    // Animation durations
    const val ANIM_SHORT = 200L
    const val ANIM_MEDIUM = 300L
    const val ANIM_LONG = 500L
}
