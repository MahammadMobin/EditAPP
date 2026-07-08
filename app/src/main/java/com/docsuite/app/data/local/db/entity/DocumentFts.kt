package com.docsuite.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4

/**
 * Full-text search virtual table mirroring document name and extracted text.
 * Uses FTS4 for efficient full-text search across the entire library.
 *
 * This table is kept in sync with [DocumentEntity] via triggers or manual updates.
 * The rowid implicitly maps to DocumentEntity.id.
 */
@Fts4(contentEntity = DocumentEntity::class)
@Entity(tableName = "documents_fts")
data class DocumentFts(
    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "extracted_text")
    val extractedText: String?
)
