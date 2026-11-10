package com.example.photoapp.model.album

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "albums")
data class Album(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val addedAt: Long = System.currentTimeMillis(),
    val mainPhotoId: Long,
)