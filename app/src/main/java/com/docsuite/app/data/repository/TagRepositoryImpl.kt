package com.docsuite.app.data.repository

import com.docsuite.app.data.local.db.dao.TagDao
import com.docsuite.app.data.local.db.entity.DocumentTagCrossRef
import com.docsuite.app.data.local.db.entity.TagEntity
import com.docsuite.app.domain.model.Tag
import com.docsuite.app.domain.repository.TagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TagRepositoryImpl @Inject constructor(
    private val tagDao: TagDao
) : TagRepository {

    override fun getAllTags(): Flow<List<Tag>> =
        tagDao.getAllTags().map { it.map { e -> e.toDomain() } }

    override fun getTagsForDocument(documentId: Long): Flow<List<Tag>> =
        tagDao.getTagsForDocument(documentId).map { it.map { e -> e.toDomain() } }

    override suspend fun getTagById(id: Long): Tag? =
        tagDao.getTagById(id)?.toDomain()

    override suspend fun createTag(name: String, color: String): Long =
        tagDao.insert(TagEntity(name = name, color = color))

    override suspend fun updateTag(tag: Tag) =
        tagDao.update(TagEntity(id = tag.id, name = tag.name, color = tag.color))

    override suspend fun deleteTag(id: Long) {
        tagDao.getTagById(id)?.let { tagDao.delete(it) }
    }

    override suspend fun addTagToDocument(documentId: Long, tagId: Long) =
        tagDao.addTagToDocument(DocumentTagCrossRef(documentId, tagId))

    override suspend fun removeTagFromDocument(documentId: Long, tagId: Long) =
        tagDao.removeTagFromDocument(DocumentTagCrossRef(documentId, tagId))

    private fun TagEntity.toDomain(): Tag = Tag(id = id, name = name, color = color)
}
