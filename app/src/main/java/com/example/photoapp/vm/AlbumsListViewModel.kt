package com.example.photoapp.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.photoapp.model.album.Album
import com.example.photoapp.model.album.AlbumRepository
import com.example.photoapp.model.album.AlbumWithMainPhoto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlbumsListViewModel(
    private val albumRepository: AlbumRepository,
) : ViewModel() {

    val albums: StateFlow<List<AlbumWithMainPhoto>> = albumRepository.getAllAlbumsWithMainPhoto()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addAlbum(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            albumRepository.addAlbum(
                Album(
                    name = name.trim(),
                    description = description.trim(),
                    mainPhotoId = 0L
                )
            )
        }
    }

    fun updateAlbum(album: Album, name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            albumRepository.updateAlbum(
                album.copy(name = name.trim(), description = description.trim())
            )
        }
    }

    fun deleteAlbum(album: Album) {
        viewModelScope.launch { albumRepository.deleteAlbum(album) }
    }
}

fun albumsListViewModelFactory(
    albumRepository: AlbumRepository,
) = viewModelFactory {
    initializer { AlbumsListViewModel(albumRepository) }
}