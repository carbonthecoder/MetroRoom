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
                label = "OLED White",
                primary = Color(0xFFFFFFFF),
                secondary = Color(0xFFD4D4D8),
                glowStart = Color(0xFFFFFFFF),
                glowEnd = Color(0xFF52525B),
            ),
            MetroRoomThemePreset(
                id = "graphite",
                label = "Graphite",
                primary = Color(0xFFE4E4E7),
                secondary = Color(0xFFA1A1AA),
                glowStart = Color(0xFFD4D4D8),
                glowEnd = Color(0xFF3F3F46),
            ),
            MetroRoomThemePreset(
                id = "rose",
                label = "Rose",
                primary = Color(0xFFFA243C),
                secondary = Color(0xFFFF6482),
                glowStart = Color(0xFFFA243C),
                glowEnd = Color(0xFF7F1D1D),
            ),
            MetroRoomThemePreset(
                id = "emerald",
                label = "Emerald",
                primary = Color(0xFF1DB954),
                secondary = Color(0xFF4ADE80),
                glowStart = Color(0xFF1DB954),
                glowEnd = Color(0xFF14532D),
            ),
            MetroRoomThemePreset(
                id = "warm_sand",
                label = "Warm Sand",
                primary = Color(0xFFD6B28E),
                secondary = Color(0xFFA8A29E),
                glowStart = Color(0xFFD6B28E),
                glowEnd = Color(0xFF57534E),
            ),
        )

    var selectedPresetId by mutableStateOf("default")
        private set

    var ambientGlowEnabled by mutableStateOf(false)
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
        if (preset.id == "default" || preset.id == "graphite") {
            scheme.copy(
                primary = preset.primary,
                onPrimary = Color(0xFF000000),
                primaryContainer = Color(0xFF232327),
                onPrimaryContainer = Color(0xFFFAFAFA),
                secondary = preset.secondary,
                onSecondary = Color(0xFF09090B),
                secondaryContainer = Color(0xFF1C1C1F),
                onSecondaryContainer = Color(0xFFE4E4E7),
                tertiary = Color(0xFFA1A1AA),
            )
        } else {
            scheme.copy(
                primary = preset.primary,
                onPrimary = Color(0xFF000000),
                primaryContainer = preset.primary.copy(alpha = 0.20f),
                onPrimaryContainer = preset.primary,
                secondary = preset.secondary,
                onSecondary = Color(0xFF000000),
                secondaryContainer = preset.secondary.copy(alpha = 0.16f),
                onSecondaryContainer = preset.secondary,
                tertiary = preset.secondary,
            )
        }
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
