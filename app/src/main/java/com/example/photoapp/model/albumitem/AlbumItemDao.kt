package com.example.photoapp.model.albumitem

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import androidx.room3.Update
import com.example.photoapp.model.photo.Photo
import kotlinx.coroutines.flow.Flow


data class AlbumItemWithPhoto(
    @Embedded val item: AlbumItem,
    @Relation(
        parentColumns = ["photoId"],
        entityColumns = ["id"]
    )
    val photo: Photo,
)

@Dao
interface AlbumItemDao {
    @Transaction
    @Query("SELECT * FROM album_items WHERE albumId = :albumId ORDER BY addedAt DESC")
    fun getByAlbumWithPhoto(albumId: Long): Flow<List<AlbumItemWithPhoto>>

    @Insert
    suspend fun insert(albumItem: AlbumItem)

    @Update
    suspend fun update(albumItem: AlbumItem)

    @Delete
    suspend fun delete(albumItem: AlbumItem)
}