package com.example.discosink.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.discosink.ui.screens.LibraryScreen
import com.example.discosink.ui.screens.MusicPlayerScreen
import com.example.discosink.ui.screens.PlaylistsScreen
import com.example.discosink.ui.screens.SettingsScreen
import com.example.discosink.viewmodel.LibraryViewModel
import com.example.discosink.viewmodel.MusicViewModel


@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    playerViewModel: MusicViewModel = viewModel(factory = MusicViewModel.Factory)
) {
    val navigationState = rememberNavigationState(
        startRoute = Route.Library,
        topLevelRoutes = tabs.map { it.route }.toSet()
    )
    val navigator = remember {
        Navigator(navigationState)
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            BottomTabBar(
                // TOOD: add mini player
                selectedKey = navigationState.topLevelRoute,
                onSelectKey = {
                    navigator.navigate(it)
                }
            )
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding),
            onBack = navigator::goBack,
            entries = navigationState.toEntries(
                entryProvider = entryProvider {
                    entry<Route.Library> {
                        val libraryViewModel: LibraryViewModel =
                            viewModel(factory = LibraryViewModel.Factory)
                        LibraryScreen(
                            viewModel = libraryViewModel,
                            onMusicTrackClick = {
                                //TODO: add transition to player screen
                            }
                        )
                    }
                    entry<Route.Playlists> {
                        PlaylistsScreen()
                    }
                    entry<Route.Settings> {
                        SettingsScreen()
                    }
                    entry<Route.MusicPlayer> {
                        MusicPlayerScreen(playerViewModel)
                    }
                }
            )
        )
    }
}