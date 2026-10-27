package com.example.photoapp

import android.app.Application
import androidx.room3.Room
import com.example.photoapp.model.PhotoDatabase
import com.example.photoapp.model.PhotoRepository

class PhotoApp : Application() {
    val database: PhotoDatabase by lazy {
        Room.databaseBuilder(this, PhotoDatabase::class.java, "photo.db").build()
    }

    val repository: PhotoRepository by lazy {
        PhotoRepository(database.photoDao(), applicationContext)
    }
}