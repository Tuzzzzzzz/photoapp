package com.example.photoapp.model.photo

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "photos")
data class Photo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val path: String,
    val addedAt: Long = System.currentTimeMillis(),
)