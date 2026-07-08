package com.docsuite.app.data.repository

import com.docsuite.app.data.local.db.dao.BookmarkDao
import com.docsuite.app.data.local.db.entity.BookmarkEntity
import com.docsuite.app.domain.model.Bookmark
import com.docsuite.app.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao
) : BookmarkRepository {

    override fun getBookmarksForDocument(documentId: Long): Flow<List<Bookmark>> =
        bookmarkDao.getBookmarksForDocument(documentId).map { it.map { e -> e.toDomain() } }

    override fun getBookmarkCount(documentId: Long): Flow<Int> =
        bookmarkDao.getBookmarkCount(documentId)

    override suspend fun getBookmarkById(id: Long): Bookmark? =
        bookmarkDao.getBookmarkById(id)?.toDomain()

    override suspend fun insertBookmark(bookmark: Bookmark): Long =
        bookmarkDao.insert(bookmark.toEntity())

    override suspend fun updateBookmark(bookmark: Bookmark) =
        bookmarkDao.update(bookmark.toEntity())

    override suspend fun deleteBookmark(bookmark: Bookmark) =
        bookmarkDao.delete(bookmark.toEntity())

    override suspend fun deleteAllForDocument(documentId: Long) =
        bookmarkDao.deleteAllForDocument(documentId)

    private fun BookmarkEntity.toDomain(): Bookmark = Bookmark(
        id = id, documentId = documentId, pageNumber = pageNumber,
        label = label, createdAt = createdAt
    )

    private fun Bookmark.toEntity(): BookmarkEntity = BookmarkEntity(
        id = id, documentId = documentId, pageNumber = pageNumber,
        label = label, createdAt = createdAt
    )
}
