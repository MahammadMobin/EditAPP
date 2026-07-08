package com.docsuite.app.domain.model

/**
 * Clean domain representation of a document.
 * Decoupled from Room entity — mapping happens in the repository layer.
 */
data class Document(
    val id: Long = 0,
    val uri: String,
    val name: String,
    val type: DocumentType,
    val mimeType: String,
    val sizeBytes: Long = 0,
    val createdAt: Long = 0,
    val modifiedAt: Long = 0,
    val lastOpenedAt: Long? = null,
    val lastReadPage: Int = 0,
    val lastZoomLevel: Float = 1.0f,
    val pageCount: Int = 0,
    val folderId: Long? = null,
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val thumbnailPath: String? = null,
    val tags: List<Tag> = emptyList()
) {
    /** Human-readable file size */
    val formattedSize: String
        get() = when {
            sizeBytes < 1024 -> "$sizeBytes B"
            sizeBytes < 1024 * 1024 -> "%.1f KB".format(sizeBytes / 1024.0)
            sizeBytes < 1024 * 1024 * 1024 -> "%.1f MB".format(sizeBytes / (1024.0 * 1024))
            else -> "%.2f GB".format(sizeBytes / (1024.0 * 1024 * 1024))
        }
}
