package com.example.discosink.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.discosink.data.Song

@Composable
fun MusicTrackCover(
    song: Song?,
    coverLoader: suspend (Song) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val cover by produceState<ImageBitmap?>(initialValue = null, song?.id) {
        value = song?.let { coverLoader(it) }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        cover?.let {
            Image(
                bitmap = it,
                contentDescription = song.let { s -> "${s?.title} — ${s?.artist}" },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: PlaceHolderIcon()
    }
}

@Composable
private fun PlaceHolderIcon() {
    Icon(
        imageVector = Icons.Default.MusicNote,
        modifier = Modifier.size(36.dp),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
}