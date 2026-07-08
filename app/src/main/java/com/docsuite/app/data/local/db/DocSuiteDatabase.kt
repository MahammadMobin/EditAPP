package com.docsuite.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.docsuite.app.data.local.db.dao.AnnotationDao
import com.docsuite.app.data.local.db.dao.BookmarkDao
import com.docsuite.app.data.local.db.dao.DocumentDao
import com.docsuite.app.data.local.db.dao.FolderDao
import com.docsuite.app.data.local.db.dao.TagDao
import com.docsuite.app.data.local.db.entity.AnnotationEntity
import com.docsuite.app.data.local.db.entity.BookmarkEntity
import com.docsuite.app.data.local.db.entity.DocumentEntity
import com.docsuite.app.data.local.db.entity.DocumentFts
import com.docsuite.app.data.local.db.entity.DocumentTagCrossRef
import com.docsuite.app.data.local.db.entity.FolderEntity
import com.docsuite.app.data.local.db.entity.TagEntity

/**
 * The single Room database for the entire DocSuite application.
 * All document metadata, annotations, bookmarks, folders, and tags
 * are stored here as the single source of truth for local state.
 */
@Database(
    entities = [
        DocumentEntity::class,
        FolderEntity::class,
        TagEntity::class,
        DocumentTagCrossRef::class,
        AnnotationEntity::class,
        BookmarkEntity::class,
        DocumentFts::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class DocSuiteDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun folderDao(): FolderDao
    abstract fun tagDao(): TagDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        const val DATABASE_NAME = "docsuite.db"
    }
}
