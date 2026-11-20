package com.example.photoapp.ui.album

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoapp.ui.allphoto.PhotoViewerDialog
import com.example.photoapp.vm.AlbumDetailViewModel
import com.example.photoapp.R
import com.example.photoapp.model.photo.Photo
import java.io.File
import com.example.photoapp.ui.common.isScrollingUp


@Composable
private fun DeletePhotoDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.photo_remove_title)) },
        text = { Text(stringResource(R.string.photo_remove_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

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

    val listState = rememberLazyListState()
    val isScrollingUp = listState.isScrollingUp()

    var photoToDelete by remember { mutableStateOf<Photo?>(null) }

    val onSetMain: (Long, Long) -> Unit = { photoId, mainPhotoId ->
        viewModel.setMainPhoto(if (mainPhotoId == photoId) -1L else photoId)
    }

    val context = LocalContext.current
    val shareTitle = stringResource(R.string.share_album_item)

    val onShare: (String, String) -> Unit = remember(context, shareTitle) {
        { photoPath, description ->
            val photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                File(photoPath)
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, photoUri)
                if (description.isNotBlank()) putExtra(Intent.EXTRA_TEXT, description)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, shareTitle))
        }
    }

    val currentAlbum = album
    if (currentAlbum == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.album_title)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    windowInsets = WindowInsets(0, 0, 0, 0)
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.album_not_found))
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
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isScrollingUp,
                enter = scaleIn(),
                exit = scaleOut()
            ) {
                FloatingActionButton(onClick = { showPicker = true }) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_album))
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.album_empty_message))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                state = listState,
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
                        onClick = { viewerIndex = index },
                        onShare = { onShare(entry.photo.path, entry.item.description) }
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
                onDismiss = { lastIndex ->
                    viewerIndex = null
                    listState.requestScrollToItem(lastIndex)
                },
                topBarActions = { photo ->
                    val entry = items.firstOrNull { it.photo.id == photo.id }
                    val isMain = currentAlbum.mainPhotoId == photo.id
                    IconButton(onClick = { onSetMain(photo.id, currentAlbum.mainPhotoId) }) {
                        Icon(
                            if (isMain) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = stringResource(R.string.set_main_photo),
                            tint = Color.White,
                        )
                    }
                    IconButton(onClick = { photoToDelete = photo }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.remove_from_album),
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { onShare(entry!!.photo.path, entry.item.description) }) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = stringResource(R.string.share_album_item),
                            tint = Color.White
                        )
                    }
                    if (entry != null && entry.item.description.isNotBlank()) {
                        IconButton(onClick = { showFullDescription = entry.item.description }) {
                            Icon(
                                Icons.Filled.Info,
                                contentDescription = stringResource(R.string.description),
                                tint = Color.White
                            )
                        }
                    }
                },
                overlayContent = {
                    photoToDelete?.let { photo ->
                        DeletePhotoDialog(
                            onDismiss = { photoToDelete = null },
                            onConfirm = {
                                val wasLast = photos.size <= 1
                                val deletedIndex = photos.indexOfFirst { it.id == photo.id }
                                viewModel.removePhotoFromAlbum(photo.id)
                                photoToDelete = null
                                when {
                                    wasLast -> viewerIndex = null
                                    deletedIndex == photos.lastIndex -> viewerIndex = photos.lastIndex - 1
                                }
                            },
                        )
                    }
                },
            )
        } else {
            viewerIndex = null
        }
    }

    if (viewerIndex == null) {
        photoToDelete?.let { photo ->
            DeletePhotoDialog(
                onDismiss = { photoToDelete = null },
                onConfirm = {
                    viewModel.removePhotoFromAlbum(photo.id)
                    photoToDelete = null
                },
            )
        }
    }

    showFullDescription?.let { text ->
        AlertDialog(
            onDismissRequest = { showFullDescription = null },
            title = { Text(stringResource(R.string.description)) },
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
                TextButton(onClick = { showFullDescription = null }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}