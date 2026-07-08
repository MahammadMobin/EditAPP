package com.docsuite.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.docsuite.app.data.local.db.entity.AnnotationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnotationDao {

    @Query("SELECT * FROM annotations WHERE document_id = :documentId ORDER BY page_number ASC, created_at ASC")
    fun getAnnotationsForDocument(documentId: Long): Flow<List<AnnotationEntity>>

    @Query("SELECT * FROM annotations WHERE document_id = :documentId AND page_number = :page ORDER BY created_at ASC")
    fun getAnnotationsForPage(documentId: Long, page: Int): Flow<List<AnnotationEntity>>

    @Query("SELECT * FROM annotations WHERE id = :id")
    suspend fun getAnnotationById(id: Long): AnnotationEntity?

    @Query("SELECT DISTINCT page_number FROM annotations WHERE document_id = :documentId ORDER BY page_number ASC")
    fun getAnnotatedPages(documentId: Long): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM annotations WHERE document_id = :documentId")
    fun getAnnotationCount(documentId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(annotation: AnnotationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(annotations: List<AnnotationEntity>): List<Long>

    @Update
    suspend fun update(annotation: AnnotationEntity)

    @Delete
    suspend fun delete(annotation: AnnotationEntity)

    @Query("DELETE FROM annotations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM annotations WHERE document_id = :documentId")
    suspend fun deleteAllForDocument(documentId: Long)

    @Query("DELETE FROM annotations WHERE document_id = :documentId AND page_number = :page")
    suspend fun deleteAllForPage(documentId: Long, page: Int)
}
