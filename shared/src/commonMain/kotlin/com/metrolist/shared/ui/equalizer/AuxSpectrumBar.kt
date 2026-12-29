package com.metrolist.shared.ui.equalizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioSpectrumMeter
import com.metrolist.shared.ui.theme.MetroRoomThemes
import kotlinx.coroutines.delay

/**
 * Live 18-band neon spectrum visualizer powered by [AudioSpectrumMeter].
 * Automatically registers/unregisters its consumer so audio analysis costs 0% when hidden.
 */
@Composable
fun AuxSpectrumBar(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
) {
    var levels by remember { mutableStateOf(FloatArray(18)) }
    val preset = MetroRoomThemes.active

    DisposableEffect(Unit) {
        AudioSpectrumMeter.addConsumer()
        onDispose { AudioSpectrumMeter.removeConsumer() }
    }

    LaunchedEffect(Unit) {
        while (true) {
            levels = AudioSpectrumMeter.levels()
            delay(40L)
        }
    }

    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val count = levels.size.coerceAtLeast(1)
        val gap = size.width * 0.015f
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
        val brush = Brush.horizontalGradient(listOf(preset.glowStart, preset.glowEnd))
        for (i in 0 until count) {
            val raw = levels[i].coerceIn(0f, 1f)
            val barH = (size.height * (0.14f + raw * 0.86f)).coerceAtLeast(3f)
            val x = i * (barWidth + gap)
            val y = size.height - barH
            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                alpha = 0.45f + raw * 0.55f,
            )
        }
    }
}
