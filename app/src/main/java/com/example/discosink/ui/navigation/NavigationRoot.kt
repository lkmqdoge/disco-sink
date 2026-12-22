package com.example.discosink.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.discosink.ui.components.MiniPlayer
import com.example.discosink.ui.screens.LibraryScreen
import com.example.discosink.ui.screens.MusicPlayerScreen
import com.example.discosink.ui.screens.PlaylistsScreen
import com.example.discosink.ui.screens.SettingsScreen
import com.example.discosink.viewmodel.LibraryViewModel
import com.example.discosink.viewmodel.MusicViewModel
import com.example.discosink.viewmodel.SettingsViewModel


@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    playerViewModel: MusicViewModel = viewModel(factory = MusicViewModel.Factory),
) {
    val navigationState = rememberNavigationState(
        startRoute = Route.Library,
        topLevelRoutes = tabs.map { it.route }.toSet()
    )
    val navigator = remember {
        Navigator(navigationState)
    }

    val showBottomBar = navigationState.currentRoute !is HideBottomBar

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    initialOffsetY = { it }
                ) + fadeIn() + expandVertically(
                    expandFrom = Alignment.Bottom
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it }
                ) + fadeOut() + shrinkVertically(
                    shrinkTowards = Alignment.Bottom
                )
            ) {
                Column() {
                    MiniPlayer(
                        viewModel = playerViewModel,
                        onMusicTrackClick = {
                            if (it != null )
                                navigator.navigate(Route.MusicPlayer(it.id))
                        }
                    )
                    BottomTabBar(
                        selectedKey = navigationState.topLevelRoute,
                        onSelectKey = { navigator.navigate(it) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .consumeWindowInsets(innerPadding)
                .navigationBarsPadding(),
            onBack = navigator::goBack,
            /*
             *  animation
             */
            transitionSpec = {
                slideInHorizontally { it  } + fadeIn() togetherWith
                        slideOutHorizontally { -it } + fadeOut()
            },
            popTransitionSpec = {
                slideInHorizontally { -it  } + fadeIn() togetherWith
                        slideOutHorizontally { it } + fadeOut()
            },
            predictivePopTransitionSpec = {
                slideInHorizontally { -it  } + fadeIn() togetherWith
                        slideOutHorizontally { it } + fadeOut()
            },
            entries = navigationState.toEntries(
                entryProvider = entryProvider {
                    entry<Route.Library> {
                        val libraryViewModel: LibraryViewModel =
                            viewModel(factory = LibraryViewModel.Factory)
                        LibraryScreen(
                            viewModel = libraryViewModel,
                            onMusicTrackClick = { song ->
                                playerViewModel.play(song.id)
                            }
                        )
                    }
                    entry<Route.Playlists> {
                        PlaylistsScreen()
                    }
                    entry<Route.Settings> {
                        SettingsScreen(viewModel(factory = SettingsViewModel.Factory))
                    }
                    entry<Route.MusicPlayer> {
                        MusicPlayerScreen(it.musicTrackId, playerViewModel)
                    }
                }
            )
        )
    }
}