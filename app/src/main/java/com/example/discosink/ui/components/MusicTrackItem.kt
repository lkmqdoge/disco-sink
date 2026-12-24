package com.example.discosink.ui.components

import android.media.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.discosink.data.Song

@Composable
fun MusicTrackItem(
    song: Song,
    coverLoader: suspend (Song) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    val cover by produceState<ImageBitmap?>(initialValue = null, song.id) {
        value = coverLoader(song)
    }

    Row(
        modifier = modifier
            .height(60.dp)
            .padding(4.dp)
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
        ) {
            cover?.let {
                Image(
                    bitmap = it,
                    contentDescription = song.let { s -> "${s.title} — ${s.artist}" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } ?: Icon( // if there is no album cover display music note icon
                imageVector = Icons.Default.MusicNote,
                modifier = Modifier.size(36.dp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        VerticalDivider(
            modifier = modifier
                .padding(4.dp),
            thickness = 1.dp
        )

        Column(
            modifier = Modifier.padding(4.dp)
        ) {
            Text(
                text = song.title,
                fontWeight = FontWeight.SemiBold,
                overflow = TextOverflow.Clip
            )
            Text(
                text = song.artist,
                overflow = TextOverflow.Clip
            )
        }
    }
}