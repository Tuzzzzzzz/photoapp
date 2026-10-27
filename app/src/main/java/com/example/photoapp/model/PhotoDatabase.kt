package com.example.photoapp.model

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [Photo::class],
    version = 1,
    exportSchema = false,
)
abstract class PhotoDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
}