package com.metrolist.desktop.ui.layouts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.desktop.state.app.UiState
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.utils.OsUtil

/**
 * Non-intrusive 1-click update banner for Linux AppImage and Windows portable builds.
 * Appears automatically when [UiState.availableUpdate] holds a newer Aux GitHub release.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AuxDesktopUpdateBanner(
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val release = UiState.availableUpdate
    var dismissedTag by remember { mutableStateOf<String?>(null) }
    val visible = release != null && dismissedTag != release.tagName
    val uriHandler = LocalUriHandler.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        if (release != null) {
            val directAsset =
                release.assets.firstOrNull { asset ->
                    asset.state == "uploaded" &&
                        if (OsUtil.isWindows) {
                            asset.name.endsWith(".zip", ignoreCase = true)
                        } else {
                            asset.name.endsWith(".AppImage", ignoreCase = true)
                        }
                }
            val targetUrl = directAsset?.downloadUrl ?: release.url

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .border(1.dp, colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Download,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Aux ${release.tagName} is out",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text =
                                if (directAsset != null) {
                                    "Grab ${directAsset.name} directly"
                                } else {
                                    "Open GitHub release notes & download"
                                },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = { val _ = runCatching { uriHandler.openUri(targetUrl) } },
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text("Download", fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(
                        onClick = { dismissedTag = release.tagName },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Close,
                            contentDescription = "Dismiss update banner",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
