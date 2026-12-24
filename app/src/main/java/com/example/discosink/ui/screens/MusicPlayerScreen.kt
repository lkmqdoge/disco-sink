package com.example.discosink.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.ui.components.MusicInfo
import com.example.discosink.ui.components.MusicTrackCover
import com.example.discosink.ui.components.PlaybackControls
import com.example.discosink.ui.components.PlayerProgressSlider
import com.example.discosink.viewmodel.MusicViewModel

@Composable
fun MusicPlayerScreen(
    viewModel: MusicViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val song = state.currentSong


    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MusicTrackCover(
                modifier = Modifier
                    .size(400.dp),
                song = song,
                coverLoader = { viewModel.getCover(it, 2000)}
            )

            Spacer(modifier = Modifier.height(12.dp))

            MusicInfo(song)

            Spacer(modifier = Modifier.height(12.dp))

            PlayerProgressSlider(
                positionFlow = viewModel.position,
                durationMs = state.durationMs,
                onSeek = { viewModel.seekTo( it.toInt() )}
            )

            PlaybackControls(viewModel)
        }
    }
}