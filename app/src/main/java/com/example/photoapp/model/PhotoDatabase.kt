package com.example.photoapp.model

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.photoapp.model.album.Album
import com.example.photoapp.model.album.AlbumDao
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.model.photo.PhotoDao
import com.example.photoapp.model.albumitem.AlbumItem
import com.example.photoapp.model.albumitem.AlbumItemDao

@Database(
    entities = [Photo::class, Album::class, AlbumItem::class],
    version = 1,
    exportSchema = false,
)
abstract class PhotoDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
    abstract fun albumDao(): AlbumDao

    abstract fun albumItemDao(): AlbumItemDao
}