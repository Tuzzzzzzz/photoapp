package com.example.photoapp.vm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.photoapp.model.album.Album
import com.example.photoapp.model.album.AlbumRepository
import com.example.photoapp.model.albumitem.AlbumItem
import com.example.photoapp.model.albumitem.AlbumItemRepository
import com.example.photoapp.model.albumitem.AlbumItemWithPhoto
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.model.photo.PhotoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlbumDetailViewModel(
    private val albumRepository: AlbumRepository,
    private val photoRepository: PhotoRepository,
    private val itemRepository: AlbumItemRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val albumId: Long = checkNotNull(savedStateHandle["albumId"]) {
        "albumId is required for AlbumDetailViewModel"
    }

    val album: StateFlow<Album?> = albumRepository.observeById(albumId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val items: StateFlow<List<AlbumItemWithPhoto>> = itemRepository.getByAlbum(albumId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allPhotos: StateFlow<List<Photo>> = photoRepository.getAllPhotos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addPhotoToAlbum(photoId: Long) {
        viewModelScope.launch {
            itemRepository.add(albumId, photoId)
        }
    }

    fun removePhotoFromAlbum(photoId: Long) {
        viewModelScope.launch {
            itemRepository.remove(albumId, photoId)
            val current = album.value ?: return@launch
            if (current.mainPhotoId == photoId) {
                albumRepository.updateAlbum(current.copy(mainPhotoId = 0L))
            }
        }
    }

    fun setMainPhoto(photoId: Long) {
        viewModelScope.launch {
            val current = album.value ?: return@launch
            albumRepository.updateAlbum(current.copy(mainPhotoId = photoId))
        }
    }

    fun updateDescription(albumItem: AlbumItem, description: String) {
        viewModelScope.launch {
            itemRepository.updateAlbumItem(albumItem.copy(description = description))
        }
    }
}

fun albumDetailViewModelFactory(
    albumRepository: AlbumRepository,
    albumItemRepository: AlbumItemRepository,
    photoRepository: PhotoRepository,
) = viewModelFactory {
    initializer {
        AlbumDetailViewModel(
            albumRepository = albumRepository,
            photoRepository = photoRepository,
            itemRepository = albumItemRepository,
            savedStateHandle = createSavedStateHandle()
        )
    }
}