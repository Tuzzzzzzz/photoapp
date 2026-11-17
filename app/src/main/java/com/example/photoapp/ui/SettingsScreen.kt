package com.example.photoapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoapp.R
import com.example.photoapp.settings.LocaleManager
import com.example.photoapp.settings.SettingsRepository
import com.example.photoapp.settings.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val repo = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()

    val themeMode by repo.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val language by repo.language.collectAsStateWithLifecycle(initialValue = "system")

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(stringResource(R.string.theme_title), style = MaterialTheme.typography.titleMedium)
        ThemeMode.entries.forEach { mode ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = themeMode == mode,
                        onClick = { scope.launch { repo.setThemeMode(mode) } }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = themeMode == mode, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    when (mode) {
                        ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                        ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                        ThemeMode.DARK -> stringResource(R.string.theme_dark)
                    }
                )
            }
        }

        Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
        val languages = listOf(
            "system" to stringResource(R.string.language_system),
            "ru" to stringResource(R.string.language_ru),
            "en" to stringResource(R.string.language_en),
        )
        languages.forEach { (tag, label) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = language == tag,
                        onClick = {
                            scope.launch { repo.setLanguage(tag) }
                            LocaleManager.apply(tag)
                        }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = language == tag, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(label)
            }
        }
    }
}