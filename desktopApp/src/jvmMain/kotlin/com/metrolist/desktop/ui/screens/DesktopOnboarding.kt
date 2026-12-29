@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.desktop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.metrolist.desktop.backup.DesktopBackupRestoreManager
import com.metrolist.desktop.state.DesktopLocaleManager
import com.metrolist.desktop.state.appLanguageChoices
import com.metrolist.desktop.utils.pickDesktopFile
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.onboarding_backup_picker_error
import com.metrolist.shared.generated.resources.onboarding_backup_picker_title
import com.metrolist.shared.generated.resources.onboarding_backup_restore_failed
import com.metrolist.shared.generated.resources.onboarding_step_of
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.GroupedListItem
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.onboarding.AuxEntryAuthOptions
import com.metrolist.shared.ui.onboarding.AuxLookAndVibePanel
import com.metrolist.shared.ui.onboarding.OnboardingPage
import com.metrolist.shared.ui.onboarding.OnboardingPageContent
import com.metrolist.shared.ui.onboarding.OnboardingPreferences
import com.metrolist.shared.ui.onboarding.OnboardingTransition
import com.metrolist.shared.ui.settings.SettingsHostChoice
import com.metrolist.shared.ui.settings.SettingsPageId
import com.metrolist.shared.ui.settings.SettingsPlatform
import com.metrolist.shared.ui.settings.SharedSettingsHost
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import com.metrolist.shared.utils.isCrashReportingAvailable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class DesktopOnboardingEntry {
    GUEST,
    YOUTUBE_LOGIN,
    SPOTIFY_IMPORT,
    APPLE_MUSIC_IMPORT,
}

@Composable
fun DesktopOnboarding(onComplete: (sendCrashReports: Boolean, entry: DesktopOnboardingEntry) -> Unit) {
    val pages =
        remember {
            buildList {
                add(OnboardingPage.WELCOME)
                add(OnboardingPage.NOTIFICATIONS)
                add(OnboardingPage.LOOK_AND_VIBE)
                add(OnboardingPage.PLAYBACK)
                add(OnboardingPage.LANGUAGE_LYRICS)
                if (isCrashReportingAvailable()) add(OnboardingPage.CRASH_REPORTS)
                add(OnboardingPage.FINISH)
            }
        }
    val languages = appLanguageChoices()
    var pageIndex by rememberSaveable { mutableStateOf(0) }
    var sendCrashReports by rememberSaveable { mutableStateOf(false) }
    var isWorking by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val restorePickerTitle = stringResource(Res.string.onboarding_backup_picker_title)

    fun nextPage() {
        error = null
        if (pageIndex < pages.lastIndex) {
            pageIndex++
        } else {
            onComplete(sendCrashReports, DesktopOnboardingEntry.GUEST)
        }
    }

    fun restoreBackup() {
        if (isWorking) return
        isWorking = true
        scope.launch {
            try {
                error = null
                val selected =
                    runCatching {
                        pickDesktopFile(restorePickerTitle, listOf("zip", "backup"))
                    }.getOrElse {
                        if (it is CancellationException) throw it
                        error = getString(Res.string.onboarding_backup_picker_error, it.message ?: "")
                        return@launch
                    } ?: return@launch

                withContext(Dispatchers.IO) {
                    DesktopBackupRestoreManager.stageRestoreAndRestart(selected) {
                        Settings.shared.desktopOnboardingComplete = true
                        if (isCrashReportingAvailable()) {
                            Settings.shared.desktopPendingOnboardingSentryConsent = sendCrashReports.toString()
                        }
                    }
                }.onFailure {
                    Settings.shared.desktopOnboardingComplete = false
                    Settings.shared.desktopPendingOnboardingSentryConsent = ""
                    error = getString(Res.string.onboarding_backup_restore_failed, it.message ?: "")
                }
            } finally {
                isWorking = false
            }
        }
    }

    @Composable
    fun pageContent(index: Int): OnboardingPageContent {
        val page = pages[index]
        return OnboardingPageContent(
            page = page,
            title =
                when (page) {
                    OnboardingPage.WELCOME -> "Okay, let's plug in."
                    OnboardingPage.NOTIFICATIONS -> "Desktop pings & updates"
                    OnboardingPage.LOOK_AND_VIBE -> "Pick your vibe"
                    OnboardingPage.PLAYBACK -> "How should it sound?"
                    OnboardingPage.LANGUAGE_LYRICS -> "Words & regions"
                    OnboardingPage.CRASH_REPORTS -> "Send crash dumps?"
                    OnboardingPage.FINISH -> "Pick your doorway"
                    else -> error("Unsupported desktop onboarding page")
                },
            description =
                when (page) {
                    OnboardingPage.WELCOME -> "A music player that doesn't hold your queue hostage or charge you rent. YouTube streams, local files, live rooms with the squad — zero fluff."
                    OnboardingPage.NOTIFICATIONS -> "Let Aux nudge you when tracks change, downloads wrap up, or a fresh build lands on GitHub."
                    OnboardingPage.LOOK_AND_VIBE -> "Simple Music UI keeps it clean. Flip accent themes whenever you get bored, no judgment."
                    OnboardingPage.PLAYBACK -> "Dial in a few quick playback habits before the first track hits."
                    OnboardingPage.LANGUAGE_LYRICS -> "Language, lyrics translation, and romanization."
                    OnboardingPage.CRASH_REPORTS -> "Strictly opt-in. Just stack traces so bugs die faster — never your listening history."
                    OnboardingPage.FINISH -> "Sign in, bring your playlists over, or just jump straight in as a guest."
                    else -> ""
                },
            icon =
                when (page) {
                    OnboardingPage.WELCOME -> MetrolistIcons.Outlined.MusicNote
                    OnboardingPage.NOTIFICATIONS -> MetrolistIcons.Outlined.NotificationsNone
                    OnboardingPage.LOOK_AND_VIBE -> MetrolistIcons.Outlined.Palette
                    OnboardingPage.PLAYBACK -> MetrolistIcons.Outlined.PlayArrow
                    OnboardingPage.LANGUAGE_LYRICS -> MetrolistIcons.Outlined.Language
                    OnboardingPage.CRASH_REPORTS -> MetrolistIcons.Outlined.Security
                    OnboardingPage.FINISH -> MetrolistIcons.Filled.Check
                    else -> MetrolistIcons.Outlined.MusicNote
                },
            step = index + 1,
            stepCount = pages.size,
            primaryLabel =
                when (page) {
                    OnboardingPage.WELCOME -> "Let's go"
                    OnboardingPage.NOTIFICATIONS -> "Enable notifications"
                    OnboardingPage.CRASH_REPORTS -> "Sure, send them"
                    else -> stringResource(Res.string.continue_action)
                },
            secondaryLabel =
                when (page) {
                    OnboardingPage.NOTIFICATIONS -> "Skip"
                    OnboardingPage.CRASH_REPORTS -> "Nope"
                    else -> null
                },
            isWorking = isWorking,
            error = error.takeIf { index == pageIndex },
            backLabel = stringResource(Res.string.back),
            onPrimary = {
                when (page) {
                    OnboardingPage.NOTIFICATIONS -> Settings.shared.updateNotifications = true
                    OnboardingPage.CRASH_REPORTS -> sendCrashReports = true
                    else -> Unit
                }
                nextPage()
            },
            onSecondary =
                when (page) {
                    OnboardingPage.NOTIFICATIONS -> {
                        {
                            Settings.shared.updateNotifications = false
                            nextPage()
                        }
                    }

                    OnboardingPage.CRASH_REPORTS -> {
                        {
                            sendCrashReports = false
                            nextPage()
                        }
                    }

                    else -> null
                },
            onBack =
                if (index > 0) {
                    {
                        error = null
                        pageIndex--
                    }
                } else {
                    null
                },
        )
    }
    val content = pageContent(pageIndex)
    val previousContent = if (pageIndex > 0) pageContent(pageIndex - 1) else null

    DesktopOnboardingCard(content, previousContent) { targetPage ->
        when (targetPage) {
            OnboardingPage.NOTIFICATIONS -> DesktopNotificationDetails()
            OnboardingPage.LOOK_AND_VIBE -> AuxLookAndVibePanel()
            OnboardingPage.LANGUAGE_LYRICS, OnboardingPage.PLAYBACK -> {
                OnboardingPreferences(
                    page = targetPage,
                    host =
                        SharedSettingsHost(
                            platform = SettingsPlatform.DESKTOP,
                            onClose = {},
                            availablePages = setOf(SettingsPageId.LYRICS_AI_TRANSLATION, SettingsPageId.LYRICS_ROMANIZATION),
                            hostChoices = mapOf(SettingsHostChoice.APP_LANGUAGE to languages),
                            onHostChoiceSelected = { _, selected ->
                                Settings.shared.appLanguage = selected
                                DesktopLocaleManager.apply(selected)
                            },
                        ),
                )
            }

            OnboardingPage.CRASH_REPORTS -> SentryDetails()
            OnboardingPage.FINISH -> {
                AuxEntryAuthOptions(
                    onSignInYouTube = { onComplete(sendCrashReports, DesktopOnboardingEntry.YOUTUBE_LOGIN) },
                    onImportSpotify = { onComplete(sendCrashReports, DesktopOnboardingEntry.SPOTIFY_IMPORT) },
                    onImportAppleMusic = { onComplete(sendCrashReports, DesktopOnboardingEntry.APPLE_MUSIC_IMPORT) },
                    onContinueAsGuest = { onComplete(sendCrashReports, DesktopOnboardingEntry.GUEST) },
                    onRestoreBackup = ::restoreBackup,
                    enabled = !isWorking,
                )
            }

            else -> Unit
        }
        if (isWorking) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                ContainedLoadingIndicator()
            }
        }
    }
}

@Composable
private fun DesktopOnboardingCard(
    content: OnboardingPageContent,
    previousContent: OnboardingPageContent?,
    featureContent: @Composable (OnboardingPage) -> Unit,
) {
    OnboardingTransition(content, previousContent) { page ->
        DesktopOnboardingPage(page, featureContent)
    }
}

@Composable
private fun DesktopOnboardingPage(
    content: OnboardingPageContent,
    featureContent: @Composable (OnboardingPage) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val stepDescription = stringResource(Res.string.onboarding_step_of, content.step, content.stepCount)
    val progress = (content.step.toFloat() / content.stepCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isWelcome = content.page == OnboardingPage.WELCOME

    Box(
        Modifier.fillMaxSize().background(colors.background).padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier =
                Modifier
                    .widthIn(max = 780.dp)
                    .heightIn(max = 650.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(20.dp))
                    .semantics {
                        paneTitle = content.title
                        stateDescription = stepDescription
                    },
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceContainerLow,
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.aux_icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)),
                    )
                    Text(
                        text = "aux",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${content.step}/${content.stepCount}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                    color = colors.primary,
                    trackColor = colors.outlineVariant.copy(alpha = 0.5f),
                )
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxWidth().verticalScrollWithDrag(rememberScrollState()).padding(horizontal = 36.dp, vertical = 30.dp)) {
                        if (isWelcome) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(28.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(116.dp)
                                            .clip(RoundedCornerShape(28.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(colors.primary.copy(alpha = 0.18f), colors.secondary.copy(alpha = 0.14f)),
                                                ),
                                            ).border(1.dp, colors.primary.copy(alpha = 0.3f), RoundedCornerShape(28.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(Res.drawable.aux_icon),
                                        contentDescription = "Aux",
                                        modifier = Modifier.size(88.dp).clip(RoundedCornerShape(22.dp)),
                                    )
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = colors.surfaceContainerHigh) {
                                        Text(
                                            text = "// desktop build",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = colors.primary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                    Text(
                                        content.title,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.6).sp,
                                        modifier = Modifier.semantics { heading() },
                                    )
                                    Text(
                                        content.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(26.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("no ads", "live rooms + voting", "8D / crossfeed / EQ", "spotify + apple import").forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = colors.surfaceContainer,
                                        modifier = Modifier.border(1.dp, colors.outlineVariant, RoundedCornerShape(50)),
                                    ) {
                                        Text(
                                            tag,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = colors.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.primaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(content.icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                                    }
                                }
                                Column {
                                    Text(
                                        content.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.semantics { heading() },
                                    )
                                    Text(
                                        content.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        featureContent(content.page)
                        content.error?.let {
                            Text(
                                it,
                                color = colors.error,
                                modifier = Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isWelcome || content.page == OnboardingPage.CRASH_REPORTS) {
                        val uriHandler = LocalUriHandler.current
                        TextButton(
                            onClick = { val _ = runCatching { uriHandler.openUri("https://github.com/carbonthecoder/MetroRoom#readme") } },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text("source & privacy", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    content.onBack?.let { back ->
                        TextButton(
                            onClick = back,
                            enabled = !content.isWorking,
                            shapes = ButtonDefaults.shapes(),
                        ) { Text(content.backLabel) }
                    }
                    content.secondaryLabel?.let { secondary ->
                        OutlinedButton(
                            onClick = content.onSecondary ?: {},
                            enabled = !content.isWorking,
                            shapes = ButtonDefaults.shapes(),
                        ) { Text(secondary) }
                    }
                    if (content.page != OnboardingPage.FINISH) {
                        Button(
                            onClick = content.onPrimary,
                            enabled = !content.isWorking,
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(content.primaryLabel, fontWeight = FontWeight.SemiBold)
                            if (isWelcome) {
                                Spacer(Modifier.width(6.dp))
                                Icon(MetrolistIcons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopNotificationDetails() {
    val details =
        listOf(
            MetrolistIcons.Outlined.PlayArrow to "Now-playing & track change notifications",
            MetrolistIcons.Outlined.Download to "Offline download status",
            MetrolistIcons.Outlined.Group to "Live Rooms invites & chat pings",
            MetrolistIcons.Outlined.Refresh to "Release banner when a new Aux build drops",
        )
    Column(Modifier.fillMaxWidth().padding(top = 20.dp)) {
        details.forEachIndexed { index, (icon, label) ->
            GroupedListItem(index = index, count = details.size) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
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

@Composable
private fun SentryDetails() {
    val details =
        listOf(
            MetrolistIcons.Outlined.Tune to "Opt-in only. Flip it off anytime.",
            MetrolistIcons.Outlined.Info to "Stack traces so crashes actually get fixed.",
            MetrolistIcons.Rounded.Lock to "No listening history, no accounts, no ads.",
        )
    Column(Modifier.fillMaxWidth().padding(top = 20.dp)) {
        details.forEachIndexed { index, (icon, label) ->
            GroupedListItem(index = index, count = details.size) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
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
