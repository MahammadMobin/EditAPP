package com.docsuite.app.data.local.db.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.docsuite.app.data.local.db.entity.DocumentEntity
import com.docsuite.app.data.local.db.entity.FolderEntity

/**
 * Relation class that loads a folder along with all documents it contains.
 */
data class FolderWithDocuments(
    @Embedded
    val folder: FolderEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "folder_id"
    )
    val documents: List<DocumentEntity>
)
