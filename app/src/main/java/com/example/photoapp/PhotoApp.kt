package com.example.photoapp

import android.app.Application
import androidx.room3.Room
import com.example.photoapp.model.PhotoDatabase
import com.example.photoapp.model.photo.PhotoRepository
import com.example.photoapp.model.album.AlbumRepository
import com.example.photoapp.model.albumitem.AlbumItemRepository

class PhotoApp : Application() {
    val database: PhotoDatabase by lazy {
        Room.databaseBuilder(this, PhotoDatabase::class.java, "photo.db").build()
    }

    val photoRepository: PhotoRepository by lazy {
        PhotoRepository(database.photoDao(), applicationContext)
    }

    val albumRepository: AlbumRepository by lazy {
        AlbumRepository(database.albumDao())
    }

    val albumItemRepository: AlbumItemRepository by lazy {
        AlbumItemRepository(database.albumItemDao())
    }
}