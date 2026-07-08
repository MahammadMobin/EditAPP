package com.docsuite.app.di

import com.docsuite.app.data.repository.AnnotationRepositoryImpl
import com.docsuite.app.data.repository.BookmarkRepositoryImpl
import com.docsuite.app.data.repository.DocumentRepositoryImpl
import com.docsuite.app.data.repository.FolderRepositoryImpl
import com.docsuite.app.data.repository.SettingsRepositoryImpl
import com.docsuite.app.data.repository.TagRepositoryImpl
import com.docsuite.app.domain.repository.AnnotationRepository
import com.docsuite.app.domain.repository.BookmarkRepository
import com.docsuite.app.domain.repository.DocumentRepository
import com.docsuite.app.domain.repository.FolderRepository
import com.docsuite.app.domain.repository.SettingsRepository
import com.docsuite.app.domain.repository.TagRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDocumentRepository(impl: DocumentRepositoryImpl): DocumentRepository

    @Binds
    @Singleton
    abstract fun bindAnnotationRepository(impl: AnnotationRepositoryImpl): AnnotationRepository

    @Binds
    @Singleton
    abstract fun bindFolderRepository(impl: FolderRepositoryImpl): FolderRepository

    @Binds
    @Singleton
    abstract fun bindTagRepository(impl: TagRepositoryImpl): TagRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository
}
