package com.example.photoapp.model.albumitem

import kotlinx.coroutines.flow.Flow

class AlbumItemRepository(private val dao: AlbumItemDao) {
    fun getByAlbum(albumId: Long): Flow<List<AlbumItemWithPhoto>>
        = dao.getByAlbumWithPhoto(albumId)

    suspend fun remove(albumId: Long, photoId: Long) = dao.delete(albumId, photoId)

    suspend fun removeByPhoto(photoId: Long) = dao.deleteByPhoto(photoId)

    suspend fun addAlbumItem(albumItem: AlbumItem){
        dao.insert(albumItem)
    }

    suspend fun add(albumId: Long, photoId: Long) = dao.insert(AlbumItem(albumId, photoId, ""))

    suspend fun updateAlbumItem(albumItem: AlbumItem) {
        dao.update(albumItem)
    }
}
