package com.example.photoapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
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
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- Превью ---
            AsyncImage(
                model = File(photo.path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(Modifier.width(12.dp))

            // --- Имя файла + подпись ---
            Column(Modifier.weight(1f)) {
                Text(
                    text = photo.path.substringAfterLast('/'),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                if (albumItem.description.isBlank()) {
                    Text(
                        text = "Добавить подпись…",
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
                        "Главное фото",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // --- Действия ---
            IconButton(onClick = onSetMain) {
                Icon(
                    if (isMain) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Сделать главным"
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить из альбома")
            }
        }
    }

    // --- Диалог редактирования подписи ---
    if (showEditDialog) {
        var text by remember(albumItem.description) {
            mutableStateOf(albumItem.description)
        }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Подпись к фото") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Подпись") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDescriptionChange(text.trim())
                    showEditDialog = false
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Отмена") }
            }
        )
    }
}