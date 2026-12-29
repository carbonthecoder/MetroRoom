package com.metrolist.shared.ui.equalizer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.SpatialAudioConfig
import com.metrolist.shared.equalizer.SpatialAudioEffects
import com.metrolist.shared.settings.Settings
import kotlin.math.roundToInt

/**
 * Spatial & Bass DSP controls (Bass Boost, Room Reverb, 8D Audio).
 * Works identically on Android, Linux, and Windows via [com.metrolist.shared.equalizer.SpatialAudioProcessor].
 */
@Composable
fun SpatialAudioSection(modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) {
        val s = Settings.shared
        SpatialAudioEffects.bindPersistence(
            initial =
                SpatialAudioConfig(
                    bassBoostPercent = s.spatialBassBoostPercent,
                    reverbPercent = s.spatialReverbPercent,
                    eightDEnabled = s.spatialEightDEnabled,
                    eightDSpeedHz = s.spatialEightDSpeedHz,
                ),
            persist = { cfg ->
                s.spatialBassBoostPercent = cfg.bassBoostPercent
                s.spatialReverbPercent = cfg.reverbPercent
                s.spatialEightDEnabled = cfg.eightDEnabled
                s.spatialEightDSpeedHz = cfg.eightDSpeedHz
            },
        )
    }
    val config = SpatialAudioEffects.uiState

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Spatial & Bass FX",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Live Bass Boost, Reverb & 8D orbit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (config.isActive) {
                    TextButton(onClick = SpatialAudioEffects::reset) {
                        Text("Reset")
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Bass Boost", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${config.bassBoostPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = config.bassBoostPercent.toFloat(),
                    onValueChange = { SpatialAudioEffects.setBassBoost(it.roundToInt()) },
                    valueRange = 0f..100f,
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Room Reverb", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${config.reverbPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = config.reverbPercent.toFloat(),
                    onValueChange = { SpatialAudioEffects.setReverb(it.roundToInt()) },
                    valueRange = 0f..100f,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("8D Spatial Audio", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    Text(
                        "Smoothly rotates sound around your headphones",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = config.eightDEnabled,
                    onCheckedChange = SpatialAudioEffects::setEightDEnabled,
                )
            }

            AnimatedVisibility(visible = config.eightDEnabled) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("8D Orbit Speed", style = MaterialTheme.typography.bodySmall)
                        val secondsPerLoop = (1f / config.eightDSpeedHz.coerceAtLeast(0.05f))
                        Text(
                            "${((secondsPerLoop * 10f).roundToInt() / 10f)}s loop",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = config.eightDSpeedHz,
                        onValueChange = SpatialAudioEffects::setEightDSpeedHz,
                        valueRange =
                            SpatialAudioConfig.MIN_EIGHT_D_SPEED_HZ..SpatialAudioConfig.MAX_EIGHT_D_SPEED_HZ,
                    )
                }
            }
        }
    }
}
