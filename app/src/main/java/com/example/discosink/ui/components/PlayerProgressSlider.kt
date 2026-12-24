
package com.example.discosink.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.discosink.common.utils.formatDuration
import kotlinx.coroutines.flow.Flow

@Composable
fun PlayerProgressSlider(
    positionFlow: Flow<Long>,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val position by positionFlow.collectAsStateWithLifecycle(
        initialValue = 0L
    )

    val duration = durationMs.coerceAtLeast(1L)

    var sliderPosition by remember(positionFlow, duration) {
        mutableFloatStateOf(
            position.coerceIn(0L, duration).toFloat()
        )
    }

    val sliderState = remember(duration) {
        SliderState(
            value = sliderPosition,
            trackRange = 0f..duration.toFloat()
        )
    }

    var isDragging by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(position, duration) {
        if (!isDragging) {
            sliderPosition = position
                .coerceIn(0L, duration)
                .toFloat()
        }
    }

    LaunchedEffect(sliderPosition) {
        sliderState.value = sliderPosition
    }

    val sliderColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top
    ) {
        Slider(
            state = sliderState,
            onValueChange = { newPosition: Float ->
                isDragging = true
                sliderPosition = newPosition
                sliderState.value = newPosition
            },
            onValueChangeFinished = {
                onSeek(sliderPosition.toLong())
                isDragging = false
            },
            enabled = durationMs > 0L,
            thumb = {
                Box(
                    Modifier
                        .size(24.dp)
                        .padding(4.dp)
                        .background(sliderColor, RectangleShape)
                )
            },
            track = { state: SliderState ->
                val range = state.trackRange
                val fraction = if (range.endInclusive > range.start) {
                    ((state.value - range.start) /
                            (range.endInclusive - range.start)).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Box(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .align(Alignment.CenterStart)
                            .height(6.dp)
                            .padding(end = 16.dp)
                            .background(sliderColor, CircleShape)
                    )

                    Box(
                        Modifier
                            .fillMaxWidth(1f - fraction)
                            .align(Alignment.CenterEnd)
                            .height(1.dp)
                            .padding(start = 16.dp)
                            .background(sliderColor, CircleShape)
                    )
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y=(-12).dp), // offset hack because I don't understand why there is gap
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(sliderPosition.toLong()),
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Text(
                text = formatDuration(durationMs),
                color = Color.LightGray,
                fontSize = 12.sp
            )
        }
    }
}
