package com.example.discosink.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toLong
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.data.Song
import com.example.discosink.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniPlayer(
    onMusicTrackClick: (Song?) -> Unit,
    viewModel: MusicViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val position by viewModel.position.collectAsStateWithLifecycle(initialValue = 0L)
    val song = state.currentSong

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    val cover by produceState<ImageBitmap?>(initialValue = null, song?.id) {
        value = song?.let { viewModel.getCover(it) }
    }

    AnimatedVisibility(
        visible = song != null
    ) { }

    Box(
        modifier = Modifier
            .height(80.dp)
            .padding(paddingValues = PaddingValues(
                horizontal = 16.dp
            ))
            .clickable { onMusicTrackClick(song) },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LinearProgressIndicator(
                progress = { position.toFloat()/state.durationMs },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .height(4.dp)
            )

            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                // Music track info
                Column(
                    modifier = Modifier
                        .weight(1f)
                ){
                    Text(
                        text = song?.title ?: "null",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                    )

                    Text(
                        text = song?.artist ?: "null",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                    )
                }


                // Playback controls
                MiniPlayerPlaybackControls(
                    viewModel = viewModel
                )
            }
        }
    }
}