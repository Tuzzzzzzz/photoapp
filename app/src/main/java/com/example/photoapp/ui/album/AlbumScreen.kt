package com.example.photoapp.ui.album

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoapp.R
import com.example.photoapp.model.album.Album
import com.example.photoapp.ui.common.isScrollingUp
import com.example.photoapp.vm.AlbumsListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsScreen(viewModel: AlbumsListViewModel, onAlbumClick: (Album) -> Unit = {}) {
    val albums by viewModel.albums.collectAsStateWithLifecycle()

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var albumToEdit by rememberSaveable { mutableStateOf<Album?>(null) }
    var albumToDelete by rememberSaveable { mutableStateOf<Album?>(null) }

    val listState = rememberLazyListState()
    val isScrollingUp = listState.isScrollingUp()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.albums_title)) },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isScrollingUp,
                enter = scaleIn(),
                exit = scaleOut()
            ) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_album))
                }
            }
        }
    ) { innerPadding ->
        if (albums.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.albums_empty_message))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                state = listState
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
            title = stringResource(R.string.album_edit_create_title),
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
            title = stringResource(R.string.album_edit_rename_title),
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
            title = { Text(stringResource(R.string.album_delete_title)) },
            text = {
                Text(stringResource(R.string.album_delete_message, album.name))
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAlbum(album)
                    albumToDelete = null
                }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { albumToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}