package com.example.discosink.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOn
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.ShuffleOn
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.example.discosink.viewmodel.MusicViewModel
import androidx.compose.runtime.collectAsState
import androidx.media3.common.Player

@Composable
fun PlaybackControls(viewModel: MusicViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // top row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // shuffle
            IconButton(
                onClick = {
                    viewModel.toggleShuffle()
                }
            ) {
                Icon(
                    imageVector = if (viewModel.state.collectAsState().value.shuffleModeEnabled)
                        Icons.Default.ShuffleOn
                    else
                        Icons.Default.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }
            // previous button
            IconButton(
                onClick = viewModel::previousSong
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }

            // pause/resume
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                )
            ) {
                IconButton(
                    onClick = viewModel::togglePlayback
                ) {
                    Icon(
                        imageVector =
                            if (viewModel.state.collectAsState().value.isPlaying)
                                Icons.Default.Pause
                            else
                                Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            // next button
            IconButton(
                onClick = viewModel::nextSong
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }

            // loop
            IconButton(
                onClick = {
                    viewModel.cycleLoopMode()
                }
            ) {
                Icon(
                    imageVector = when(viewModel.state.collectAsState().value.repeatMode) {
                        Player.REPEAT_MODE_OFF -> Icons.Default.Repeat
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                        Player.REPEAT_MODE_ALL -> Icons.Default.RepeatOn
                        else -> Icons.Default.Repeat
                    },
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        // Bottom row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // backward 5
            IconButton(
                onClick = {viewModel.skipSeconds(-5)}
            ) {
                Icon(
                    imageVector = Icons.Default.Replay5,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }
            // forward 5
            IconButton(
                onClick = {viewModel.skipSeconds(5)}
            ) {
                Icon(
                    imageVector = Icons.Default.Forward5,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}