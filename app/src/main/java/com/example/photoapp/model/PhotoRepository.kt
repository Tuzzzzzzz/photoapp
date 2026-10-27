package com.example.photoapp.model

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class PhotoRepository(private val dao: PhotoDao, private val context: Context) {
    fun getAllPhotos(): Flow<List<Photo>> = dao.getAllPhotos()

    suspend fun deletePhoto(photo: Photo) {
        dao.delete(photo)
        withContext(Dispatchers.IO) { File(photo.path).delete() }
    }

    private suspend fun copyPhotoToInternalStorage(uri: Uri): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "photos").apply { mkdirs() }
                val ext = context.contentResolver.getType(uri)?.substringAfter('/') ?: "jpg"
                val file = File(dir, "${UUID.randomUUID()}.$ext")
                context.contentResolver.openInputStream(uri)!!.use { input ->
                    file.outputStream().use { input.copyTo(it) }
                }
                file
            }.getOrNull()
        }

    suspend fun addPhoto(uri: Uri) {
        val file = copyPhotoToInternalStorage(uri) ?: return
        dao.insert(Photo(path = file.absolutePath, addedAt = System.currentTimeMillis()))
    }
}