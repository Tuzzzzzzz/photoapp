package com.example.photoapp.model.albumitem

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import com.example.photoapp.model.album.Album
import com.example.photoapp.model.photo.Photo

@Entity(
    tableName = "album_items",
    primaryKeys = ["albumId", "photoId"],
    foreignKeys = [
        ForeignKey(Album::class, ["id"], ["albumId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(Photo::class, ["id"], ["photoId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [
        Index("albumId"),
        Index("photoId")
    ]
)
data class AlbumItem(
    val albumId: Long,
    val photoId: Long,
    val description: String,
    val addedAt: Long = System.currentTimeMillis(),
)