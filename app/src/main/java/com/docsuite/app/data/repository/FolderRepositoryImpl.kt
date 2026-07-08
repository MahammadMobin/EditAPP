package com.docsuite.app.data.repository

import com.docsuite.app.data.local.db.dao.FolderDao
import com.docsuite.app.data.local.db.entity.FolderEntity
import com.docsuite.app.domain.model.Folder
import com.docsuite.app.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FolderRepositoryImpl @Inject constructor(
    private val folderDao: FolderDao
) : FolderRepository {

    override fun getRootFolders(): Flow<List<Folder>> =
        folderDao.getRootFolders().map { it.map { e -> e.toDomain() } }

    override fun getSubFolders(parentId: Long): Flow<List<Folder>> =
        folderDao.getSubFolders(parentId).map { it.map { e -> e.toDomain() } }

    override fun getAllFolders(): Flow<List<Folder>> =
        folderDao.getAllFolders().map { it.map { e -> e.toDomain() } }

    override suspend fun getFolderById(id: Long): Folder? =
        folderDao.getFolderById(id)?.toDomain()

    override suspend fun createFolder(name: String, parentId: Long?): Long =
        folderDao.insert(FolderEntity(name = name, parentId = parentId))

    override suspend fun updateFolder(folder: Folder) =
        folderDao.update(FolderEntity(id = folder.id, name = folder.name, parentId = folder.parentId, createdAt = folder.createdAt, sortOrder = folder.sortOrder))

    override suspend fun deleteFolder(id: Long) =
        folderDao.deleteById(id)

    private fun FolderEntity.toDomain(): Folder = Folder(
        id = id, name = name, parentId = parentId,
        createdAt = createdAt, sortOrder = sortOrder
    )
}
