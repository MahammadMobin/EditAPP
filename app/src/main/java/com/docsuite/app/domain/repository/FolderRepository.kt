package com.docsuite.app.domain.repository

import com.docsuite.app.domain.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun getRootFolders(): Flow<List<Folder>>
    fun getSubFolders(parentId: Long): Flow<List<Folder>>
    fun getAllFolders(): Flow<List<Folder>>

    suspend fun getFolderById(id: Long): Folder?
    suspend fun createFolder(name: String, parentId: Long? = null): Long
    suspend fun updateFolder(folder: Folder)
    suspend fun deleteFolder(id: Long)
}
