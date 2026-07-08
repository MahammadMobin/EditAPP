package com.docsuite.app.di

import android.content.Context
import com.docsuite.app.data.source.FileSystemSource
import com.docsuite.app.data.source.ThumbnailGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFileSystemSource(@ApplicationContext context: Context): FileSystemSource {
        return FileSystemSource(context)
    }

    @Provides
    @Singleton
    fun provideThumbnailGenerator(@ApplicationContext context: Context): ThumbnailGenerator {
        return ThumbnailGenerator(context)
    }
}
