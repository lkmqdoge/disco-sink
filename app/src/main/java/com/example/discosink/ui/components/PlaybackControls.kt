package com.example.discosink.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.discosink.viewmodel.MusicViewModel

@Composable
fun PlaybackControls(viewModel: MusicViewModel) {
    val shuffleEnabled = viewModel.state.collectAsState().value.shuffleModeEnabled
    val repeatMode = viewModel.state.collectAsState().value.repeatMode
    val repeatModeEnabled = repeatMode == Player.REPEAT_MODE_ONE ||
            repeatMode == Player.REPEAT_MODE_ALL


    val enabledColor = MaterialTheme.colorScheme.secondary
    val disabledColor = enabledColor.copy(alpha = 0.4f)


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
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (shuffleEnabled) enabledColor else disabledColor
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
                    modifier = Modifier.size(48.dp),
                    imageVector = when(repeatMode) {
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                        else -> Icons.Default.Repeat
                    },
                    tint = if (repeatModeEnabled) enabledColor else disabledColor,
                    contentDescription = null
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