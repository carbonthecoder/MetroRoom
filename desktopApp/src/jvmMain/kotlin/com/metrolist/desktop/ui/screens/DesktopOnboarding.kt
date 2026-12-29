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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.desktop.backup.DesktopBackupRestoreManager
import com.metrolist.desktop.utils.pickDesktopFile
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.onboarding_backup_picker_error
import com.metrolist.shared.generated.resources.onboarding_backup_picker_title
import com.metrolist.shared.generated.resources.onboarding_backup_restore_failed
import com.metrolist.shared.generated.resources.onboarding_step_of
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.onboarding.AuxEntryAuthOptions
import com.metrolist.shared.ui.onboarding.OnboardingPage
import com.metrolist.shared.ui.onboarding.OnboardingPageContent
import com.metrolist.shared.ui.onboarding.OnboardingTransition
import com.metrolist.shared.ui.onboarding.QuietNotificationList
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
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
            listOf(
                OnboardingPage.WELCOME,
                OnboardingPage.NOTIFICATIONS,
                OnboardingPage.FINISH,
            )
        }
    var pageIndex by rememberSaveable { mutableStateOf(0) }
    var isWorking by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val restorePickerTitle = stringResource(Res.string.onboarding_backup_picker_title)

    fun nextPage() {
        error = null
        if (pageIndex < pages.lastIndex) {
            pageIndex++
        } else {
            onComplete(false, DesktopOnboardingEntry.GUEST)
        }
    }

    fun restoreBackup() {
        if (isWorking) return
        isWorking = true
        scope.launch {
            try {
                error = null
                val selected =
                    runCatching { pickDesktopFile(restorePickerTitle, listOf("zip", "backup")) }.getOrElse {
                        if (it is CancellationException) throw it
                        error = getString(Res.string.onboarding_backup_picker_error, it.message ?: "")
                        return@launch
                    } ?: return@launch
                withContext(Dispatchers.IO) {
                    DesktopBackupRestoreManager.stageRestoreAndRestart(selected) {
                        Settings.shared.desktopOnboardingComplete = true
                    }
                }.onFailure {
                    Settings.shared.desktopOnboardingComplete = false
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
                    OnboardingPage.WELCOME -> "Aux"
                    OnboardingPage.NOTIFICATIONS -> "Notifications"
                    OnboardingPage.FINISH -> "Get started"
                    else -> ""
                },
            description =
                when (page) {
                    OnboardingPage.WELCOME -> "Stream music without ads."
                    OnboardingPage.NOTIFICATIONS -> "Allow alerts for playback, downloads, room invites, and updates."
                    OnboardingPage.FINISH -> "Sign in, import your playlists, or listen as a guest."
                    else -> ""
                },
            icon = MetrolistIcons.Outlined.MusicNote,
            step = index + 1,
            stepCount = pages.size,
            primaryLabel =
                when (page) {
                    OnboardingPage.WELCOME -> "Continue"
                    OnboardingPage.NOTIFICATIONS -> "Enable"
                    else -> "Continue"
                },
            secondaryLabel = if (page == OnboardingPage.NOTIFICATIONS) "Not now" else null,
            isWorking = isWorking,
            error = error.takeIf { index == pageIndex },
            backLabel = stringResource(Res.string.back),
            onPrimary = {
                if (page == OnboardingPage.NOTIFICATIONS) Settings.shared.updateNotifications = true
                nextPage()
            },
            onSecondary =
                if (page == OnboardingPage.NOTIFICATIONS) {
                    {
                        Settings.shared.updateNotifications = false
                        nextPage()
                    }
                } else {
                    null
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

    OnboardingTransition(content, previousContent) { page ->
        val isWelcome = page.page == OnboardingPage.WELCOME
        val stepDesc = stringResource(Res.string.onboarding_step_of, page.step, page.stepCount)
        Box(
            Modifier.fillMaxSize().background(Color.Black).padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier =
                    Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF1F1F23), RoundedCornerShape(14.dp))
                        .semantics {
                            paneTitle = page.title
                            stateDescription = stepDesc
                        },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF09090B),
            ) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!isWelcome) {
                            Image(
                                painter = painterResource(Res.drawable.aux_icon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)),
                            )
                            Text("Aux", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(page.stepCount) { idx ->
                                Box(
                                    Modifier
                                        .size(width = if (idx + 1 == page.step) 18.dp else 6.dp, height = 4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (idx + 1 <= page.step) Color.White else Color(0xFF2E2E33)),
                                )
                            }
                        }
                    }

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp)
                            .verticalScrollWithDrag(rememberScrollState())
                            .padding(horizontal = 28.dp, vertical = if (isWelcome) 48.dp else 16.dp),
                        horizontalAlignment = if (isWelcome) Alignment.CenterHorizontally else Alignment.Start,
                    ) {
                        if (isWelcome) {
                            Image(
                                painter = painterResource(Res.drawable.aux_icon),
                                contentDescription = "Aux",
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)),
                            )
                            Spacer(Modifier.height(22.dp))
                        }
                        Text(
                            text = page.title,
                            fontSize = if (isWelcome) 34.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp,
                            color = Color.White,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            text = page.description,
                            fontSize = 15.sp,
                            color = Color(0xFFA1A1AA),
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        if (page.page == OnboardingPage.NOTIFICATIONS) {
                            Spacer(Modifier.height(20.dp))
                            QuietNotificationList()
                        }
                        if (page.page == OnboardingPage.FINISH) {
                            AuxEntryAuthOptions(
                                onSignInYouTube = { onComplete(false, DesktopOnboardingEntry.YOUTUBE_LOGIN) },
                                onImportSpotify = { onComplete(false, DesktopOnboardingEntry.SPOTIFY_IMPORT) },
                                onImportAppleMusic = { onComplete(false, DesktopOnboardingEntry.APPLE_MUSIC_IMPORT) },
                                onContinueAsGuest = { onComplete(false, DesktopOnboardingEntry.GUEST) },
                                onRestoreBackup = ::restoreBackup,
                                enabled = !isWorking,
                            )
                        }
                        if (isWorking) {
                            Box(Modifier.fillMaxWidth().padding(top = 20.dp), contentAlignment = Alignment.Center) {
                                ContainedLoadingIndicator()
                            }
                        }
                        page.error?.let {
                            Text(
                                text = it,
                                color = Color(0xFFF87171),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 14.dp).semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1F1F23))
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        page.onBack?.let { back ->
                            TextButton(
                                onClick = back,
                                enabled = !page.isWorking,
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFA1A1AA)),
                            ) { Text(page.backLabel) }
                        }
                        Spacer(Modifier.weight(1f))
                        page.secondaryLabel?.let { secondary ->
                            TextButton(
                                onClick = page.onSecondary ?: {},
                                enabled = !page.isWorking,
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFA1A1AA)),
                            ) { Text(secondary) }
                        }
                        if (page.page != OnboardingPage.FINISH) {
                            Button(
                                onClick = page.onPrimary,
                                enabled = !page.isWorking,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            ) { Text(page.primaryLabel, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
        }
    }
}
