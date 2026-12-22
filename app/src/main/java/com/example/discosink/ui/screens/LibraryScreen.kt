package com.example.discosink.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.data.Song
import com.example.discosink.ui.components.MusicTrackItem
import com.example.discosink.viewmodel.LibraryViewModel
import com.example.discosink.viewmodel.MusicViewModel

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onMusicTrackClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
        } else {
            viewModel.load()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            state.isLoading && state.songs.isEmpty() -> CircularProgressIndicator()
            state.songs.isEmpty() -> Text(text = "There is no music :(")
            else -> LazyColumn {
                items(
                    items = state.songs,
                    key = { it.id },
                    contentType = { "song" }
                ) { song ->
                    MusicTrackItem(
                        song = song,
                        coverLoader = { viewModel.getCover(it, 256) },
                        modifier = modifier.clickable {
                            onMusicTrackClick(song)
                        }
                    )
                }
            }
        }
    }
}