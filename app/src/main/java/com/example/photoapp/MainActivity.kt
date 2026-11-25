package com.example.photoapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.photoapp.service.AmbientLightService
import com.example.photoapp.settings.SettingsRepository
import com.example.photoapp.settings.ThemeMode
import com.example.photoapp.ui.album.AlbumDetailScreen
import com.example.photoapp.ui.album.AlbumsScreen
import com.example.photoapp.ui.allphoto.AllPhotoScreen
import com.example.photoapp.ui.settings.SettingsScreen
import com.example.photoapp.ui.theme.PhotoappTheme
import com.example.photoapp.vm.AlbumDetailViewModel
import com.example.photoapp.vm.AlbumsListViewModel
import com.example.photoapp.vm.PhotoViewModel
import com.example.photoapp.vm.albumDetailViewModelFactory
import com.example.photoapp.vm.albumsListViewModelFactory
import com.example.photoapp.vm.photoViewModelFactory

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repo = remember { SettingsRepository(applicationContext) }
            val ambientLightService = remember { AmbientLightService(applicationContext) }
            val themeMode by repo.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val ambientDarkTheme = if (themeMode == ThemeMode.AMBIENT) {
                val isDarkTheme by ambientLightService.isDarkTheme.collectAsStateWithLifecycle(
                    initialValue = null,
                )
                isDarkTheme
            } else {
                null
            }

            PhotoappTheme(themeMode = themeMode, ambientDarkTheme = ambientDarkTheme) {
                MainScreen()
            }
        }
    }
}

enum class Screen(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    FIRST("photos", R.string.nav_photos, Icons.Filled.Search),
    SECOND("albums", R.string.nav_albums, Icons.Filled.Home),
    THIRD("settings", R.string.nav_settings, Icons.Filled.Settings)
}

private const val ALBUM_DETAIL_ROUTE = "albums/{albumId}"

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val app = LocalContext.current.applicationContext as PhotoApp
    val repository = app.photoRepository
    val albumRepository = app.albumRepository
    val albumItemRepository = app.albumItemRepository


    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = (currentDestination?.route == screen.route),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = stringResource(screen.labelRes)
                            )
                        },
                        label = { Text(stringResource(screen.labelRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.SECOND.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.FIRST.route) {
                val vm: PhotoViewModel = viewModel(factory = photoViewModelFactory(repository))
                AllPhotoScreen(viewModel = vm)
            }

            composable(Screen.SECOND.route) {
                val vm: AlbumsListViewModel = viewModel(
                    factory = albumsListViewModelFactory(albumRepository)
                )
                AlbumsScreen(
                    viewModel = vm,
                    onAlbumClick = { album ->
                        navController.navigate("albums/${album.id}")
                    }
                )
            }

            composable(
                route = ALBUM_DETAIL_ROUTE,
                arguments = listOf(navArgument("albumId") { type = NavType.LongType })
            ) {
                val vm: AlbumDetailViewModel = viewModel(
                    factory = albumDetailViewModelFactory(
                        albumRepository,
                        albumItemRepository,
                        repository
                    )
                )
                AlbumDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.THIRD.route) { SettingsScreen() }
        }
    }
}