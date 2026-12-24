package com.example.discosink.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.discosink.common.utils.formatDuration
import com.example.discosink.data.Song

@Composable
fun MusicTrackItem(
    song: Song,
    coverLoader: suspend (Song) -> ImageBitmap?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(60.dp)
            .padding(4.dp)
            .fillMaxWidth()
    ) {
        MusicTrackCover(
            song = song,
            coverLoader = coverLoader,
            modifier = Modifier
                .size(52.dp)
                .padding(4.dp)
        )

        Column(
            modifier = Modifier
                .padding(4.dp)
                .weight(1f)
        ) {
            Text(
                text = song.title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = song.artist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            modifier = Modifier
                .padding(4.dp),
            text = formatDuration(song.durationMs),
            maxLines = 1
        )
    }
}