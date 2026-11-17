package com.example.photoapp.model.album

import kotlinx.coroutines.flow.Flow

class AlbumRepository(private val dao: AlbumDao) {
    fun getAllAlbums(): Flow<List<Album>> = dao.getAll()

    fun getAllAlbumsWithMainPhoto(): Flow<List<AlbumWithMainPhoto>> = dao.getAllWithMainPhoto()

    fun observeById(id: Long): Flow<Album?> = dao.observeById(id)

    suspend fun deleteAlbum(album: Album) {
        dao.delete(album)
    }

    suspend fun addAlbum(album: Album){
        dao.insert(album)
    }

    suspend fun updateAlbum(album: Album) {
        dao.update(album)
    }
}