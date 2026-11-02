package com.example.photoapp.model.albumitem

import kotlinx.coroutines.flow.Flow

class AlbumItemRepository(private val dao: AlbumItemDao) {
    fun getByAlbum(albumId: Long): Flow<List<AlbumItemWithPhoto>>
        = dao.getByAlbumWithPhoto(albumId)

    suspend fun deleteAlbumItem(albumItem: AlbumItem) {
        dao.delete(albumItem)
    }

    suspend fun addAlbumItem(albumItem: AlbumItem){
        dao.insert(albumItem)
    }

    suspend fun updateAlbumItem(albumItem: AlbumItem) {
        dao.update(albumItem)
    }
}
