package com.example.photoapp.ui.album

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.photoapp.R
import com.example.photoapp.model.photo.Photo
import com.example.photoapp.ui.viewer.PhotoViewerDialog
import java.io.File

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
        title = { Text(stringResource(R.string.photo_picker_title)) },
        text = {
            if (allPhotos.isEmpty()) {
                Text(stringResource(R.string.photo_picker_empty))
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
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onApply(selected - initial, initial - selected)
            }) { Text(stringResource(R.string.done)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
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
                            Text(stringResource(R.string.close), color = Color.White)
                        }
                    }
                },
            )
        } else {
            viewerPhotoId = null
        }
    }
}