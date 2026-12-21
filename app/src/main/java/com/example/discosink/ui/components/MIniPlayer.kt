package com.example.discosink.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.data.Song
import com.example.discosink.viewmodel.MusicViewModel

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

    Box(
        modifier = Modifier
            .height(48.dp)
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
//            Slider(
//                value = position.toFloat(),
//                onValueChange = {
//                    viewModel.seekTo(it.toInt())
//                },
//                valueRange = 0f..state.durationMs.coerceAtLeast(1L).toFloat()
//            )

            Text(
                text = song?.title ?: "null",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = song?.artist ?: "null",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray
            )
        }
    }
}