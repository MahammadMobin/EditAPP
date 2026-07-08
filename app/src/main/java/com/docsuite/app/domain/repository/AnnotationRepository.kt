package com.docsuite.app.domain.repository

import com.docsuite.app.domain.model.Annotation
import kotlinx.coroutines.flow.Flow

interface AnnotationRepository {
    fun getAnnotationsForDocument(documentId: Long): Flow<List<Annotation>>
    fun getAnnotationsForPage(documentId: Long, page: Int): Flow<List<Annotation>>
    fun getAnnotatedPages(documentId: Long): Flow<List<Int>>
    fun getAnnotationCount(documentId: Long): Flow<Int>

    suspend fun getAnnotationById(id: Long): Annotation?
    suspend fun insertAnnotation(annotation: Annotation): Long
    suspend fun updateAnnotation(annotation: Annotation)
    suspend fun deleteAnnotation(id: Long)
    suspend fun deleteAllForDocument(documentId: Long)
    suspend fun deleteAllForPage(documentId: Long, page: Int)
}
