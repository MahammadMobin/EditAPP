package com.docsuite.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a stored document's metadata in the local database.
 * This is the central entity around which the entire app revolves.
 */
@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folder_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("uri", unique = true),
        Index("folder_id"),
        Index("mime_type"),
        Index("is_favorite"),
        Index("last_opened_at")
    ]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** Content URI (SAF persistable URI string) */
    @ColumnInfo(name = "uri")
    val uri: String,

    /** Display name of the file */
    @ColumnInfo(name = "name")
    val name: String,

    /** MIME type (e.g., "application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document") */
    @ColumnInfo(name = "mime_type")
    val mimeType: String,

    /** File size in bytes */
    @ColumnInfo(name = "size_bytes")
    val sizeBytes: Long = 0,

    /** Timestamp when the file was first imported/opened in the app */
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    /** Timestamp of last known modification */
    @ColumnInfo(name = "modified_at")
    val modifiedAt: Long = System.currentTimeMillis(),

    /** Timestamp of last time the user opened this document */
    @ColumnInfo(name = "last_opened_at")
    val lastOpenedAt: Long? = null,

    /** Last page the user was reading (0-indexed) */
    @ColumnInfo(name = "last_read_page")
    val lastReadPage: Int = 0,

    /** Last zoom level the user had set */
    @ColumnInfo(name = "last_zoom_level")
    val lastZoomLevel: Float = 1.0f,

    /** Total page count (for PDFs) or sheet/slide count */
    @ColumnInfo(name = "page_count")
    val pageCount: Int = 0,

    /** Parent folder ID, null means root */
    @ColumnInfo(name = "folder_id")
    val folderId: Long? = null,

    /** Whether this document is marked as a favorite */
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    /** Whether this document is locked with biometric/PIN */
    @ColumnInfo(name = "is_locked")
    val isLocked: Boolean = false,

    /** Local file path to the generated thumbnail */
    @ColumnInfo(name = "thumbnail_path")
    val thumbnailPath: String? = null,

    /** Extracted text content for full-text search */
    @ColumnInfo(name = "extracted_text")
    val extractedText: String? = null
)
