package com.docsuite.app.di

import android.content.Context
import androidx.room.Room
import com.docsuite.app.data.local.db.DocSuiteDatabase
import com.docsuite.app.data.local.db.dao.AnnotationDao
import com.docsuite.app.data.local.db.dao.BookmarkDao
import com.docsuite.app.data.local.db.dao.DocumentDao
import com.docsuite.app.data.local.db.dao.FolderDao
import com.docsuite.app.data.local.db.dao.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DocSuiteDatabase {
        return Room.databaseBuilder(
            context,
            DocSuiteDatabase::class.java,
            DocSuiteDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideDocumentDao(db: DocSuiteDatabase): DocumentDao = db.documentDao()

    @Provides
    fun provideFolderDao(db: DocSuiteDatabase): FolderDao = db.folderDao()

    @Provides
    fun provideTagDao(db: DocSuiteDatabase): TagDao = db.tagDao()

    @Provides
    fun provideAnnotationDao(db: DocSuiteDatabase): AnnotationDao = db.annotationDao()

    @Provides
    fun provideBookmarkDao(db: DocSuiteDatabase): BookmarkDao = db.bookmarkDao()
}
