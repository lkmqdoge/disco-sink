package com.example.discosink.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.data.ThemeMode
import com.example.discosink.ui.components.ChoiceItem
import com.example.discosink.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state ?: return

    Column(modifier = modifier.fillMaxSize()) {
        ChoiceItem(
            title = "Theme",
            options = ThemeMode.entries,
            selected = settings.themeMode,
            label = { stringResource(it.titleRes) },
            onSelect = viewModel::onThemeModeChange
        )
    }
}