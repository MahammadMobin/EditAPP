package com.docsuite.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.docsuite.app.data.local.db.entity.DocumentEntity
import com.docsuite.app.data.local.db.relation.DocumentWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    // ── Queries ──────────────────────────────────────────────────────────────

    @Query("SELECT * FROM documents ORDER BY last_opened_at DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE last_opened_at IS NOT NULL ORDER BY last_opened_at DESC LIMIT :limit")
    fun getRecentDocuments(limit: Int = 20): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE is_favorite = 1 ORDER BY name ASC")
    fun getFavoriteDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE folder_id = :folderId ORDER BY name ASC")
    fun getDocumentsInFolder(folderId: Long?): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE mime_type = :mimeType ORDER BY last_opened_at DESC")
    fun getDocumentsByType(mimeType: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: Long): DocumentEntity?

    @Query("SELECT * FROM documents WHERE uri = :uri")
    suspend fun getDocumentByUri(uri: String): DocumentEntity?

    @Transaction
    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentWithTags(id: Long): DocumentWithTags?

    @Transaction
    @Query("SELECT * FROM documents ORDER BY last_opened_at DESC")
    fun getAllDocumentsWithTags(): Flow<List<DocumentWithTags>>

    // ── Full-Text Search ────────────────────────────────────────────────────

    @Query("""
        SELECT documents.* FROM documents 
        JOIN documents_fts ON documents.rowid = documents_fts.rowid 
        WHERE documents_fts MATCH :query 
        ORDER BY last_opened_at DESC
    """)
    fun searchDocuments(query: String): Flow<List<DocumentEntity>>

    // ── Count ───────────────────────────────────────────────────────────────

    @Query("SELECT COUNT(*) FROM documents")
    fun getDocumentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM documents WHERE mime_type = :mimeType")
    fun getDocumentCountByType(mimeType: String): Flow<Int>

    // ── Mutations ────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: DocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(documents: List<DocumentEntity>): List<Long>

    @Update
    suspend fun update(document: DocumentEntity)

    @Delete
    suspend fun delete(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    // ── Reading position ────────────────────────────────────────────────────

    @Query("UPDATE documents SET last_opened_at = :timestamp, last_read_page = :page, last_zoom_level = :zoom WHERE id = :id")
    suspend fun updateReadingPosition(id: Long, page: Int, zoom: Float, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE documents SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)

    @Query("UPDATE documents SET is_locked = :isLocked WHERE id = :id")
    suspend fun updateLockedStatus(id: Long, isLocked: Boolean)

    @Query("UPDATE documents SET thumbnail_path = :path WHERE id = :id")
    suspend fun updateThumbnailPath(id: Long, path: String)

    @Query("UPDATE documents SET extracted_text = :text WHERE id = :id")
    suspend fun updateExtractedText(id: Long, text: String?)

    @Query("UPDATE documents SET page_count = :count WHERE id = :id")
    suspend fun updatePageCount(id: Long, count: Int)
}
