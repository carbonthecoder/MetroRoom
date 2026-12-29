package com.metrolist.desktop.ui.layouts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.desktop.state.app.UiState
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.utils.OsUtil

/**
 * Quiet flat update strip for Linux AppImage and Windows portable builds.
 */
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
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF111113),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF232327), RoundedCornerShape(8.dp)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Aux ${release.tagName} is available",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFAFAFA),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { val _ = runCatching { uriHandler.openUri(targetUrl) } },
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text("Download", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(
                        onClick = { dismissedTag = release.tagName },
                        modifier = Modifier.size(26.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = Color(0xFFA1A1AA),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
