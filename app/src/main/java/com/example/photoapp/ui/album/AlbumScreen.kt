package com.example.photoapp.ui.album

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoapp.model.album.Album
import com.example.photoapp.vm.AlbumsListViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsScreen(viewModel: AlbumsListViewModel, onAlbumClick: (Album) -> Unit = {}) {
    val albums by viewModel.albums.collectAsStateWithLifecycle()

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var albumToEdit by rememberSaveable { mutableStateOf<Album?>(null) }
    var albumToDelete by rememberSaveable { mutableStateOf<Album?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Альбомы") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить альбом")
            }
        }
    ) { innerPadding ->
        if (albums.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Пока нет альбомов.\nНажмите «+», чтобы создать первый альбом")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(albums, key = { it.album.id }) { album ->
                    AlbumRow(
                        album = album,
                        onEdit = { albumToEdit = album.album },
                        onDelete = { albumToDelete = album.album },
                        onClick = { onAlbumClick(album.album) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AlbumEditDialog(
            title = "Новый альбом",
            initialName = "",
            initialDescription = "",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, description ->
                viewModel.addAlbum(name, description)
                showAddDialog = false
            }
        )
    }

    albumToEdit?.let { album ->
        AlbumEditDialog(
            title = "Изменить альбом",
            initialName = album.name,
            initialDescription = album.description,
            onDismiss = { albumToEdit = null },
            onConfirm = { name, description ->
                viewModel.updateAlbum(album, name, description)
                albumToEdit = null
            }
        )
    }

    albumToDelete?.let { album ->
        AlertDialog(
            onDismissRequest = { albumToDelete = null },
            title = { Text("Удалить альбом?") },
            text = { Text("Альбом «${album.name}» будет удалён без возможности восстановления.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAlbum(album)
                    albumToDelete = null
                }) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { albumToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}
