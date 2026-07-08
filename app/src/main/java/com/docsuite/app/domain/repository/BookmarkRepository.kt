package com.docsuite.app.domain.repository

import com.docsuite.app.domain.model.Bookmark
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun getBookmarksForDocument(documentId: Long): Flow<List<Bookmark>>
    fun getBookmarkCount(documentId: Long): Flow<Int>

    suspend fun getBookmarkById(id: Long): Bookmark?
    suspend fun insertBookmark(bookmark: Bookmark): Long
    suspend fun updateBookmark(bookmark: Bookmark)
    suspend fun deleteBookmark(bookmark: Bookmark)
    suspend fun deleteAllForDocument(documentId: Long)
}
