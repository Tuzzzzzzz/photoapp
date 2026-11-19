package com.example.photoapp.ui.album

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.photoapp.R
import com.example.photoapp.model.albumitem.AlbumItem
import com.example.photoapp.model.photo.Photo
import java.io.File

@Composable
fun PhotoRow(
    photo: Photo,
    albumItem: AlbumItem,
    isMain: Boolean,
    onSetMain: () -> Unit,
    onRemove: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onClick: () -> Unit,
    onShare: () -> Unit,
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = File(photo.path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(144.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick)
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Spacer(Modifier.height(4.dp))

                if (albumItem.description.isBlank()) {
                    Text(
                        text = stringResource(R.string.photo_caption_add),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { showEditDialog = true }
                    )
                } else {
                    Text(
                        text = albumItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { showEditDialog = true }
                    )
                }

                if (isMain) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.photo_main_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onSetMain) {
                Icon(
                    if (isMain) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(R.string.set_main_photo)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.remove_from_album)
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = stringResource(R.string.share_album_item)
                )
            }
        }
    }

    if (showEditDialog) {
        var text by remember(albumItem.description) {
            mutableStateOf(albumItem.description)
        }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(stringResource(R.string.photo_caption_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.photo_caption_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDescriptionChange(text.trim())
                    showEditDialog = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}