package com.metrolist.desktop.ui.layouts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.desktop.state.app.DesktopNavigation
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.state.content.LibraryContentState
import com.metrolist.desktop.state.content.LibraryState
import com.metrolist.desktop.state.content.PlaylistAlbumState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.aux_icon
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.Screen
import org.jetbrains.compose.resources.painterResource

/**
 * Brand-new flat OLED Desktop shell replacing Metrolist's M3 Expressive rail.
 * Fixed 228dp #09090B left sidebar with Aux brand, primary nav, collections,
 * and live scrollable user playlists + #000000 edge-to-edge content canvas.
 */
@Composable
internal fun AuxDesktopShell(
    route: Screen,
    onLibraryReselect: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val sidebarBg = Color(0xFF09090B)
    val hairline = Color(0xFF1F1F23)
    val playlists =
        remember(LibraryContentState.libraryItems) {
            LibraryContentState.libraryItems.filterIsInstance<PlaylistItem>()
        }

    Row(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Fixed left sidebar
        Column(
            modifier = Modifier.width(228.dp).fillMaxHeight().background(sidebarBg),
        ) {
            // Brand header
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.aux_icon),
                    contentDescription = "Aux",
                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)),
                )
                Text(
                    text = "Aux",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { UiState.showSettings = true },
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Primary navigation
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SidebarNavRow(
                    label = "Listen",
                    icon = MetrolistIcons.Outlined.Home,
                    selectedIcon = MetrolistIcons.Filled.Home,
                    selected = route == Screen.Home,
                    onClick = { DesktopNavigation.navigate(Screen.Home) },
                )
                SidebarNavRow(
                    label = "Discover",
                    icon = MetrolistIcons.Outlined.Search,
                    selectedIcon = MetrolistIcons.Filled.Search,
                    selected = route == Screen.Search,
                    onClick = { DesktopNavigation.navigate(Screen.Search) },
                )
                SidebarNavRow(
                    label = "Saved",
                    icon = MetrolistIcons.Outlined.LibraryMusic,
                    selectedIcon = MetrolistIcons.Filled.LibraryMusic,
                    selected = route == Screen.Library,
                    onClick = {
                        val reselect = DesktopNavigation.navigator.state.topLevelRoute == Screen.Library
                        DesktopNavigation.navigate(Screen.Library)
                        if (reselect) onLibraryReselect()
                    },
                )
                if (Settings.shared.listenTogetherEnabled) {
                    SidebarNavRow(
                        label = "Rooms",
                        icon = MetrolistIcons.Outlined.Group,
                        selectedIcon = MetrolistIcons.Outlined.Group,
                        selected = route == Screen.ListenTogether,
                        onClick = { DesktopNavigation.navigate(Screen.ListenTogether) },
                    )
                }
            }

            HorizontalDivider(color = hairline, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))

            // Collection shortcuts
            Text(
                text = "COLLECTION",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = Color(0xFF71717A),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SidebarNavRow(
                    label = "Favorites",
                    icon = MetrolistIcons.Filled.Favorite,
                    selectedIcon = MetrolistIcons.Filled.Favorite,
                    selected = route is Screen.AutoPlaylist && route.type == "liked",
                    onClick = { LibraryState.navigateToAutoPlaylist("liked") },
                )
                SidebarNavRow(
                    label = "Offline",
                    icon = MetrolistIcons.Outlined.Download,
                    selectedIcon = MetrolistIcons.Filled.Download,
                    selected = route is Screen.AutoPlaylist && route.type == "downloaded",
                    onClick = { LibraryState.navigateToAutoPlaylist("downloaded") },
                )
                SidebarNavRow(
                    label = "Recent",
                    icon = MetrolistIcons.Outlined.MusicHistory,
                    selectedIcon = MetrolistIcons.Filled.MusicHistory,
                    selected = route == Screen.History,
                    onClick = { DesktopNavigation.navigate(Screen.History) },
                )
                SidebarNavRow(
                    label = "Insights",
                    icon = MetrolistIcons.Outlined.SsidChart,
                    selectedIcon = MetrolistIcons.Filled.SsidChart,
                    selected = route == Screen.Statistics,
                    onClick = { DesktopNavigation.navigate(Screen.Statistics) },
                )
            }

            HorizontalDivider(color = hairline, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))

            // Live Playlists list
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "PLAYLISTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF71717A),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        DesktopNavigation.navigate(Screen.Library)
                        UiState.createPlaylistRequested = true
                    },
                    modifier = Modifier.size(26.dp),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Add,
                        contentDescription = "New playlist",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                if (playlists.isEmpty()) {
                    item {
                        Text(
                            text = "No playlists yet",
                            fontSize = 12.sp,
                            color = Color(0xFF52525B),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                } else {
                    items(playlists, key = { it.id }) { playlist ->
                        val active = route is Screen.Playlist && route.id == playlist.id
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) Color(0xFF18181B) else Color.Transparent)
                                    .clickable { PlaylistAlbumState.fetchPlaylistData(playlist.id, playlist.thumbnail) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF18181B)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!playlist.thumbnail.isNullOrBlank()) {
                                    AsyncImage(
                                        url = playlist.thumbnail,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = MetrolistIcons.Outlined.LibraryMusic,
                                        contentDescription = null,
                                        tint = Color(0xFF71717A),
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            Text(
                                text = playlist.title,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                color = if (active) Color.White else Color(0xFFD4D4D8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }

        // 1dp vertical hairline separator
        Box(Modifier.width(1.dp).fillMaxHeight().background(hairline))

        // Main OLED edge-to-edge workspace
        Box(Modifier.weight(1f).fillMaxHeight().background(Color.Black)) {
            content()
        }
    }
}

@Composable
private fun SidebarNavRow(
    label: String,
    icon: ImageVector,
    selectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(if (selected) Color(0xFF18181B) else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else icon,
            contentDescription = null,
            tint = if (selected) Color.White else Color(0xFFA1A1AA),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color.White else Color(0xFFD4D4D8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
