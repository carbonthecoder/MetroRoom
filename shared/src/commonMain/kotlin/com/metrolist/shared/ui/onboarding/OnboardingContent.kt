@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import com.metrolist.shared.generated.resources.onboarding_step_of
import com.metrolist.shared.settings.AppLayout
import com.metrolist.shared.settings.MiniPlayerType
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MetrolistIconsBrand
import com.metrolist.shared.ui.navigation.PredictiveNavigationContent
import com.metrolist.shared.ui.theme.MetroRoomThemePresetStrip
import com.metrolist.shared.ui.theme.MetroRoomThemes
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
    OnboardingTransition(content, previousContent) { page ->
        OnboardingPageLayout(page, featureContent, modifier, preferredActionModifier)
    }
}

@Composable
private fun OnboardingPageLayout(
    content: OnboardingPageContent,
    featureContent: @Composable (OnboardingPage) -> Unit,
    modifier: Modifier = Modifier,
    preferredActionModifier: Modifier,
) {
    val welcome = content.page == OnboardingPage.WELCOME
    val stepDescription = stringResource(Res.string.onboarding_step_of, content.step, content.stepCount)
    val bg = Color.Black
    val fg = Color.White
    val muted = Color(0xFFA1A1AA)
    val hairline = Color(0xFF1F1F23)

    Box(
        modifier
            .fillMaxSize()
            .background(bg)
            .semantics {
                paneTitle = content.title
                stateDescription = stepDescription
            },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            val stageWidth = minOf(maxWidth, 480.dp)
            Column(Modifier.width(stageWidth).fillMaxHeight().align(Alignment.Center)) {
                // Minimal 3-dot progress header
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!welcome) {
                        Image(
                            painter = painterResource(Res.drawable.aux_icon),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)),
                        )
                        Text(
                            text = "Aux",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fg,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(content.stepCount) { idx ->
                            Box(
                                Modifier
                                    .size(width = if (idx + 1 == content.step) 18.dp else 6.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (idx + 1 <= content.step) fg else Color(0xFF2E2E33)),
                            )
                        }
                    }
                }

                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val viewportHeight = maxHeight
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScrollWithDrag(rememberScrollState())
                            .heightIn(min = viewportHeight)
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        verticalArrangement = if (welcome) Arrangement.Center else Arrangement.Top,
                    ) {
                        if (welcome) {
                            Image(
                                painter = painterResource(Res.drawable.aux_icon),
                                contentDescription = "Aux",
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)),
                            )
                            Spacer(Modifier.height(28.dp))
                        }

                        Text(
                            text = content.title,
                            fontSize = if (welcome) 36.sp else 28.sp,
                            lineHeight = if (welcome) 40.sp else 33.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.7).sp,
                            color = fg,
                            modifier = Modifier.widthIn(max = 420.dp).semantics { heading() },
                        )
                        Text(
                            text = content.description,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = muted,
                            modifier = Modifier.padding(top = 10.dp).widthIn(max = 420.dp),
                        )

                        if (content.page == OnboardingPage.NOTIFICATIONS) {
                            Spacer(Modifier.height(28.dp))
                            QuietNotificationList()
                        }

                        featureContent(content.page)

                        content.error?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                }

                // Bottom actions
                HorizontalDivider(color = hairline)
                OnboardingBottomActions(
                    content = content,
                    preferredActionModifier = preferredActionModifier,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
internal fun QuietNotificationList() {
    val rows =
        listOf(
            MetrolistIcons.Outlined.PlayArrow to "Playback controls",
            MetrolistIcons.Outlined.Download to "Offline downloads",
            MetrolistIcons.Outlined.Group to "Room invites",
            MetrolistIcons.Outlined.Refresh to "App updates",
        )
    Column(Modifier.fillMaxWidth()) {
        rows.forEachIndexed { idx, (icon, label) ->
            if (idx > 0) HorizontalDivider(color = Color(0xFF1F1F23))
            Row(
                Modifier.fillMaxWidth().padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(20.dp))
                Text(label, fontSize = 15.sp, color = Color(0xFFFAFAFA))
            }
        }
    }
}

/** Kept for compatibility with Settings / Appearance callers. */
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
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF111113),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1F1F23), RoundedCornerShape(10.dp)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Minimal Player", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Text("Blurred cover background and slim seek bar", fontSize = 13.sp, color = Color(0xFFA1A1AA))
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
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF111113),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1F1F23), RoundedCornerShape(10.dp)),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Accent", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                MetroRoomThemePresetStrip(onSelect = { preset -> settings.metroRoomThemePreset = preset.id })
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF111113),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1F1F23), RoundedCornerShape(10.dp)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Card tint", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Text("Subtle color wash on active room cards", fontSize = 13.sp, color = Color(0xFFA1A1AA))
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
 * Quiet flat entry options in exact requested order with official brand icons:
 *  1. Sign in with YouTube
 *  2. Import a playlist from Spotify
 *  3. Import a playlist from Apple Music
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
        modifier = modifier.fillMaxWidth().padding(top = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AuxAuthOptionRow(
            icon = MetrolistIconsBrand.YouTube,
            label = "Sign in with YouTube",
            primary = true,
            enabled = enabled,
            onClick = onSignInYouTube,
        )
        AuxAuthOptionRow(
            icon = MetrolistIconsBrand.Spotify,
            label = "Import a playlist from Spotify",
            primary = false,
            enabled = enabled,
            onClick = onImportSpotify,
        )
        AuxAuthOptionRow(
            icon = MetrolistIconsBrand.AppleMusic,
            label = "Import a playlist from Apple Music",
            primary = false,
            enabled = enabled,
            onClick = onImportAppleMusic,
        )
        AuxAuthOptionRow(
            icon = MetrolistIcons.Outlined.Person,
            label = "Continue as Guest",
            primary = false,
            enabled = enabled,
            tintIcon = true,
            onClick = onContinueAsGuest,
        )
        if (onRestoreBackup != null) {
            TextButton(
                onClick = onRestoreBackup,
                enabled = enabled,
                modifier = Modifier.padding(top = 8.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFA1A1AA)),
            ) {
                Text("Restore backup", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun AuxAuthOptionRow(
    icon: ImageVector,
    label: String,
    primary: Boolean,
    enabled: Boolean,
    tintIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val bg = if (primary) Color.White else Color(0xFF111113)
    val fg = if (primary) Color.Black else Color(0xFFFAFAFA)
    val border = if (primary) Color.White else Color(0xFF232327)
    val shape = RoundedCornerShape(10.dp)

    Surface(
        shape = shape,
        color = bg,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .border(1.dp, border, shape)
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
                tint = if (tintIcon) Color(0xFFA1A1AA) else Color.Unspecified,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Medium,
                color = fg,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = if (primary) Color.Black.copy(alpha = 0.65f) else Color(0xFF71717A),
                modifier = Modifier.size(18.dp),
            )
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
        animationSpec = tween(220),
        label = "OnboardingActionWeight",
    )
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        content.onBack?.let { back ->
            IconButton(onClick = back, enabled = !content.isWorking) {
                Icon(MetrolistIcons.AutoMirrored.Filled.ArrowBack, contentDescription = content.backLabel, tint = Color(0xFFA1A1AA))
            }
        }
        if (content.page != OnboardingPage.WELCOME) {
            content.secondaryLabel?.let { secondary ->
                TextButton(
                    onClick = content.onSecondary ?: {},
                    enabled = !content.isWorking,
                    modifier = preferredActionModifier.weight(secondaryWeight.coerceAtLeast(0.001f)).heightIn(min = 48.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFA1A1AA)),
                ) { Text(secondary, fontSize = 15.sp) }
            }
        }
        if (content.page != OnboardingPage.FINISH) {
            Button(
                onClick = content.onPrimary,
                enabled = !content.isWorking,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                modifier =
                    (if (content.secondaryLabel == null) preferredActionModifier else Modifier)
                        .weight(if (content.page == OnboardingPage.WELCOME) 1f else 2f)
                        .heightIn(min = 50.dp),
            ) {
                Text(content.primaryLabel, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
