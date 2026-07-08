package com.docsuite.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores annotation data for a specific page of a document.
 * Supports highlights, underlines, strikethroughs, freehand drawings,
 * sticky notes, signatures, stamps, and image insertions.
 *
 * Coordinates are stored as ratios (0.0–1.0) relative to page dimensions,
 * making them resolution-independent.
 */
@Entity(
    tableName = "annotations",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["document_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("document_id"),
        Index(value = ["document_id", "page_number"])
    ]
)
data class AnnotationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "document_id")
    val documentId: Long,

    /** 0-indexed page number */
    @ColumnInfo(name = "page_number")
    val pageNumber: Int,

    /**
     * Annotation type: HIGHLIGHT, UNDERLINE, STRIKETHROUGH,
     * FREEHAND, TEXT_NOTE, SIGNATURE, STAMP, IMAGE
     */
    @ColumnInfo(name = "type")
    val type: String,

    /** Normalized X position (0.0 to 1.0) relative to page width */
    @ColumnInfo(name = "x")
    val x: Float = 0f,

    /** Normalized Y position (0.0 to 1.0) relative to page height */
    @ColumnInfo(name = "y")
    val y: Float = 0f,

    /** Normalized width (0.0 to 1.0) relative to page width */
    @ColumnInfo(name = "width")
    val width: Float = 0f,

    /** Normalized height (0.0 to 1.0) relative to page height */
    @ColumnInfo(name = "height")
    val height: Float = 0f,

    /**
     * Serialized path data for freehand drawings / signatures.
     * Format: "moveTo:x,y|lineTo:x,y|quadTo:x1,y1,x2,y2|..."
     * Coordinates are normalized (0.0–1.0).
     */
    @ColumnInfo(name = "path_data")
    val pathData: String? = null,

    /** Text content for sticky notes or stamp text */
    @ColumnInfo(name = "text")
    val text: String? = null,

    /** Color as hex string (e.g., "#FFEB3B" for yellow highlight) */
    @ColumnInfo(name = "color")
    val color: String = "#FFEB3B",

    /** Stroke width in dp for freehand drawings */
    @ColumnInfo(name = "stroke_width")
    val strokeWidth: Float = 4f,

    /** Opacity (0.0 to 1.0) */
    @ColumnInfo(name = "opacity")
    val opacity: Float = 0.4f,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "modified_at")
    val modifiedAt: Long = System.currentTimeMillis()
)
