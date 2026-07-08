package com.docsuite.app.domain.model

data class Annotation(
    val id: Long = 0,
    val documentId: Long,
    val pageNumber: Int,
    val type: AnnotationType,
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = 0f,
    val height: Float = 0f,
    val pathData: String? = null,
    val text: String? = null,
    val color: String = "#FFEB3B",
    val strokeWidth: Float = 4f,
    val opacity: Float = 0.4f,
    val createdAt: Long = 0,
    val modifiedAt: Long = 0
)
