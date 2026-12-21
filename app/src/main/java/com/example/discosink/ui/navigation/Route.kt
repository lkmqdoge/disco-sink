package com.example.discosink.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route: NavKey {

    @Serializable
    data object Library: Route

    @Serializable
    data object Playlists: Route

    @Serializable
    data object Settings: Route

    @Serializable
    data object MusicPlayer: Route
}

