package com.docsuite.app.domain.model

data class Folder(
    val id: Long = 0,
    val name: String,
    val parentId: Long? = null,
    val createdAt: Long = 0,
    val sortOrder: Int = 0,
    val documentCount: Int = 0
)
