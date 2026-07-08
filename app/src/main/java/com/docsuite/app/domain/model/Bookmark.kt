package com.docsuite.app.domain.model

data class Bookmark(
    val id: Long = 0,
    val documentId: Long,
    val pageNumber: Int,
    val label: String,
    val createdAt: Long = 0
)
