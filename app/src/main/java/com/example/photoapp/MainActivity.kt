package com.example.photoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.photoapp.ui.theme.PhotoappTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.photoapp.ui.AllPhotoScreen
import com.example.photoapp.vm.PhotoViewModel
import com.example.photoapp.vm.photoViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoappTheme {
                MainScreen()
            }
        }
    }
}

enum class Screen(val route: String, val label: String, val icon: ImageVector) {
    FIRST("first", "Первый", Icons.Filled.Search),
    SECOND("second", "Второй", Icons.Filled.Home),
    THIRD("third", "Третий", Icons.Filled.Settings)
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val app = LocalContext.current.applicationContext as PhotoApp
    val repository = app.repository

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
                        icon = {Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.label
                        )},
                        label = { Text(screen.label) }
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
                AllPhotoScreen(viewModel = vm) }
            composable(Screen.SECOND.route) { Text("Экран 2") }
            composable(Screen.THIRD.route) { Text("Экран 3") }
        }
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun HelloPreview() {
//    PhotoappTheme {MainScreen()}
//}