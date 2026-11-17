package com.example.photoapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.ui.viewer.PhotoViewerDialog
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
    var showFullDescription by rememberSaveable { mutableStateOf<String?>(null) }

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
        val photos = items.map { it.photo }
        if (start in photos.indices) {
            PhotoViewerDialog(
                photos = photos,
                initialIndex = start,
                onDismiss = { viewerIndex = null },
                topBarActions = { _, photo ->
                    val entry = items.firstOrNull { it.photo.id == photo.id }
                    val isMain = currentAlbum.mainPhotoId == photo.id
                    IconButton(onClick = { viewModel.setMainPhoto(photo.id) }) {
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
                bottomContent = { _, photo ->
                    val entry = items.firstOrNull { it.photo.id == photo.id }
                    if (entry != null && entry.item.description.isNotBlank()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.6f))
                                .heightIn(max = 200.dp)
                        ) {
                            Column(
                                Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                Text(
                                    entry.item.description,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                },
            )
        } else {
            viewerIndex = null
        }
    }
}

@Composable
fun PhotoPickerDialog(
    allPhotos: List<Photo>,
    alreadyIn: Set<Long>,
    onDismiss: () -> Unit,
    onApply: (added: Set<Long>, removed: Set<Long>) -> Unit,
) {
    val initial = remember { alreadyIn }
    var selected by remember { mutableStateOf(initial) }
    var viewerPhotoId by rememberSaveable { mutableStateOf<Long?>(null) }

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
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selected = if (isChecked) selected + photo.id
                                    else selected - photo.id
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            AsyncImage(
                                model = File(photo.path),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewerPhotoId = photo.id
                                    }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                photo.path.substringAfterLast('/'),
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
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

    viewerPhotoId?.let { id ->
        val index = allPhotos.indexOfFirst { it.id == id }
        if (index >= 0) {
            PhotoViewerDialog(
                photos = allPhotos,
                initialIndex = index,
                onDismiss = { viewerPhotoId = null },
                overlay = { _, photo ->
                    val checked = photo.id in selected
                    IconButton(
                        onClick = {
                            selected = if (checked) selected - photo.id
                            else selected + photo.id
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .size(32.dp),
                    ) {
                        Icon(
                            if (checked) Icons.Filled.CheckCircle
                            else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) MaterialTheme.colorScheme.primary
                            else Color.White,
                        )
                    }
                },
                bottomBar = { _, _ ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        TextButton(onClick = { viewerPhotoId = null }) {
                            Text("Закрыть", color = Color.White)
                        }
                    }
                },
            )
        } else {
            viewerPhotoId = null
        }
    }
}