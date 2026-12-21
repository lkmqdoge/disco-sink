package com.example.discosink.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.ui.components.MusicInfo
import com.example.discosink.ui.components.PlaybackControls
import com.example.discosink.viewmodel.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MusicPlayerScreen(viewModel: MusicViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val position by viewModel.position.collectAsStateWithLifecycle(initialValue = 0L)
    val song = state.currentSong

    var sliderPosition by remember {
        mutableFloatStateOf(0f)
    }

    val cover by produceState<ImageBitmap?>(initialValue = null, song?.id) {
        value = song?.let { viewModel.getCover(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = Color.Black
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "NOW PLAYING",
                color = Color.LightGray,
                fontSize = 14.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier
                    .size(320.dp),
                shape = RectangleShape,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.12f)
                )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    cover?.let {
                        Image(
                            bitmap = it,
                            contentDescription = song?.let { s -> "${s.title} — ${s.artist}" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: Icon(
                        imageVector = Icons.Default.MusicNote,
                        modifier = Modifier.size(48.dp),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            MusicInfo(song)

            Spacer(modifier = Modifier.height(24.dp))

            Slider(
                value = position.toFloat(),
                onValueChange = {
                    viewModel.seekTo(it.toInt())
                },
                valueRange = 0f..state.durationMs.coerceAtLeast(1L).toFloat()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = viewModel.formatDuration(sliderPosition.toInt()),
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
                Text(
                    text = viewModel.formatDuration(viewModel.getDuration()),
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }

            PlaybackControls(viewModel)
        }
    }
}