package com.docsuite.app.data.local.db.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.docsuite.app.data.local.db.entity.DocumentEntity
import com.docsuite.app.data.local.db.entity.DocumentTagCrossRef
import com.docsuite.app.data.local.db.entity.TagEntity

/**
 * Relation class that loads a document along with all its associated tags.
 */
data class DocumentWithTags(
    @Embedded
    val document: DocumentEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = DocumentTagCrossRef::class,
            parentColumn = "document_id",
            entityColumn = "tag_id"
        )
    )
    val tags: List<TagEntity>
)
