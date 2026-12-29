package com.metrolist.shared.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Immutable
data class MetroRoomThemePreset(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val glowStart: Color,
    val glowEnd: Color,
)

object MetroRoomThemes {
    val presets: List<MetroRoomThemePreset> =
        listOf(
            MetroRoomThemePreset(
                id = "default",
                label = "Midnight Cyan",
                primary = Color(0xFF22D3EE),
                secondary = Color(0xFF8B5CF6),
                glowStart = Color(0xFF22D3EE),
                glowEnd = Color(0xFF8B5CF6),
            ),
            MetroRoomThemePreset(
                id = "violet_room",
                label = "Violet Room",
                primary = Color(0xFFA78BFA),
                secondary = Color(0xFFF472B6),
                glowStart = Color(0xFF8B5CF6),
                glowEnd = Color(0xFFEC4899),
            ),
            MetroRoomThemePreset(
                id = "emerald_pulse",
                label = "Emerald Pulse",
                primary = Color(0xFF34D399),
                secondary = Color(0xFF22D3EE),
                glowStart = Color(0xFF10B981),
                glowEnd = Color(0xFF06B6D4),
            ),
            MetroRoomThemePreset(
                id = "crimson_studio",
                label = "Crimson Studio",
                primary = Color(0xFFFB7185),
                secondary = Color(0xFFF59E0B),
                glowStart = Color(0xFFE11D48),
                glowEnd = Color(0xFFF97316),
            ),
            MetroRoomThemePreset(
                id = "sunset_gold",
                label = "Sunset Gold",
                primary = Color(0xFFFBBF24),
                secondary = Color(0xFFF43F5E),
                glowStart = Color(0xFFF59E0B),
                glowEnd = Color(0xFFE11D48),
            ),
        )

    var selectedPresetId by mutableStateOf("default")
        private set

    var ambientGlowEnabled by mutableStateOf(true)
        private set

    val active: MetroRoomThemePreset
        get() = presets.firstOrNull { it.id == selectedPresetId } ?: presets.first()

    fun selectPreset(id: String) {
        selectedPresetId = presets.firstOrNull { it.id == id }?.id ?: "default"
    }

    fun setAmbientGlow(enabled: Boolean) {
        ambientGlowEnabled = enabled
    }

    fun applyAccent(
        scheme: ColorScheme,
        preset: MetroRoomThemePreset = active,
    ): ColorScheme =
        scheme.copy(
            primary = preset.primary,
            onPrimary = Color(0xFF041016),
            primaryContainer = preset.primary.copy(alpha = 0.24f),
            onPrimaryContainer = preset.primary.copy(alpha = 0.95f),
            secondary = preset.secondary,
            onSecondary = Color(0xFF140B26),
            secondaryContainer = preset.secondary.copy(alpha = 0.22f),
            onSecondaryContainer = preset.secondary.copy(alpha = 0.95f),
            tertiary = preset.glowEnd,
        )
}

/**
 * Ambient radial gradient modifier for MetroRoom cards and player headers.
 * Uses the active [MetroRoomThemePreset] colors with subtle alpha so text stays crisp.
 */
@Composable
fun Modifier.metroRoomAmbientGlow(
    enabled: Boolean = MetroRoomThemes.ambientGlowEnabled,
    preset: MetroRoomThemePreset = MetroRoomThemes.active,
    alpha: Float = 0.24f,
): Modifier {
    if (!enabled) return this
    return this.background(
        Brush.linearGradient(
            colors =
                listOf(
                    preset.glowStart.copy(alpha = alpha),
                    preset.glowEnd.copy(alpha = alpha * 0.75f),
                    Color.Transparent,
                ),
            start = Offset.Zero,
            end = Offset(900f, 500f),
        ),
    )
}

/**
 * Compact horizontal preset strip for switching MetroRoom's accent & ambient glow live.
 */
@Composable
fun MetroRoomThemePresetStrip(
    onSelect: (MetroRoomThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeId = MetroRoomThemes.selectedPresetId
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetroRoomThemes.presets.forEach { preset ->
            val selected = preset.id == activeId
            Surface(
                shape = RoundedCornerShape(50),
                color =
                    if (selected) {
                        preset.primary.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .border(
                            width = if (selected) 1.5.dp else 0.dp,
                            color = if (selected) preset.primary else Color.Transparent,
                            shape = RoundedCornerShape(50),
                        ).clickable {
                            MetroRoomThemes.selectPreset(preset.id)
                            onSelect(preset)
                        },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(preset.glowStart, preset.glowEnd),
                                    ),
                                ),
                    )
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
