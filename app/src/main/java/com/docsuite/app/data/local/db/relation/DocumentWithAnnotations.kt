package com.docsuite.app.data.local.db.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.docsuite.app.data.local.db.entity.AnnotationEntity
import com.docsuite.app.data.local.db.entity.DocumentEntity

/**
 * Relation class that loads a document along with all its annotations.
 */
data class DocumentWithAnnotations(
    @Embedded
    val document: DocumentEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "document_id"
    )
    val annotations: List<AnnotationEntity>
)
