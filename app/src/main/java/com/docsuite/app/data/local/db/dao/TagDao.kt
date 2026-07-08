package com.docsuite.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.docsuite.app.data.local.db.entity.DocumentTagCrossRef
import com.docsuite.app.data.local.db.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE id = :id")
    suspend fun getTagById(id: Long): TagEntity?

    @Query("""
        SELECT tags.* FROM tags
        INNER JOIN document_tags ON tags.id = document_tags.tag_id
        WHERE document_tags.document_id = :documentId
        ORDER BY tags.name ASC
    """)
    fun getTagsForDocument(documentId: Long): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: TagEntity): Long

    @Update
    suspend fun update(tag: TagEntity)

    @Delete
    suspend fun delete(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTagToDocument(crossRef: DocumentTagCrossRef)

    @Delete
    suspend fun removeTagFromDocument(crossRef: DocumentTagCrossRef)

    @Query("DELETE FROM document_tags WHERE document_id = :documentId")
    suspend fun removeAllTagsFromDocument(documentId: Long)
}
