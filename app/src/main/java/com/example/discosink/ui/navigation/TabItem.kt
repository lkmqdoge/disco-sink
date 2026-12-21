package com.example.discosink.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.ui.graphics.vector.ImageVector

data class TabItem(
    val route: Route,
    val title: String,
    val icon: ImageVector,
)

val tabs = listOf(
    TabItem(Route.Library,   "Library",   Icons.Default.VideoLibrary),
    TabItem(Route.Playlists, "Playlists", Icons.AutoMirrored.Filled.PlaylistPlay),
    TabItem(Route.Settings,  "Settings",  Icons.Default.Settings)
)