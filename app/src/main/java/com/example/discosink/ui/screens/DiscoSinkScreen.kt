package com.example.discosink.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import com.example.discosink.ui.components.MusicInfo
import com.example.discosink.ui.components.PlaybackControls
import com.example.discosink.viewmodel.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DiscoSinkScreen(viewModel: MusicViewModel) {

    val song = viewModel.tracks.value.getOrNull(viewModel.currentMusicTrackIndex)

    var sliderPosition by remember {
        mutableFloatStateOf(0f)
    }

    val context = LocalContext.current

    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    var hasAudioPermission by remember(context, audioPermission) {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasAudioPermission = it }

    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            audioPermissionLauncher.launch(audioPermission)
            viewModel.loadLocalTracks()
        } else {
            viewModel.loadLocalTracks()
        }
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            sliderPosition = viewModel.getCurrentPosition().toFloat()
            delay(500.milliseconds)
        }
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
                // TODO: Track image

            }

            Spacer(modifier = Modifier.height(24.dp))

            MusicInfo(song)

            Spacer(modifier = Modifier.height(24.dp))

            Slider(
                value = sliderPosition,
                onValueChange = {
                    sliderPosition = it
                    viewModel.seekTo(it.toInt())
                },
                valueRange = 0f..viewModel.getDuration().toFloat()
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