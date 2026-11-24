package com.example.photoapp.ui.allphoto

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.photoapp.R
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.vm.PhotoViewModel
import androidx.compose.ui.platform.LocalContext
import coil3.request.ImageRequest
import coil3.request.crossfade


@Composable
private fun DeletePhotoDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.photo_delete_title)) },
        text = { Text(stringResource(R.string.photo_delete_message)) },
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

@Composable
fun AllPhotoScreen(
    viewModel: PhotoViewModel,
) {
    val photos by viewModel.photos.collectAsStateWithLifecycle()

    val pickPhotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addPhotos(uris)
        }
    }

    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var photoToDelete by remember { mutableStateOf<Photo?>(null) }
    val gridState = rememberLazyGridState()

    fun onAddPhoto() = pickPhotosLauncher.launch(
        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 110.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        state = gridState,
    ) {
        item(key = "add_button") {
            AddPhotoCell(onClick = ::onAddPhoto)
        }
        itemsIndexed(
            photos,
            key = { _, photo -> photo.id },
            contentType = { _, _ -> "all_photo_item" }
        ) { index, photo ->
            PhotoCell(
                photo = photo,
                onClick = { viewerIndex = index },
                onDelete = { photoToDelete = photo },
            )
        }
    }

    viewerIndex?.let { start ->
        PhotoViewerDialog(
            photos = photos,
            initialIndex = start,
            onDismiss = {
                    lastIndex ->
                viewerIndex = null
                gridState.requestScrollToItem(lastIndex + 1)
            },
            topBarActions = { photo ->
                IconButton(onClick = { photoToDelete = photo }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete_photo),
                        tint = Color.White
                    )
                }
            },
            overlayContent = {
                photoToDelete?.let { photo ->
                    DeletePhotoDialog(
                        onDismiss = { photoToDelete = null },
                        onConfirm = {
                            val wasLast = photos.size <= 1
                            val deletedIndex = photos.indexOfFirst { it.id == photo.id }
                            viewModel.deletePhoto(photo)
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
    }

    if (viewerIndex == null) {
        photoToDelete?.let { photo ->
            DeletePhotoDialog(
                onDismiss = { photoToDelete = null },
                onConfirm = {
                    viewModel.deletePhoto(photo)
                    photoToDelete = null
                },
            )
        }
    }
}

@Composable
private fun AddPhotoCell(onClick: () -> Unit) {
    Box(
        Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.add_photo),
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PhotoCell(
    photo: Photo,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val imageRequest = remember(photo.path) {
        ImageRequest.Builder(context)
            .data(photo.path)
            .size(256)
            .crossfade(false)
            .build()
    }

    Box(
        Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            placeholder = ColorPainter(Color.LightGray),
        )

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(2.dp)
                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                .size(28.dp),
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = stringResource(R.string.delete_photo),
                tint = Color.White
            )
        }
    }
}