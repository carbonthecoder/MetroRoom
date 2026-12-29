@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import com.metrolist.shared.generated.resources.onboarding_privacy_open_failed
import com.metrolist.shared.generated.resources.onboarding_step_of
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.settings.AppLayout
import com.metrolist.shared.settings.MiniPlayerType
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.ui.components.GroupedListItem
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MetrolistIconsBrand
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.PredictiveNavigationContent
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.theme.MetroRoomThemePresetStrip
import com.metrolist.shared.ui.theme.MetroRoomThemes
import com.metrolist.shared.ui.tv.PointerSelectionContainer
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class OnboardingPage {
    WELCOME,
    MIGRATION,
    MIGRATION_COMPLETE,
    NOTIFICATIONS,
    LOOK_AND_VIBE,
    PLAYBACK,
    LANGUAGE_LYRICS,
    CRASH_REPORTS,
    FINISH,
}

data class OnboardingPageContent(
    val page: OnboardingPage,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val step: Int,
    val stepCount: Int,
    val primaryLabel: String,
    val secondaryLabel: String?,
    val isWorking: Boolean,
    val error: String?,
    val backLabel: String,
    val onPrimary: () -> Unit,
    val onSecondary: (() -> Unit)?,
    val onBack: (() -> Unit)?,
)

@Composable
fun OnboardingTransition(
    content: OnboardingPageContent,
    previousContent: OnboardingPageContent?,
    body: @Composable (OnboardingPageContent) -> Unit,
) {
    val history = remember { mutableMapOf<OnboardingPage, OnboardingPageContent>() }
    SideEffect {
        history[content.page] = content
        previousContent?.let { history[it.page] = it }
    }
    PredictiveNavigationContent(
        targetState = content.page,
        previousState = previousContent?.page ?: content.page,
        backEnabled = previousContent != null && content.onBack != null && !content.isWorking,
        onBack = { checkNotNull(content.onBack).invoke() },
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        body(
            when (page) {
                content.page -> content
                previousContent?.page -> checkNotNull(previousContent)
                else -> history.getValue(page)
            },
        )
    }
}

@Composable
fun OnboardingContent(
    content: OnboardingPageContent,
    welcomeContent: @Composable (Modifier) -> Unit,
    featureContent: @Composable (OnboardingPage) -> Unit,
    modifier: Modifier = Modifier,
    preferredActionModifier: Modifier = Modifier,
    previousContent: OnboardingPageContent? = null,
) {
    var paused by rememberSaveable { mutableStateOf(false) }
    OnboardingTransition(content, previousContent) { page ->
        OnboardingPageLayout(page, welcomeContent, featureContent, modifier, preferredActionModifier, paused) { paused = it }
    }
}

@Composable
private fun OnboardingPageLayout(
    content: OnboardingPageContent,
    welcomeContent: @Composable (Modifier) -> Unit,
    featureContent: @Composable (OnboardingPage) -> Unit,
    modifier: Modifier = Modifier,
    preferredActionModifier: Modifier,
    paused: Boolean,
    onPausedChange: (Boolean) -> Unit,
) {
    val welcome = content.page == OnboardingPage.WELCOME
    val stepDescription = stringResource(Res.string.onboarding_step_of, content.step, content.stepCount)
    val progress = (content.step.toFloat() / content.stepCount.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier.fillMaxSize().clipToBounds().semantics {
            paneTitle = content.title
            stateDescription = stepDescription
        },
    ) {
        AnimatedVisibility(visible = welcome, enter = fadeIn(tween(300)), exit = fadeOut(tween(260))) {
            WelcomeBackdrop(paused, onFinished = { onPausedChange(true) })
        }
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            val wide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED && maxWidth > maxHeight
            val gutter = if (wide) 56.dp else 24.dp
            val stageWidth = minOf(maxWidth, 620.dp)
            val availableHeight = maxHeight
            Column(Modifier.width(stageWidth).fillMaxHeight().align(Alignment.Center)) {
                // Clean top progress bar + Aux badge header on every step.
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = gutter, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.aux_icon),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)),
                    )
                    Text(
                        text = "aux",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${content.step}/${content.stepCount}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (welcome) {
                        IconButton(onClick = { onPausedChange(!paused) }, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                if (paused) MetrolistIcons.Filled.PlayArrow else MetrolistIcons.Filled.Pause,
                                contentDescription = stringResource(if (paused) Res.string.play else Res.string.pause),
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = gutter)
                            .height(3.dp)
                            .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                )

                Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                    val pageContent = content
                    val pageWelcome = pageContent.page == OnboardingPage.WELCOME
                    val scrollState = rememberScrollState()
                    BoxWithConstraints(
                        Modifier
                            .fillMaxSize()
                            .background(if (pageWelcome) Color.Transparent else MaterialTheme.colorScheme.surface),
                    ) {
                        val viewportHeight = maxHeight
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .verticalScrollWithDrag(scrollState)
                                .heightIn(min = viewportHeight)
                                .padding(horizontal = gutter, vertical = if (availableHeight < 500.dp) 18.dp else 28.dp),
                            verticalArrangement = if (pageWelcome) Arrangement.Center else Arrangement.Top,
                        ) {
                            if (pageWelcome) {
                                // Distinct asymmetric Aux Welcome hero (not MetroList's bottom-aligned layout).
                                Box(
                                    modifier =
                                        Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                                    ),
                                                ),
                                            ).border(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                                RoundedCornerShape(24.dp),
                                            ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(Res.drawable.aux_icon),
                                        contentDescription = "Aux",
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)),
                                    )
                                }
                                Spacer(Modifier.height(22.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = "// music without the rent",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(bottom = 18.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                pageContent.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = pageContent.page.eyebrowTag(),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Text(
                                pageContent.title,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (pageWelcome) 38.sp else 30.sp,
                                lineHeight = if (pageWelcome) 43.sp else 36.sp,
                                letterSpacing = (-0.6).sp,
                                modifier = Modifier.widthIn(max = 540.dp).semantics { heading() },
                            )
                            Text(
                                pageContent.description,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp).widthIn(max = 520.dp),
                            )

                            if (pageWelcome) {
                                Spacer(Modifier.height(22.dp))
                                AuxWelcomeHighlights()
                            }

                            val details =
                                when (pageContent.page) {
                                    OnboardingPage.CRASH_REPORTS -> {
                                        listOf(
                                            MetrolistIcons.Outlined.Tune to "Opt-in only. Flip it off anytime.",
                                            MetrolistIcons.Outlined.Info to "Stack traces so crashes actually get fixed.",
                                            MetrolistIcons.Rounded.Lock to "No listening history, no accounts, no ads.",
                                        )
                                    }

                                    OnboardingPage.NOTIFICATIONS -> {
                                        listOf(
                                            MetrolistIcons.Outlined.PlayArrow to "Lockscreen & shade playback controls",
                                            MetrolistIcons.Outlined.Download to "Offline download bars when songs finish",
                                            MetrolistIcons.Outlined.Group to "Live Rooms invites & chat pings",
                                            MetrolistIcons.Outlined.Refresh to "Heads-up when a new Aux build drops",
                                        )
                                    }

                                    else -> {
                                        emptyList()
                                    }
                                }
                            if (details.isNotEmpty()) {
                                Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
                                    details.forEachIndexed { index, (icon, label) ->
                                        GroupedListItem(index = index, count = details.size) {
                                            Row(
                                                Modifier.fillMaxWidth().padding(15.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            ) {
                                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                            if (pageContent.page == OnboardingPage.CRASH_REPORTS || pageWelcome) {
                                Spacer(Modifier.height(10.dp))
                                PrivacyLink()
                            }
                            featureContent(pageContent.page)
                            pageContent.error?.let {
                                Text(
                                    it,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                                )
                            }
                        }
                    }
                }
                OnboardingBottomActions(
                    content,
                    preferredActionModifier,
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = availableHeight * 0.45f)
                        .verticalScrollWithDrag(rememberScrollState())
                        .padding(horizontal = gutter, vertical = 16.dp),
                )
            }
        }
    }
}

private fun OnboardingPage.eyebrowTag(): String =
    when (this) {
        OnboardingPage.WELCOME -> "// boot"
        OnboardingPage.MIGRATION -> "// import_old_db"
        OnboardingPage.MIGRATION_COMPLETE -> "// migrated"
        OnboardingPage.NOTIFICATIONS -> "// alerts"
        OnboardingPage.LOOK_AND_VIBE -> "// theme.cfg"
        OnboardingPage.PLAYBACK -> "// audio.dsp"
        OnboardingPage.LANGUAGE_LYRICS -> "// locale & lyrics"
        OnboardingPage.CRASH_REPORTS -> "// telemetry (nope?)"
        OnboardingPage.FINISH -> "// enter"
    }

@Composable
private fun AuxWelcomeHighlights() {
    val chips =
        listOf(
            "no ads",
            "live rooms + voting",
            "8D / crossfeed / EQ",
            "spotify + apple import",
        )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        chips.take(2).forEach { label ->
            AuxTagChip(label)
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        chips.drop(2).forEach { label ->
            AuxTagChip(label)
        }
    }
}

@Composable
private fun AuxTagChip(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier =
            Modifier.border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(50),
            ),
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
        )
    }
}

/**
 * Shared Look & Vibe onboarding card: Simple Music UI toggle, Aux accent presets, Ambient Glow.
 */
@Composable
fun AuxLookAndVibePanel(modifier: Modifier = Modifier) {
    val settings = Settings.shared
    var simpleUi by remember {
        mutableStateOf(
            settings.appLayout == AppLayout.FOCUSED &&
                settings.playerBackgroundStyle == PlayerBackgroundStyle.BLURRED_ARTWORK &&
                settings.sliderStyle == SliderStyle.SLIM,
        )
    }
    var ambientGlow by remember { mutableStateOf(settings.ambientPlayerGlowEnabled) }

    Column(
        modifier = modifier.fillMaxWidth().padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Simple Music UI", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Clean blurred artwork player, slim bar, zero clutter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = simpleUi,
                    onCheckedChange = { enabled ->
                        simpleUi = enabled
                        if (enabled) {
                            settings.appLayout = AppLayout.FOCUSED
                            settings.playerBackgroundStyle = PlayerBackgroundStyle.BLURRED_ARTWORK
                            settings.sliderStyle = SliderStyle.SLIM
                            settings.miniPlayerType = MiniPlayerType.MODERN
                            settings.immersivePlayer = true
                        } else {
                            settings.appLayout = AppLayout.EXPRESS
                            settings.playerBackgroundStyle = PlayerBackgroundStyle.SOLID
                            settings.sliderStyle = SliderStyle.DEFAULT
                        }
                    },
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Accent palette", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                MetroRoomThemePresetStrip(
                    onSelect = { preset -> settings.metroRoomThemePreset = preset.id },
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Ambient glow", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Subtle tint wash behind Live Rooms and player cards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = ambientGlow,
                    onCheckedChange = { enabled ->
                        ambientGlow = enabled
                        settings.ambientPlayerGlowEnabled = enabled
                        MetroRoomThemes.setAmbientGlow(enabled)
                    },
                )
            }
        }
    }
}

/**
 * Shared 4-option Authentication & Entry stack in exact requested order:
 *  1. Sign in with YouTube (official icon)
 *  2. Import a playlist from Spotify (official icon)
 *  3. Import a playlist from Apple Music (official icon)
 *  4. Continue as Guest
 */
@Composable
fun AuxEntryAuthOptions(
    onSignInYouTube: () -> Unit,
    onImportSpotify: () -> Unit,
    onImportAppleMusic: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onRestoreBackup: (() -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Sign in with YouTube
        AuxAuthOptionCard(
            icon = MetrolistIconsBrand.YouTube,
            title = "Sign in with YouTube",
            subtitle = "Sync likes, history, and playlists",
            emphasized = true,
            enabled = enabled,
            onClick = onSignInYouTube,
        )
        // 2. Import a playlist from Spotify
        AuxAuthOptionCard(
            icon = MetrolistIconsBrand.Spotify,
            title = "Import a playlist from Spotify",
            subtitle = "Bring your playlists over in seconds",
            emphasized = false,
            enabled = enabled,
            onClick = onImportSpotify,
        )
        // 3. Import a playlist from Apple Music
        AuxAuthOptionCard(
            icon = MetrolistIconsBrand.AppleMusic,
            title = "Import a playlist from Apple Music",
            subtitle = "Pull tracks from your Apple library",
            emphasized = false,
            enabled = enabled,
            onClick = onImportAppleMusic,
        )
        // 4. Continue as Guest
        AuxAuthOptionCard(
            icon = MetrolistIcons.Outlined.Person,
            title = "Continue as Guest",
            subtitle = "No account needed — just hit play",
            emphasized = false,
            enabled = enabled,
            tintIcon = true,
            onClick = onContinueAsGuest,
        )

        if (onRestoreBackup != null) {
            TextButton(
                onClick = onRestoreBackup,
                enabled = enabled,
                modifier = Modifier.padding(top = 6.dp),
                shapes = ButtonDefaults.shapes(),
            ) {
                Icon(MetrolistIcons.Outlined.SettingsBackupRestore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Already have an Aux backup? Restore it")
            }
        }
    }
}

@Composable
private fun AuxAuthOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    emphasized: Boolean,
    enabled: Boolean,
    tintIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val bg =
        if (emphasized) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val stroke =
        if (emphasized) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, stroke, RoundedCornerShape(16.dp))
                .clickable(enabled = enabled, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (tintIcon) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                modifier = Modifier.size(26.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PrivacyLink() {
    val uriHandler = LocalUriHandler.current
    val privacyUrl = "https://github.com/carbonthecoder/MetroRoom#readme"
    var openFailed by remember { mutableStateOf(false) }
    Column {
        TextButton(
            onClick = { openFailed = runCatching { uriHandler.openUri(privacyUrl) }.isFailure },
            shapes = ButtonDefaults.shapes(),
        ) {
            Text(
                text = "source & privacy (no weird stuff)",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
        }
        if (openFailed) {
            Text(
                stringResource(Res.string.onboarding_privacy_open_failed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            PointerSelectionContainer { Text(privacyUrl) }
        }
    }
}

@Composable
private fun OnboardingBottomActions(
    content: OnboardingPageContent,
    preferredActionModifier: Modifier,
    modifier: Modifier,
) {
    val secondaryWeight by animateFloatAsState(
        targetValue = if (content.secondaryLabel == null) 0f else 1f,
        animationSpec = tween(260),
        label = "Onboarding primary button width",
    )
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content.onBack?.let { back ->
            IconButton(onClick = back, enabled = !content.isWorking, shapes = IconButtonDefaults.shapes()) {
                Icon(MetrolistIcons.AutoMirrored.Filled.ArrowBack, contentDescription = content.backLabel)
            }
        }
        if (content.page != OnboardingPage.WELCOME) {
            content.secondaryLabel?.let { secondary ->
                TextButton(
                    onClick = content.onSecondary ?: {},
                    enabled = !content.isWorking,
                    modifier = preferredActionModifier.weight(secondaryWeight.coerceAtLeast(0.001f)).heightIn(min = 52.dp),
                    shapes = ButtonDefaults.shapes(),
                ) { Text(secondary) }
            } ?: run {
                if (secondaryWeight > 0f) Spacer(Modifier.weight(secondaryWeight))
            }
        }
        if (content.page != OnboardingPage.FINISH) {
            Button(
                onClick = content.onPrimary,
                enabled = !content.isWorking,
                modifier =
                    (if (content.secondaryLabel == null) preferredActionModifier else Modifier)
                        .weight(if (content.page == OnboardingPage.WELCOME) 1f else 3f - secondaryWeight)
                        .heightIn(min = if (content.page == OnboardingPage.WELCOME) 58.dp else 52.dp),
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(content.primaryLabel, fontWeight = FontWeight.SemiBold)
                if (content.page == OnboardingPage.WELCOME) {
                    Spacer(Modifier.width(8.dp))
                    Icon(MetrolistIcons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WelcomeBackdrop(
    paused: Boolean,
    onFinished: () -> Unit,
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val motionEnabled = !paused && lifecycleState == Lifecycle.State.RESUMED
    val motion = remember { Animatable(0f) }
    val morph = remember { Morph(MaterialShapes.Cookie7Sided, MaterialShapes.Cookie9Sided) }
    val path = remember { Path() }
    val outline = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    LaunchedEffect(motionEnabled, paused) {
        if (motionEnabled) {
            motion.animateTo(0f, tween((9000 * motion.value).toInt(), easing = FastOutSlowInEasing))
            motion.animateTo(1f, repeatable(2, tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
            onFinished()
        }
    }
    Canvas(Modifier.fillMaxSize().background(surface)) {
        val progress = motion.value
        val diameter = minOf(size.width * 0.95f, size.height * 0.78f)
        rotate(16f - progress * 8f, pivot = Offset(size.width * 0.85f, size.height * 0.25f)) {
            drawOval(
                outline.copy(alpha = 0.6f),
                topLeft = Offset(size.width * 0.35f, size.height * (0.08f + progress * 0.04f)),
                size = Size(size.width * 1.15f, size.height * 0.9f),
                style = Stroke(1.2.dp.toPx()),
            )
        }
        morph.toPath(progress, path)
        withTransform({
            translate(size.width * 0.88f - diameter / 2, size.height * 0.72f - diameter / 2)
            scale(diameter, diameter, pivot = Offset.Zero)
            rotate(progress * 32f, pivot = Offset(0.5f, 0.5f))
        }) {
            drawPath(path, accent.copy(alpha = 0.05f))
            drawPath(path, outline.copy(alpha = 0.45f), style = Stroke(1.2.dp.toPx() / diameter))
        }
    }
}
