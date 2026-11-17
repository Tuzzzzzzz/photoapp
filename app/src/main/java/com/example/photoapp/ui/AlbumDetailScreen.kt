package com.example.photoapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.vm.AlbumDetailViewModel
import java.io.File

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
                        onSetMain = { viewModel.setMainPhoto(entry.item.photoId) },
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
        PhotoViewerDialog(
            photos = items.map { it.photo },
            initialIndex = start,
            onDismiss = { viewerIndex = null },
        )
    }
}

@Composable
fun PhotoPickerDialog(
    allPhotos: List<Photo>,
    alreadyIn: Set<Long>,
    onDismiss: () -> Unit,
    onApply: (added: Set<Long>, removed: Set<Long>) -> Unit,
) {
    val initial = rememberSaveable { alreadyIn }
    var selected by rememberSaveable { mutableStateOf(initial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Фото в альбоме") },
        text = {
            if (allPhotos.isEmpty()) {
                Text("В приложении пока нет фото.")
            } else {
                LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(allPhotos, key = { it.id }) { photo ->
                        val checked = photo.id in selected
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selected = if (checked) selected - photo.id
                                    else selected + photo.id
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(Modifier.width(8.dp))
                            AsyncImage(
                                model = File(photo.path),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(photo.path.substringAfterLast('/'), maxLines = 1)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onApply(selected - initial, initial - selected)
            }) { Text("Готово") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        },
    )
}