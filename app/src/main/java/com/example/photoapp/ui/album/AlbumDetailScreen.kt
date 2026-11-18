package com.example.photoapp.ui.album

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoapp.ui.viewer.PhotoViewerDialog
import com.example.photoapp.vm.AlbumDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    viewModel: AlbumDetailViewModel,
    onBack: () -> Unit,
) {
    val album by viewModel.album.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val allPhotos by viewModel.allPhotos.collectAsStateWithLifecycle()

    var showPicker by rememberSaveable { mutableStateOf(false) }
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showFullDescription by rememberSaveable { mutableStateOf<String?>(null) }

    val onSetMain: (Long, Long) -> Unit = { photoId, mainPhotoId ->
        viewModel.setMainPhoto(
            if (mainPhotoId == photoId) -1L else photoId
        )
    }

    val currentAlbum = album
    if (currentAlbum == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Альбом") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Альбом не найден")
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentAlbum.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showPicker = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить фото")
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("В альбоме пока нет фото.\nНажмите «+», чтобы добавить.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(items, key = { _, entry -> entry.photo.id }) { index, entry ->
                    PhotoRow(
                        photo = entry.photo,
                        albumItem = entry.item,
                        isMain = currentAlbum.mainPhotoId == entry.item.photoId,
                        onSetMain = { onSetMain(entry.photo.id, currentAlbum.mainPhotoId) },
                        onRemove = { viewModel.removePhotoFromAlbum(entry.item.photoId) },
                        onDescriptionChange = { newText ->
                            viewModel.updateDescription(entry.item, newText)
                        },
                        onClick = { viewerIndex = index }
                    )
                }
            }
        }
    }

    if (showPicker) {
        val alreadyIn = rememberSaveable {
            items.map { it.item.photoId }.toSet()
        }
        PhotoPickerDialog(
            allPhotos = allPhotos,
            alreadyIn = alreadyIn,
            onDismiss = { showPicker = false },
            onApply = { added, removed ->
                added.forEach { viewModel.addPhotoToAlbum(it) }
                removed.forEach { viewModel.removePhotoFromAlbum(it) }
                showPicker = false
            },
        )
    }

    viewerIndex?.let { start ->
        val photos = items.map { it.photo }
        if (start in photos.indices) {
            PhotoViewerDialog(
                photos = photos,
                initialIndex = start,
                onDismiss = { viewerIndex = null },
                topBarActions = { _, photo ->
                    val entry = items.firstOrNull { it.photo.id == photo.id }
                    val isMain = currentAlbum.mainPhotoId == photo.id
                    IconButton(onClick = { onSetMain(photo.id, currentAlbum.mainPhotoId) }) {
                        Icon(
                            if (isMain) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Сделать главным",
                            tint = if (isMain) Color(0xFFFFC107) else Color.White,
                        )
                    }
                    IconButton(onClick = {
                        viewModel.removePhotoFromAlbum(photo.id)
                        viewerIndex = null
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Убрать из альбома", tint = Color.White)
                    }
                    if (entry != null && entry.item.description.isNotBlank()) {
                        IconButton(onClick = { showFullDescription = entry.item.description }) {
                            Icon(Icons.Filled.Info, contentDescription = "Описание", tint = Color.White)
                        }
                    }
                },
            )
        } else {
            viewerIndex = null
        }

        showFullDescription?.let { text ->
            AlertDialog(
                onDismissRequest = { showFullDescription = null },
                title = { Text("Описание") },
                text = {
                    Column(
                        Modifier
                            .heightIn(max = 400.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(text)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showFullDescription = null }) { Text("Закрыть") }
                },
            )
        }
    }
}
