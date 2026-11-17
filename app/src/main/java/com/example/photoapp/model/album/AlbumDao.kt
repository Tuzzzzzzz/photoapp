package com.example.photoapp.model.album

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

data class AlbumWithMainPhoto(
    @Embedded val album: Album,
    @Relation(
        parentColumns = ["mainPhotoId"],
        entityColumns = ["id"]
    )
    val photo: Photo?,
)

@Dao
interface AlbumDao {
    @Transaction
    @Query("SELECT * FROM albums ORDER BY addedAt DESC")
    fun getAllWithMainPhoto(): Flow<List<AlbumWithMainPhoto>>

    @Query("SELECT * FROM albums ORDER BY addedAt DESC")
    fun getAll(): Flow<List<Album>>

    @Query("SELECT * FROM albums WHERE id = :id")
    fun observeById(id: Long): Flow<Album?>

    @Insert
    suspend fun insert(album: Album)

    @Update
    suspend fun update(album: Album)

    @Delete
    suspend fun delete(album: Album)
}