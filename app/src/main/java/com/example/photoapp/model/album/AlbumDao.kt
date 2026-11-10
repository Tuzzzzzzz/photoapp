package com.example.photoapp.model.album

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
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