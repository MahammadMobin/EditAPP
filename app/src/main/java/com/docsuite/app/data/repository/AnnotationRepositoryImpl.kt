package com.docsuite.app.data.repository

import com.docsuite.app.data.local.db.dao.AnnotationDao
import com.docsuite.app.data.local.db.entity.AnnotationEntity
import com.docsuite.app.domain.model.Annotation
import com.docsuite.app.domain.model.AnnotationType
import com.docsuite.app.domain.repository.AnnotationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AnnotationRepositoryImpl @Inject constructor(
    private val annotationDao: AnnotationDao
) : AnnotationRepository {

    override fun getAnnotationsForDocument(documentId: Long): Flow<List<Annotation>> =
        annotationDao.getAnnotationsForDocument(documentId).map { it.map { e -> e.toDomain() } }

    override fun getAnnotationsForPage(documentId: Long, page: Int): Flow<List<Annotation>> =
        annotationDao.getAnnotationsForPage(documentId, page).map { it.map { e -> e.toDomain() } }

    override fun getAnnotatedPages(documentId: Long): Flow<List<Int>> =
        annotationDao.getAnnotatedPages(documentId)

    override fun getAnnotationCount(documentId: Long): Flow<Int> =
        annotationDao.getAnnotationCount(documentId)

    override suspend fun getAnnotationById(id: Long): Annotation? =
        annotationDao.getAnnotationById(id)?.toDomain()

    override suspend fun insertAnnotation(annotation: Annotation): Long =
        annotationDao.insert(annotation.toEntity())

    override suspend fun updateAnnotation(annotation: Annotation) =
        annotationDao.update(annotation.toEntity())

    override suspend fun deleteAnnotation(id: Long) =
        annotationDao.deleteById(id)

    override suspend fun deleteAllForDocument(documentId: Long) =
        annotationDao.deleteAllForDocument(documentId)

    override suspend fun deleteAllForPage(documentId: Long, page: Int) =
        annotationDao.deleteAllForPage(documentId, page)

    private fun AnnotationEntity.toDomain(): Annotation = Annotation(
        id = id, documentId = documentId, pageNumber = pageNumber,
        type = AnnotationType.fromString(type),
        x = x, y = y, width = width, height = height,
        pathData = pathData, text = text, color = color,
        strokeWidth = strokeWidth, opacity = opacity,
        createdAt = createdAt, modifiedAt = modifiedAt
    )

    private fun Annotation.toEntity(): AnnotationEntity = AnnotationEntity(
        id = id, documentId = documentId, pageNumber = pageNumber,
        type = type.name, x = x, y = y, width = width, height = height,
        pathData = pathData, text = text, color = color,
        strokeWidth = strokeWidth, opacity = opacity,
        createdAt = createdAt, modifiedAt = modifiedAt
    )
}
