@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.desktop.state.app.DesktopNavigation
import com.metrolist.desktop.state.content.ArtistState
import com.metrolist.desktop.state.content.BrowseState
import com.metrolist.desktop.state.content.HomeState
import com.metrolist.desktop.state.content.LibraryState
import com.metrolist.desktop.state.content.PlaylistAlbumState
import com.metrolist.desktop.state.content.PodcastState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.desktop.ui.components.AlbumContextMenu
import com.metrolist.desktop.ui.components.ArtistContextMenu
import com.metrolist.desktop.ui.components.EpisodeContextMenu
import com.metrolist.desktop.ui.components.PlaylistContextMenu
import com.metrolist.desktop.ui.components.PodcastContextMenu
import com.metrolist.desktop.ui.components.RetryableError
import com.metrolist.desktop.ui.components.SongContextMenu
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.home_load_failed
import com.metrolist.shared.generated.resources.pin_to_speed_dial
import com.metrolist.shared.generated.resources.refetch
import com.metrolist.shared.generated.resources.refetch_desc
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.unpin_from_speed_dial
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.BuiltinPlaylist
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.ui.components.ChipShelf
import com.metrolist.shared.ui.components.DesktopHorizontalScrollControls
import com.metrolist.shared.ui.components.HomeLoadingPlaceholder
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.localizedYouTubeRequestError
import com.metrolist.shared.ui.menu.MediaContextMenu
import com.metrolist.shared.ui.menu.contextMenuAnchor
import com.metrolist.shared.ui.menu.rememberCursorContextMenuState
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.Screen
import com.metrolist.shared.ui.screens.HomeContent
import com.metrolist.shared.ui.screens.forOfflineMode
import com.metrolist.shared.ui.screens.homeContentText
import com.metrolist.shared.ui.screens.offlineHomeEmptyText
import com.metrolist.shared.ui.screens.pageKey
import com.metrolist.shared.ui.screens.toHomeSection
import com.metrolist.shared.ui.theme.MdSpacing
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen() {
    val uiState = HomeState.uiState.forOfflineMode()
    val networkState by PlaybackNetworkStateStore.state.collectAsState()
    val listState = rememberLazyListState()
    val contextMenu = rememberCursorContextMenuState()
    var selectedMenuItem by remember { mutableStateOf<YTItem?>(null) }
    var showSurpriseMenu by remember { mutableStateOf(false) }

    fun dismissContextMenu() {
        contextMenu.dismiss()
    }

    if (uiState.showLoadingPlaceholder) {
        HomeLoadingPlaceholder(Modifier.fillMaxSize().padding(top = MdSpacing.sm))
        return
    }

    val homeError = uiState.error?.localizedYouTubeRequestError(Res.string.home_load_failed)
    if (homeError != null && uiState.hasNoHomeContent()) {
        RetryableError(homeError, HomeState::refresh)
        return
    }

    Box(
        Modifier
            .fillMaxSize()
            .contextMenuAnchor(contextMenu),
    ) {
        HomeContent(
            uiState = uiState,
            text = homeContentText(),
            onItemClick = ::openHomeItem,
            onLocalShelfClick = { shelf ->
                DesktopNavigation.navigate(Screen.HomeSection(shelf.pageKey, shelf.title, shelf.toHomeSection()))
            },
            onItemLongClick = { item ->
                if (item !is BrowseItem) {
                    selectedMenuItem = item
                    showSurpriseMenu = false
                    contextMenu.open()
                }
            },
            onShuffleSongs = { songs -> PlayerState.shuffleQueue(songs) },
            onPlaySongs = { songs -> songs.firstOrNull()?.let { PlayerState.playTrack(it, songs) } },
            onSpeedDialItemSecondaryClick = { item ->
                if (item !is BrowseItem) {
                    selectedMenuItem = item
                    showSurpriseMenu = false
                    contextMenu.open()
                }
            },
            onShowSurpriseMenu = {
                selectedMenuItem = null
                showSurpriseMenu = true
                contextMenu.open()
            },
            onShowSurpriseSecondaryMenu = {
                selectedMenuItem = null
                showSurpriseMenu = true
                contextMenu.open()
            },
            onLoadMore = HomeState::loadMoreSections,
            shelves = if (uiState.isContentLoading) emptyList() else null,
            onArtistClick = ArtistState::fetchArtistData,
            currentSongId = remember { derivedStateOf { PlayerState.currentTrack?.id } },
            isPlaying = remember { derivedStateOf { PlayerState.isPlaying } },
            listState = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = MdSpacing.sm, bottom = 32.dp),
            header = { horizontalShelves ->
                // Desktop-native hero dashboard (Android Home stays untouched).
                item(key = "aux_desktop_hero") {
                    val featuredSong =
                        PlayerState.currentTrack
                            ?: uiState.speedDialItems.firstOrNull { it is SongItem } as? SongItem
                            ?: uiState.sections.asSequence().flatMap { it.items.asSequence() }.firstOrNull { it is SongItem } as? SongItem
                    val quickShufflePool =
                        remember(uiState.speedDialItems, uiState.sections) {
                            (uiState.speedDialItems.filterIsInstance<SongItem>() +
                                uiState.sections.flatMap { it.items.filterIsInstance<SongItem>() })
                                .distinctBy { it.id }
                                .take(40)
                        }
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        AuxDesktopHomeDashboard(
                            featuredSong = featuredSong,
                            isPlaying = PlayerState.isPlaying && PlayerState.currentTrack?.id == featuredSong?.id,
                            onPlayFeatured = { song ->
                                if (PlayerState.currentTrack?.id == song.id) {
                                    PlayerState.togglePlay()
                                } else {
                                    PlayerState.playTrack(song)
                                }
                            },
                            onShuffleAll = {
                                if (quickShufflePool.isNotEmpty()) PlayerState.shuffleQueue(quickShufflePool)
                            },
                            onOpenLiked = { LibraryState.navigateToAutoPlaylist("liked") },
                            onOpenDownloads = { LibraryState.navigateToAutoPlaylist("downloaded") },
                            onOpenLibrary = { DesktopNavigation.navigate(Screen.Library) },
                            onOpenLiveRooms = { DesktopNavigation.navigate(Screen.ListenTogether) },
                            showLiveRooms = Settings.shared.listenTogetherEnabled,
                            modifier = Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
                if (uiState.chips.isNotEmpty()) {
                    item(key = "chips") {
                        val scrollState = rememberScrollState()
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) {
                                DesktopHorizontalScrollControls(scrollState) {
                                    ChipShelf(
                                        options = uiState.chips,
                                        selectedOption = uiState.selectedChip,
                                        onSelectionChange = HomeState::toggleChip,
                                        label = { it.title },
                                        scrollState = scrollState,
                                    )
                                }
                            }
                        }
                    }
                }
                if (uiState.isContentLoading) {
                    item(key = "home_loading") {
                        HomeLoadingPlaceholder(Modifier.fillMaxWidth().height(600.dp), horizontalShelves)
                    }
                } else if (!networkState.connected && uiState.hasNoHomeContent()) {
                    item(key = "home_offline") {
                        Text(offlineHomeEmptyText(), modifier = Modifier.padding(32.dp))
                    }
                } else if (homeError != null && uiState.showLoadError) {
                    item(key = "home_error") {
                        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(homeError)
                            TextButton(onClick = HomeState::refresh, shapes = ButtonDefaults.shapes()) {
                                Text(homeContentText().tryAgain)
                            }
                        }
                    }
                }
            },
        )

        selectedMenuItem?.let { item ->
            when (item) {
                is SongItem -> {
                    SongContextMenu(
                        song = item,
                        expanded = contextMenu.expanded,
                        offset = contextMenu.offset,
                        additionalActions =
                            listOf(
                                PlayerMenuAction(
                                    MetrolistIcons.Outlined.Refresh,
                                    stringResource(Res.string.refetch),
                                    stringResource(Res.string.refetch_desc),
                                ) {
                                    HomeState.refetchSongMetadata(item)
                                    dismissContextMenu()
                                },
                            ),
                        onDismiss = ::dismissContextMenu,
                    )
                }

                is AlbumItem -> {
                    AlbumContextMenu(item, expanded = contextMenu.expanded, offset = contextMenu.offset, onDismiss = ::dismissContextMenu)
                }

                is ArtistItem -> {
                    ArtistContextMenu(item, expanded = contextMenu.expanded, offset = contextMenu.offset, onDismiss = ::dismissContextMenu)
                }

                is PlaylistItem -> {
                    PlaylistContextMenu(
                        item,
                        expanded = contextMenu.expanded,
                        offset = contextMenu.offset,
                        onDismiss = ::dismissContextMenu,
                    )
                }

                is PodcastItem -> {
                    PodcastContextMenu(item, expanded = contextMenu.expanded, offset = contextMenu.offset, onDismiss = ::dismissContextMenu)
                }

                is EpisodeItem -> {
                    EpisodeContextMenu(item, expanded = contextMenu.expanded, offset = contextMenu.offset, onDismiss = ::dismissContextMenu)
                }

                is BrowseItem -> {
                    Unit
                }
            }
        }

        if (showSurpriseMenu) {
            val isPinned = uiState.speedDialSurprisePinned
            MediaContextMenu(
                expanded = contextMenu.expanded,
                offset = contextMenu.offset,
                onDismiss = ::dismissContextMenu,
                title = stringResource(Res.string.shuffle),
                subtitle = null,
                thumbnail = null,
                fallbackIcon = MetrolistIcons.Rounded.Shuffle,
                actionGroups =
                    listOf(
                        listOf(
                            PlayerMenuAction(
                                if (isPinned) MetrolistIcons.Outlined.KeepOff else MetrolistIcons.Filled.PushPin,
                                stringResource(
                                    if (isPinned) Res.string.unpin_from_speed_dial else Res.string.pin_to_speed_dial,
                                ),
                            ) {
                                HomeState.setSpeedDialSurprisePinned(!isPinned)
                                dismissContextMenu()
                            },
                        ),
                    ),
            )
        }
    }
}

private fun openHomeItem(item: YTItem) {
    when (item) {
        is SongItem -> {
            PlayerState.playTrack(item)
        }

        is AlbumItem -> {
            PlaylistAlbumState.fetchAlbumData(item.id)
        }

        is ArtistItem -> {
            ArtistState.fetchArtistData(item)
        }

        is PlaylistItem -> {
            val builtin = BuiltinPlaylist.fromId(item.id)
            val collectionType = builtin?.collectionType
            when {
                builtin == BuiltinPlaylist.HISTORY -> DesktopNavigation.navigate(Screen.History)
                builtin == BuiltinPlaylist.NEW_EPISODES -> BrowseState.fetchBrowseData("VLRDPN", title = item.title)
                builtin == BuiltinPlaylist.SAVED_EPISODES -> BrowseState.fetchBrowseData("VLSE", title = item.title)
                collectionType != null -> LibraryState.navigateToAutoPlaylist(collectionType)
                else -> PlaylistAlbumState.fetchPlaylistData(item.id, item.thumbnail)
            }
        }

        is BrowseItem -> {
            BrowseState.fetchBrowseData(item.id, item.params, item.title)
        }

        is PodcastItem -> {
            PodcastState.fetch(item.id)
        }

        is EpisodeItem -> {
            PlayerState.playTrack(item.toSongItem())
        }
    }
}

@Composable
private fun AuxDesktopHomeDashboard(
    featuredSong: SongItem?,
    isPlaying: Boolean,
    onPlayFeatured: (SongItem) -> Unit,
    onShuffleAll: () -> Unit,
    onOpenLiked: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenLiveRooms: () -> Unit,
    showLiveRooms: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val heroCard: @Composable (Modifier) -> Unit = { cardModifier ->
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceContainer,
            modifier =
                cardModifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(20.dp)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    colors.primary.copy(alpha = 0.14f),
                                    colors.secondary.copy(alpha = 0.08f),
                                    colors.surfaceContainer,
                                ),
                            ),
                        ).padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (featuredSong?.thumbnail != null) {
                            AsyncImage(
                                url = featuredSong.thumbnail,
                                contentDescription = featuredSong.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                MetrolistIcons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isPlaying) "// now playing" else "// jump back in",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = colors.primary,
                        )
                        Text(
                            text = featuredSong?.title ?: "Ready when you are",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = featuredSong?.artists?.joinToString { it.name }?.takeIf { it.isNotBlank() }
                                ?: "Pick a track below or shuffle the feed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { if (featuredSong != null) onPlayFeatured(featuredSong) else onShuffleAll() },
                                shapes = ButtonDefaults.shapes(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Icon(
                                    if (isPlaying) MetrolistIcons.Filled.Pause else MetrolistIcons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPlaying) "Pause" else if (featuredSong != null) "Play" else "Shuffle")
                            }
                            if (featuredSong != null) {
                                FilledTonalButton(
                                    onClick = onShuffleAll,
                                    shapes = ButtonDefaults.shapes(),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Icon(MetrolistIcons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Shuffle")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val quickHub: @Composable (Modifier) -> Unit = { hubModifier ->
        Column(
            modifier = hubModifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DesktopQuickHubTile(
                    icon = MetrolistIcons.Filled.Favorite,
                    label = "Liked Songs",
                    sublabel = "Favorites",
                    onClick = onOpenLiked,
                    modifier = Modifier.weight(1f),
                )
                DesktopQuickHubTile(
                    icon = MetrolistIcons.Outlined.Download,
                    label = "Downloads",
                    sublabel = "Offline ready",
                    onClick = onOpenDownloads,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DesktopQuickHubTile(
                    icon = MetrolistIcons.Outlined.LibraryMusic,
                    label = "Playlists",
                    sublabel = "Your library",
                    onClick = onOpenLibrary,
                    modifier = Modifier.weight(1f),
                )
                DesktopQuickHubTile(
                    icon = MetrolistIcons.Outlined.Group,
                    label = if (showLiveRooms) "Live Rooms" else "History",
                    sublabel = if (showLiveRooms) "Listen & vote" else "Recently played",
                    onClick = if (showLiveRooms) onOpenLiveRooms else { { DesktopNavigation.navigate(Screen.History) } },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        if (maxWidth >= 780.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                heroCard(Modifier.weight(1.45f))
                quickHub(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                heroCard(Modifier.fillMaxWidth())
                quickHub(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DesktopQuickHubTile(
    icon: ImageVector,
    label: String,
    sublabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
        modifier =
            modifier
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, colors.outlineVariant.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.primaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
