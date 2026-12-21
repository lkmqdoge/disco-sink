package com.example.discosink.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.example.discosink.data.Song
import kotlinx.serialization.Serializable

interface HideBottomBar

@Serializable
sealed interface Route: NavKey {

    @Serializable
    data object Library: Route

    @Serializable
    data object Playlists: Route

    @Serializable
    data object Settings: Route

    @Serializable
    data class MusicPlayer(val musicTrackId: Long): Route, HideBottomBar
}

