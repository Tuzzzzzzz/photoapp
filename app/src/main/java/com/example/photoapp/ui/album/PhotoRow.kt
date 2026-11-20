package com.example.photoapp.ui.album

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
    var showEdit by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)) {
        Row(
            Modifier.fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = File(photo.path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(170.dp).clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClick),
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.weight(1f).fillMaxWidth()) {
                    if (albumItem.description.isNotBlank()) {
                        Text(
                            text = albumItem.description,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.edit),
                        modifier = Modifier.clip(CircleShape)
                            .clickable { showEdit = true }
                            .padding(8.dp).size(24.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        if (isMain) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        stringResource(R.string.set_main_photo),
                        Modifier.clip(CircleShape).clickable(onClick = onSetMain)
                            .padding(8.dp).size(24.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Filled.Delete,
                        stringResource(R.string.remove_from_album),
                        Modifier.clip(CircleShape).clickable{ showDeleteConfirm = true }
                            .padding(8.dp).size(24.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Filled.Share,
                        stringResource(R.string.share_album_item),
                        Modifier.clip(CircleShape).clickable(onClick = onShare)
                            .padding(8.dp).size(24.dp),
                    )
                }
            }
        }
    }

    if (showEdit) {
        var text by rememberSaveable(albumItem.description) { mutableStateOf(albumItem.description) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text(stringResource(R.string.photo_caption_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    label = { Text(stringResource(R.string.photo_caption_label)) },
                    modifier = Modifier.fillMaxWidth(), maxLines = 4,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDescriptionChange(text.trim()); showEdit = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.photo_remove_title)) },
            text = { Text(stringResource(R.string.photo_remove_message)) },
            confirmButton = {
                TextButton(onClick = {
                    onRemove()
                    showDeleteConfirm = false
                }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}