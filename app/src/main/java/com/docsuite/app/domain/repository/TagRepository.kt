package com.docsuite.app.domain.repository

import com.docsuite.app.domain.model.Tag
import kotlinx.coroutines.flow.Flow

interface TagRepository {
    fun getAllTags(): Flow<List<Tag>>
    fun getTagsForDocument(documentId: Long): Flow<List<Tag>>

    suspend fun getTagById(id: Long): Tag?
    suspend fun createTag(name: String, color: String = "#6750A4"): Long
    suspend fun updateTag(tag: Tag)
    suspend fun deleteTag(id: Long)
    suspend fun addTagToDocument(documentId: Long, tagId: Long)
    suspend fun removeTagFromDocument(documentId: Long, tagId: Long)
}
