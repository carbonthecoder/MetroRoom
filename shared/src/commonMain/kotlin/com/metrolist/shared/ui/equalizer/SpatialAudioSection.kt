package com.metrolist.shared.ui.equalizer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.SpatialAudioConfig
import com.metrolist.shared.equalizer.SpatialAudioEffects
import com.metrolist.shared.settings.Settings
import kotlin.math.roundToInt

@Immutable
private data class AudioMoodPreset(
    val label: String,
    val bass: Int,
    val reverb: Int,
    val eightD: Boolean,
    val eightDSpeedHz: Float = 0.12f,
    val speed: Float = 1f,
    val pitch: Float = 1f,
)

private val audioMoodPresets =
    listOf(
        AudioMoodPreset("Normal", bass = 0, reverb = 0, eightD = false, speed = 1f, pitch = 1f),
        AudioMoodPreset("Bass Head", bass = 85, reverb = 0, eightD = false, speed = 1f, pitch = 1f),
        AudioMoodPreset("Slowed + Reverb", bass = 45, reverb = 72, eightD = false, speed = 0.85f, pitch = 0.88f),
        AudioMoodPreset("Nightcore", bass = 25, reverb = 15, eightD = false, speed = 1.22f, pitch = 1.18f),
        AudioMoodPreset("Concert Hall", bass = 20, reverb = 85, eightD = false, speed = 1f, pitch = 1f),
        AudioMoodPreset("8D Immersion", bass = 30, reverb = 35, eightD = true, eightDSpeedHz = 0.11f, speed = 1f, pitch = 1f),
    )

/**
 * Spatial & Bass DSP controls (1-tap Mood Presets, Bass Boost, Room Reverb, 8D Audio).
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
    val settings = Settings.shared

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
                        text = "Live mood presets, Bass Boost, Reverb & 8D",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (config.isActive || settings.playbackSpeed != 1f || settings.playbackPitch != 1f) {
                    TextButton(
                        onClick = {
                            SpatialAudioEffects.reset()
                            settings.playbackSpeed = 1f
                            settings.playbackPitch = 1f
                        },
                    ) {
                        Text("Reset")
                    }
                }
            }

            // 1-tap audio mood presets (including Slowed + Reverb & Nightcore).
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                audioMoodPresets.forEach { mood ->
                    val selected =
                        config.bassBoostPercent == mood.bass &&
                            config.reverbPercent == mood.reverb &&
                            config.eightDEnabled == mood.eightD
                    Surface(
                        shape = RoundedCornerShape(50),
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    SpatialAudioEffects.update {
                                        SpatialAudioConfig(
                                            bassBoostPercent = mood.bass,
                                            reverbPercent = mood.reverb,
                                            eightDEnabled = mood.eightD,
                                            eightDSpeedHz = mood.eightDSpeedHz,
                                        )
                                    }
                                    settings.playbackSpeed = mood.speed
                                    settings.playbackPitch = mood.pitch
                                },
                    ) {
                        Text(
                            text = mood.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color =
                                if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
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
