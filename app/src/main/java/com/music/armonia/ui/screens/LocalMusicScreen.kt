package com.music.armonia.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import com.music.armonia.ui.components.ExplicitBadge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.armonia.R
import com.music.armonia.data.model.ROW_ART_PX
import com.music.armonia.data.model.Song
import com.music.armonia.download.DownloadMetadataEdits
import com.music.armonia.data.model.artworkAt
import com.music.armonia.data.model.durationMillis
import com.music.armonia.download.DownloadedCollection
import com.music.armonia.ui.components.CoverPlaceholder
import com.music.armonia.ui.components.PAGE_GUTTER
import com.music.armonia.ui.components.ROW_DIVIDER_INSET
import com.music.armonia.ui.components.songListSkeleton
import com.music.armonia.ui.components.UserAvatar
import com.music.armonia.ui.haptics.Haptic
import com.music.armonia.ui.haptics.rememberHaptics
import java.io.File
import java.util.Locale
import kotlinx.coroutines.launch

private const val TAB_SONGS = 0
private const val TAB_ARTISTS = 1
private const val TAB_ALBUMS = 2
private const val TAB_FOLDERS = 3

private enum class LocalSortOption(val label: String) {
    ALPHABETICAL_AZ("Alphabetical (A to Z)"),
    ALPHABETICAL_ZA("Alphabetical (Z to A)"),
    DATE_ADDED("Date added (newest first)"),
    DATE_MODIFIED("Date modified (newest first)"),
}

private class AlbumEntry(
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val playlist: Boolean,
    val songs: List<Song>,
    val asked: Boolean,
    val key: String,
)

private data class LocalFolder(
    val name: String,
    val parentLocation: String,
    val songs: List<Song>,
    val coverArt: String? = null,
)

private data class LocalPlaylistEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val songs: List<Song>,
)

/**
 * Calculates audio codec and bitrate badge string for a song (e.g., "OPUS · 218 kbps", "MP3 · 320 kbps").
 */
private fun Song.audioFormatBadge(): String? {
    val path = localPath ?: localUri
    val ext = path?.substringAfterLast('.', "")?.lowercase(Locale.ROOT)
    val codec = when (ext) {
        "opus", "webm" -> "OPUS"
        "m4a", "aac" -> "AAC"
        "mp3" -> "MP3"
        "flac" -> "FLAC"
        "wav" -> "WAV"
        "ogg" -> "OGG"
        else -> null
    } ?: return null

    val bitrate = runCatching {
        if (!localPath.isNullOrBlank()) {
            val file = File(localPath)
            if (file.exists() && file.length() > 0) {
                val durSec = durationMillis() / 1000L
                if (durSec > 0) {
                    val kbps = ((file.length() * 8L) / durSec / 1000L).toInt()
                    if (kbps in 32..1500) "$kbps kbps" else null
                } else null
            } else null
        } else null
    }.getOrNull()

    return if (bitrate != null) "$codec · $bitrate" else codec
}

private fun albumEntries(
    songs: List<Song>,
    collections: List<DownloadedCollection>,
): List<AlbumEntry> {
    val asked = collections.map { collection ->
        AlbumEntry(
            title = collection.title,
            artist = collection.subtitle.ifBlank {
                collection.songs.firstOrNull()?.artist.orEmpty()
            },
            thumbnailUrl = collection.thumbnailUrl,
            playlist = collection.playlist,
            songs = collection.songs,
            asked = true,
            key = "asked:${collection.id}",
        )
    }
    val claimed = asked.mapTo(HashSet()) { it.title.lowercase(Locale.ROOT) }
    val derived = songs
        .groupBy { it.albumName }
        .mapNotNull { (name, group) ->
            if (name == null || name.lowercase(Locale.ROOT) in claimed) return@mapNotNull null
            AlbumEntry(
                title = name,
                artist = group.firstOrNull()?.artist.orEmpty(),
                thumbnailUrl = group.firstNotNullOfOrNull { it.thumbnailUrl },
                playlist = false,
                songs = group,
                asked = false,
                key = "derived:$name",
            )
        }
    return asked + derived
}

/**
 * Redesigned Downloads and Local Music folder view in modern Armonia design:
 * - Floating top action capsule (Search, Sort dropdown, Profile avatar)
 * - 240dp sleeve hero cover with download or folder icon
 * - Stats (Track count · min duration)
 * - [ Play ] and [ Shuffle ] capsule action buttons
 * - Pill tabs:
 *     - Downloads: Songs, Artists, Albums
 *     - Local Music: Songs, Artists, Albums, Playlists, Folders
 * - Inline Drill-down with smooth back navigation
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LocalMusicScreen(
    title: String = "Downloads",
    songs: List<Song>,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onShuffle: (List<Song>) -> Unit,
    contentPadding: PaddingValues,
    emptyMessage: String? = null,
    isLoading: Boolean = false,
    onBatchEdit: suspend (List<Song>, DownloadMetadataEdits) -> Unit = { _, _ -> },
    onBatchMove: suspend (List<Song>, Map<String, String>) -> Unit = { _, _ -> },
    onBatchDelete: suspend (List<Song>) -> Unit = {},
    onCollectionLongPress: ((String, List<Song>) -> Unit)? = null,
    collections: List<DownloadedCollection> = emptyList(),
    onExplore: (() -> Unit)? = null,
    onImport: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val isDownloads = title.equals("Downloads", ignoreCase = true)

    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedSongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var optimisticSongs by remember { mutableStateOf<List<Song>?>(null) }
    var batchActionsOpen by remember { mutableStateOf(false) }
    var editDialogOpen by remember { mutableStateOf(false) }
    var moveDialogOpen by remember { mutableStateOf(false) }
    var deleteDialogOpen by remember { mutableStateOf(false) }
    var batchWorking by remember { mutableStateOf(false) }
    var batchWorkingCount by remember { mutableIntStateOf(0) }
    var batchWorkingLabel by remember { mutableStateOf("") }
    var moveFolder by remember { mutableStateOf("") }
    var editTitle by remember { mutableStateOf("") }
    var editArtist by remember { mutableStateOf("") }
    var editAlbum by remember { mutableStateOf("") }
    var editGenre by remember { mutableStateOf("") }
    var editArtworkUrl by remember { mutableStateOf("") }

    val visibleSongs = optimisticSongs ?: songs
    LaunchedEffect(songs) {
        optimisticSongs = null
        selectedSongIds = selectedSongIds.intersect(songs.mapTo(mutableSetOf()) { it.videoId })
        if (selectedSongIds.isEmpty()) selectionMode = false
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(TAB_SONGS) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var sortOption by rememberSaveable { mutableStateOf(LocalSortOption.DATE_ADDED) }
    var isGridView by rememberSaveable { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(isDownloads, selectedTab) {
        if (!isDownloads || (selectedTab != TAB_SONGS && selectedTab != TAB_ALBUMS)) {
            selectedSongIds = emptySet()
            selectionMode = false
        }
    }

    // Drill-down state for artist / album / playlist / folder
    var drillDownLabel by remember { mutableStateOf<String?>(null) }
    var drillDownSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var drillDownArt by remember { mutableStateOf<String?>(null) }
    var drillDownIsArtist by remember { mutableStateOf(false) }

    val inDrillDown = drillDownLabel != null
    val leaveDrillDown = {
        drillDownLabel = null
        drillDownSongs = emptyList()
        drillDownArt = null
    }

    BackHandler(enabled = inDrillDown) { leaveDrillDown() }
    BackHandler(enabled = searchOpen && !inDrillDown) {
        searchOpen = false
        searchQuery = ""
    }
    BackHandler(enabled = !inDrillDown && !searchOpen && onBack != null) {
        onBack?.invoke()
    }

    // Sort songs
    val sortedSongs = remember(visibleSongs, sortOption) {
        when (sortOption) {
            LocalSortOption.ALPHABETICAL_AZ -> visibleSongs.sortedBy { it.title.lowercase(Locale.ROOT) }
            LocalSortOption.ALPHABETICAL_ZA -> visibleSongs.sortedByDescending { it.title.lowercase(Locale.ROOT) }
            LocalSortOption.DATE_ADDED -> visibleSongs
            LocalSortOption.DATE_MODIFIED -> visibleSongs.reversed()
        }
    }

    // Filtered songs
    val filteredSongs = remember(sortedSongs, searchQuery) {
        if (searchQuery.isBlank()) sortedSongs
        else sortedSongs.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                (it.albumName?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    // Artists grouping
    val artists = remember(sortedSongs, searchQuery, sortOption) {
        val grouped = sortedSongs.groupBy { it.artist.trim().ifBlank { "Unknown Artist" } }.entries
        val filtered = if (searchQuery.isBlank()) grouped else grouped.filter { it.key.contains(searchQuery, ignoreCase = true) }
        when (sortOption) {
            LocalSortOption.ALPHABETICAL_AZ -> filtered.sortedBy { it.key.lowercase(Locale.ROOT) }
            LocalSortOption.ALPHABETICAL_ZA -> filtered.sortedByDescending { it.key.lowercase(Locale.ROOT) }
            else -> filtered.toList()
        }
    }

    // Albums grouping
    val albums = remember(sortedSongs, collections, searchQuery, sortOption) {
        val albumList = albumEntries(sortedSongs, collections)
        val filtered = if (searchQuery.isBlank()) albumList
        else albumList.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
        }
        when (sortOption) {
            LocalSortOption.ALPHABETICAL_AZ -> filtered.sortedBy { it.title.lowercase(Locale.ROOT) }
            LocalSortOption.ALPHABETICAL_ZA -> filtered.sortedByDescending { it.title.lowercase(Locale.ROOT) }
            else -> filtered
        }
    }

    val selectedSongs = remember(visibleSongs, selectedSongIds) {
        visibleSongs.filter { it.videoId in selectedSongIds }
    }
    val selectableSongs = remember(selectedTab, filteredSongs, albums) {
        if (selectedTab == TAB_ALBUMS) albums.flatMap { it.songs }.distinctBy { it.videoId }
        else filteredSongs
    }
    val selectableIds = remember(selectableSongs) { selectableSongs.mapTo(mutableSetOf()) { it.videoId } }

    fun toggleSongSelection(song: Song) {
        if (!isDownloads) {
            onSongLongPress(song)
            return
        }
        selectionMode = true
        selectedSongIds = if (song.videoId in selectedSongIds) {
            selectedSongIds - song.videoId
        } else {
            selectedSongIds + song.videoId
        }
    }

    fun toggleAlbumSelection(albumSongs: List<Song>) {
        if (!isDownloads) return
        val ids = albumSongs.mapTo(mutableSetOf()) { it.videoId }
        selectionMode = true
        selectedSongIds = if (ids.isNotEmpty() && selectedSongIds.containsAll(ids)) {
            selectedSongIds - ids
        } else {
            selectedSongIds + ids
        }
    }

    // Playlists grouping
    val playlists = remember(collections, searchQuery, sortOption) {
        val entries = collections.filter { it.playlist }.map { col ->
            LocalPlaylistEntry(
                id = col.id,
                title = col.title,
                subtitle = col.subtitle.ifBlank { "${col.songs.size} songs" },
                thumbnailUrl = col.thumbnailUrl ?: col.songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl,
                songs = col.songs,
            )
        }
        val filtered = if (searchQuery.isBlank()) entries
        else entries.filter { it.title.contains(searchQuery, ignoreCase = true) }
        when (sortOption) {
            LocalSortOption.ALPHABETICAL_AZ -> filtered.sortedBy { it.title.lowercase(Locale.ROOT) }
            LocalSortOption.ALPHABETICAL_ZA -> filtered.sortedByDescending { it.title.lowercase(Locale.ROOT) }
            else -> filtered
        }
    }

    // Folders grouping (only for Local Music)
    val folders = remember(sortedSongs, searchQuery, sortOption) {
        val grouped = sortedSongs.groupBy { song ->
            val path = song.localPath
            if (!path.isNullOrBlank()) {
                val file = File(path)
                val parentName = file.parentFile?.name ?: "Music"
                val grandParentName = file.parentFile?.parentFile?.name ?: "Storage"
                parentName to grandParentName
            } else {
                "armonia" to "Music"
            }
        }
        val folderList = grouped.map { (names, folderSongs) ->
            val (name, parentLoc) = names
            LocalFolder(
                name = name,
                parentLocation = parentLoc,
                songs = folderSongs,
                coverArt = folderSongs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl,
            )
        }
        val filtered = if (searchQuery.isBlank()) folderList
        else folderList.filter {
            it.name.contains(searchQuery, ignoreCase = true) || it.parentLocation.contains(searchQuery, ignoreCase = true)
        }
        when (sortOption) {
            LocalSortOption.ALPHABETICAL_AZ -> filtered.sortedBy { it.name.lowercase(Locale.ROOT) }
            LocalSortOption.ALPHABETICAL_ZA -> filtered.sortedByDescending { it.name.lowercase(Locale.ROOT) }
            else -> filtered
        }
    }

    // Duration calculation
    val totalDurationMs = remember(visibleSongs) { visibleSongs.sumOf { it.durationMillis() } }
    val totalDurationMinutes = remember(totalDurationMs) { (totalDurationMs / 60000L).coerceAtLeast(1L) }

    // Tabs list
    val tabTitles = remember(isDownloads) {
        if (isDownloads) listOf("Songs", "Artists", "Albums")
        else listOf("Songs", "Artists", "Albums", "Folders")
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0F0F12))) {
        if (inDrillDown) {
            // Drill Down View
            DrillDownView(
                label = drillDownLabel.orEmpty(),
                artworkUrl = drillDownArt,
                isArtist = drillDownIsArtist,
                songs = drillDownSongs,
                onSongClick = onSongClick,
                onSongLongPress = onSongLongPress,
                onSongSwipe = onSongSwipe,
                onShuffle = onShuffle,
                onBack = leaveDrillDown,
                contentPadding = contentPadding,
            )
        } else {
            // Unified LazyColumn with Sticky Header effect
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = maxOf(contentPadding.calculateTopPadding(), 96.dp) + 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
            ) {
                // Hero Header Item
                item(key = "hero_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PAGE_GUTTER),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(18.dp))

                        // 240dp Cover Artwork Sleeve
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF222328))
                                .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CoverPlaceholder(
                                icon = if (isDownloads) Icons.Rounded.FileDownload else Icons.Rounded.Folder,
                                base = Color(0xFF222328),
                                tint = Color(0xFF8E8E95),
                                iconFraction = 0.36f,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        // Title
                        Text(
                            text = if (isDownloads) "Downloads" else "Local Music",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(4.dp))

                        // Subtitle
                        Text(
                            text = if (isDownloads) "Downloaded songs" else "Audio files on device",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF9E9EA5),
                                fontSize = 13.5.sp,
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )

                        Spacer(Modifier.height(4.dp))

                        // Stats: "1 Track · 2 min" / "6 Tracks · 24 min"
                        Text(
                            text = if (isLoading && songs.isEmpty()) {
                                if (isDownloads) "Loading downloads..." else "Loading audio files..."
                            } else "${songs.size} ${if (songs.size == 1) "Track" else "Tracks"} · $totalDurationMinutes min",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color(0xFF8E8E95),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(18.dp))

                        // Action Buttons: [ ▶ Play ] [ 🔀 Shuffle ]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Play Pill (Solid white)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .clickable {
                                        if (!selectionMode && filteredSongs.isNotEmpty()) {
                                            haptics.play(Haptic.Resume)
                                            onSongClick(filteredSongs, 0)
                                        }
                                    },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Play",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    ),
                                    color = Color.Black,
                                )
                            }

                            // Shuffle Pill (Dark translucent)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF222328))
                                    .border(1.dp, Color(0xFF32333A), RoundedCornerShape(50))
                                    .clickable {
                                        if (!selectionMode && filteredSongs.isNotEmpty()) {
                                            haptics.play(Haptic.Resume)
                                            onShuffle(filteredSongs)
                                        }
                                    },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Shuffle",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Segmented Pill Tabs: [ Songs | Artists | Albums ] (+ [ Playlists | Folders ] for Local)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1B1B20))
                                .border(1.dp, Color(0xFF2A2B32), RoundedCornerShape(50))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            tabTitles.forEachIndexed { index, tabTitle ->
                                val isSelected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isSelected) Color(0xFF55555C) else Color.Transparent)
                                        .clickable {
                                            if (selectedTab != index) {
                                                haptics.play(Haptic.Select)
                                                selectedTab = index
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = tabTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = if (tabTitles.size > 3) 12.sp else 13.5.sp,
                                        ),
                                        color = if (isSelected) Color.White else Color(0xFF9E9EA5),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                    }
                }

                // Tab Content Rendering
                when (selectedTab) {
                    TAB_SONGS -> {
                        if (filteredSongs.isEmpty() && isLoading) {
                            songListSkeleton(count = 7, keyPrefix = "downloads:loading")
                        } else if (filteredSongs.isEmpty()) {
                            item(key = "songs_empty") {
                                EmptyState(
                                    message = if (searchQuery.isNotBlank()) "No songs match \"$searchQuery\""
                                    else emptyMessage ?: "No songs found on device.",
                                )
                            }
                        } else if (isGridView) {
                            val chunked = filteredSongs.chunked(2)
                            itemsIndexed(
                                items = chunked,
                                key = { index, _ -> "song_grid_row_$index" },
                                contentType = { _, _ -> "song_grid_row" },
                            ) { _, rowSongs ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = PAGE_GUTTER, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowSongs.forEach { song ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            LocalSongGridCard(
                                                song = song,
                                                selected = song.videoId in selectedSongIds,
                                                selectionMode = selectionMode && isDownloads,
                                                onClick = {
                                                    if (selectionMode && isDownloads) {
                                                        toggleSongSelection(song)
                                                    } else {
                                                        val idx = filteredSongs.indexOf(song).coerceAtLeast(0)
                                                        onSongClick(filteredSongs, idx)
                                                    }
                                                },
                                                onLongPress = { toggleSongSelection(song) },
                                            )
                                        }
                                    }
                                    if (rowSongs.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = filteredSongs,
                                key = { _, song -> song.videoId },
                                contentType = { _, _ -> "song" },
                            ) { index, song ->
                                LocalSongRow(
                                    song = song,
                                    selected = song.videoId in selectedSongIds,
                                    selectionMode = selectionMode && isDownloads,
                                    onClick = {
                                        if (selectionMode && isDownloads) toggleSongSelection(song)
                                        else onSongClick(filteredSongs, index)
                                    },
                                    onLongPress = { toggleSongSelection(song) },
                                    onOptions = { onSongLongPress(song) },
                                )
                                if (index < filteredSongs.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                                        thickness = 0.5.dp,
                                        color = Color(0xFF222328),
                                    )
                                }
                            }
                        }
                    }

                    TAB_ARTISTS -> {
                        if (artists.isEmpty() && isLoading) {
                            songListSkeleton(count = 7, keyPrefix = "downloads:loading")
                        } else if (artists.isEmpty()) {
                            item(key = "artists_empty") {
                                EmptyState(
                                    message = if (searchQuery.isNotBlank()) "No artists match \"$searchQuery\""
                                    else "No artists found.",
                                )
                            }
                        } else if (isGridView) {
                            val chunked = artists.chunked(2)
                            itemsIndexed(
                                items = chunked,
                                key = { index, _ -> "artist_grid_row_$index" },
                                contentType = { _, _ -> "artist_grid_row" },
                            ) { _, rowArtists ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = PAGE_GUTTER, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowArtists.forEach { (artist, artistSongs) ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            LocalArtistGridCard(
                                                name = artist,
                                                songs = artistSongs,
                                                onClick = {
                                                    drillDownLabel = artist
                                                    drillDownSongs = artistSongs
                                                    drillDownArt = artistSongs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
                                                    drillDownIsArtist = true
                                                },
                                            )
                                        }
                                    }
                                    if (rowArtists.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(artists, key = { it.key }, contentType = { "artist" }) { (artist, artistSongs) ->
                                LocalArtistRow(
                                    name = artist,
                                    songs = artistSongs,
                                    onClick = {
                                        drillDownLabel = artist
                                        drillDownSongs = artistSongs
                                        drillDownArt = artistSongs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
                                        drillDownIsArtist = true
                                    },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                                    thickness = 0.5.dp,
                                    color = Color(0xFF222328),
                                )
                            }
                        }
                    }

                    TAB_ALBUMS -> {
                        if (albums.isEmpty() && isLoading) {
                            songListSkeleton(count = 7, keyPrefix = "downloads:loading")
                        } else if (albums.isEmpty()) {
                            item(key = "albums_empty") {
                                EmptyState(
                                    message = if (searchQuery.isNotBlank()) "No albums match \"$searchQuery\""
                                    else "No albums found.",
                                )
                            }
                        } else {
                            // 2-column grid of Album Cards
                            val chunked = albums.chunked(2)
                            itemsIndexed(
                                items = chunked,
                                key = { index, _ -> "album_grid_row_$index" },
                                contentType = { _, _ -> "album_grid_row" },
                            ) { _, rowAlbums ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = PAGE_GUTTER, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowAlbums.forEach { album ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            LocalAlbumGridCard(
                                                title = album.title,
                                                artist = album.artist,
                                                songs = album.songs,
                                                artworkUrl = album.thumbnailUrl,
                                                selectedCount = album.songs.count { it.videoId in selectedSongIds },
                                                selectionMode = selectionMode && isDownloads,
                                                onClick = {
                                                    if (selectionMode && isDownloads) {
                                                        toggleAlbumSelection(album.songs)
                                                    } else {
                                                        drillDownLabel = album.title
                                                        drillDownSongs = album.songs
                                                        drillDownArt = album.thumbnailUrl ?: album.songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
                                                        drillDownIsArtist = false
                                                    }
                                                },
                                                onLongPress = { toggleAlbumSelection(album.songs) },
                                            )
                                        }
                                    }
                                    if (rowAlbums.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    TAB_FOLDERS -> {
                        if (folders.isEmpty() && isLoading) {
                            songListSkeleton(count = 7, keyPrefix = "downloads:loading")
                        } else if (folders.isEmpty()) {
                            item(key = "folders_empty") {
                                EmptyState(
                                    message = if (searchQuery.isNotBlank()) "No audio folders match \"$searchQuery\""
                                    else "No audio folders found on device.",
                                )
                            }
                        } else {
                            // 2-column grid of Folder Cards
                            val chunked = folders.chunked(2)
                            itemsIndexed(
                                items = chunked,
                                key = { index, _ -> "folder_grid_row_$index" },
                                contentType = { _, _ -> "folder_grid_row" },
                            ) { _, rowFolders ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = PAGE_GUTTER, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowFolders.forEach { folder ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            LocalFolderGridCard(
                                                folder = folder,
                                                onClick = {
                                                    drillDownLabel = folder.name
                                                    drillDownSongs = folder.songs
                                                    drillDownArt = folder.coverArt
                                                    drillDownIsArtist = false
                                                },
                                            )
                                        }
                                    }
                                    if (rowFolders.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Bar: Back Circle on left, Capsule (Search, Sort, Profile) on right
        if (searchOpen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = PAGE_GUTTER, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Back circular button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E1F24).copy(alpha = 0.95f))
                        .border(1.dp, Color(0xFF2E2F35), CircleShape)
                        .clickable {
                            searchOpen = false
                            searchQuery = ""
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Close search",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Full search bar capsule
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1E1F24).copy(alpha = 0.95f))
                        .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color(0xFF9E9EA5),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontSize = 14.5.sp,
                        ),
                        cursorBrush = SolidColor(Color.White),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (isDownloads) "Search downloads…" else "Search local music…",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFF6E6E75),
                                        fontSize = 14.5.sp,
                                    ),
                                )
                            }
                            innerTextField()
                        },
                    )
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = Color(0xFF9E9EA5),
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .clickable { searchQuery = "" },
                        )
                    }
                }

                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            searchOpen = false
                            searchQuery = ""
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = PAGE_GUTTER, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Back Button (Circle)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF222328).copy(alpha = 0.95f))
                        .border(1.dp, Color(0xFF2E2F35), CircleShape)
                        .clickable {
                            if (inDrillDown) leaveDrillDown()
                            else onBack?.invoke()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Capsule: [ Search | Sort | Profile ]
                Box {
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF222328).copy(alpha = 0.95f))
                            .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Search icon
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable {
                                    haptics.play(Haptic.Select)
                                    searchOpen = true
                                },
                        )

                        // Sort / View mode icon
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "View and sort options",
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable {
                                    haptics.play(Haptic.Select)
                                    sortMenuOpen = true
                                },
                        )

                        if (isDownloads && !inDrillDown) {
                            Text(
                                text = if (selectionMode) "Done" else "Select",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    if (selectionMode) {
                                        selectionMode = false
                                        selectedSongIds = emptySet()
                                    } else {
                                        selectionMode = true
                                    }
                                },
                            )
                        }

                        // Profile avatar
                        UserAvatar(
                            size = 32.dp,
                            borderWidth = 1.5.dp,
                            borderColor = Color.White.copy(alpha = 0.35f),
                            onClick = onProfileClick,
                        )
                    }

                    // Sort & View Dropdown Menu
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                        offset = DpOffset(x = 0.dp, y = 10.dp),
                        shape = RoundedCornerShape(18.dp),
                        containerColor = Color(0xFF1E1F24),
                        border = BorderStroke(1.dp, Color(0xFF2E2F35)),
                        shadowElevation = 8.dp,
                        tonalElevation = 0.dp,
                    ) {
                        Spacer(Modifier.height(4.dp))
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isGridView) "Switch to list view" else "Switch to grid view",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            onClick = {
                                isGridView = !isGridView
                                sortMenuOpen = false
                                haptics.play(Haptic.Select)
                            },
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFF2E2F35),
                        )

                        LocalSortOption.entries.forEach { option ->
                            val isSelected = option == sortOption
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = Color.White,
                                    )
                                },
                                trailingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    sortOption = option
                                    sortMenuOpen = false
                                    haptics.play(Haptic.Select)
                                },
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        fun startBatchWork(label: String, tracks: List<Song>, operation: suspend () -> Unit) {
            if (batchWorking || tracks.isEmpty()) return
            batchWorking = true
            batchWorkingCount = tracks.size
            batchWorkingLabel = label
            batchActionsOpen = false
            scope.launch {
                val succeeded = runCatching { operation() }.isSuccess
                if (!succeeded) optimisticSongs = null
                batchWorking = false
                batchWorkingLabel = ""
                selectedSongIds = emptySet()
                selectionMode = false
            }
        }

        AnimatedVisibility(
            visible = isDownloads && (selectionMode || batchWorking),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = PAGE_GUTTER)
                .padding(bottom = contentPadding.calculateBottomPadding() + 10.dp),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xF01D1E23))
                    .border(1.dp, Color(0xFF3A3B42), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (batchWorking) "$batchWorkingLabel $batchWorkingCount tracks…" else "${selectedSongs.size} selected",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                    )
                    if (!batchWorking) {
                        Text(
                            text = "Select all in this view",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9E9EA5),
                            maxLines = 1,
                        )
                    }
                }
                if (!batchWorking) {
                    TextButton(onClick = { selectedSongIds = selectedSongIds + selectableIds }) {
                        Text("All")
                    }
                    TextButton(onClick = { selectedSongIds = emptySet() }) {
                        Text("Deselect")
                    }
                    Box {
                        IconButton(
                            enabled = selectedSongs.isNotEmpty(),
                            onClick = { batchActionsOpen = true },
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Batch actions", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = batchActionsOpen,
                            onDismissRequest = { batchActionsOpen = false },
                            containerColor = Color(0xFF1E1F24),
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit metadata", color = Color.White) },
                                onClick = {
                                    editTitle = ""
                                    editArtist = ""
                                    editAlbum = ""
                                    editGenre = ""
                                    editArtworkUrl = ""
                                    editDialogOpen = true
                                    batchActionsOpen = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Move to folder…", color = Color.White) },
                                onClick = {
                                    moveFolder = ""
                                    moveDialogOpen = true
                                    batchActionsOpen = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Organize by album", color = Color.White) },
                                onClick = {
                                    val tracks = selectedSongs
                                    val folders = tracks.associate { it.videoId to it.albumName.orEmpty().ifBlank { "Unsorted" } }
                                    startBatchWork("Organizing", tracks) { onBatchMove(tracks, folders) }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete selected", color = Color(0xFFFF7777)) },
                                onClick = {
                                    deleteDialogOpen = true
                                    batchActionsOpen = false
                                },
                            )
                        }
                    }
                }
            }
        }

        if (editDialogOpen) {
            AlertDialog(
                onDismissRequest = { editDialogOpen = false },
                title = { Text("Edit ${selectedSongs.size} tracks") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "Filled fields are applied to every selected track.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E9EA5),
                        )
                        OutlinedTextField(editTitle, { editTitle = it }, label = { Text("Title") }, singleLine = true)
                        OutlinedTextField(editArtist, { editArtist = it }, label = { Text("Artist") }, singleLine = true)
                        OutlinedTextField(editAlbum, { editAlbum = it }, label = { Text("Album") }, singleLine = true)
                        OutlinedTextField(editGenre, { editGenre = it }, label = { Text("Tags / genre") }, singleLine = true)
                        OutlinedTextField(editArtworkUrl, { editArtworkUrl = it }, label = { Text("Artwork URL") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val tracks = selectedSongs
                        val edit = DownloadMetadataEdits(
                            title = editTitle.trim().takeIf { it.isNotEmpty() },
                            artist = editArtist.trim().takeIf { it.isNotEmpty() },
                            album = editAlbum.trim().takeIf { it.isNotEmpty() },
                            genre = editGenre.trim().takeIf { it.isNotEmpty() },
                            artworkUrl = editArtworkUrl.trim().takeIf { it.isNotEmpty() },
                        )
                        editDialogOpen = false
                        if (edit.title != null || edit.artist != null || edit.album != null || edit.genre != null || edit.artworkUrl != null) {
                            val ids = tracks.mapTo(mutableSetOf()) { it.videoId }
                            optimisticSongs = visibleSongs.map { song ->
                                if (song.videoId !in ids) song else song.copy(
                                    title = edit.title ?: song.title,
                                    artist = edit.artist ?: song.artist,
                                    albumName = edit.album ?: song.albumName,
                                    genre = edit.genre ?: song.genre,
                                    thumbnailUrl = edit.artworkUrl ?: song.thumbnailUrl,
                                )
                            }
                            startBatchWork("Updating", tracks) { onBatchEdit(tracks, edit) }
                        }
                    }) { Text("Apply") }
                },
                dismissButton = { TextButton(onClick = { editDialogOpen = false }) { Text("Cancel") } },
                containerColor = Color(0xFF202126),
            )
        }

        if (moveDialogOpen) {
            AlertDialog(
                onDismissRequest = { moveDialogOpen = false },
                title = { Text("Move ${selectedSongs.size} tracks") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Move into a folder under Music/armonia. Leave blank to move to the root folder.", color = Color(0xFF9E9EA5))
                        OutlinedTextField(moveFolder, { moveFolder = it }, label = { Text("Folder name") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val tracks = selectedSongs
                        val folder = moveFolder.trim()
                        moveDialogOpen = false
                        startBatchWork("Moving", tracks) {
                            onBatchMove(tracks, tracks.associate { it.videoId to folder })
                        }
                    }) { Text("Move") }
                },
                dismissButton = { TextButton(onClick = { moveDialogOpen = false }) { Text("Cancel") } },
                containerColor = Color(0xFF202126),
            )
        }

        if (deleteDialogOpen) {
            AlertDialog(
                onDismissRequest = { deleteDialogOpen = false },
                title = { Text("Delete selected downloads?") },
                text = { Text("This removes ${selectedSongs.size} audio files from this device.") },
                confirmButton = {
                    TextButton(onClick = {
                        val tracks = selectedSongs
                        val ids = tracks.mapTo(mutableSetOf()) { it.videoId }
                        optimisticSongs = visibleSongs.filterNot { it.videoId in ids }
                        deleteDialogOpen = false
                        startBatchWork("Deleting", tracks) { onBatchDelete(tracks) }
                    }) { Text("Delete", color = Color(0xFFFF7777)) }
                },
                dismissButton = { TextButton(onClick = { deleteDialogOpen = false }) { Text("Cancel") } },
                containerColor = Color(0xFF202126),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMPONENT CARDS & ROWS
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalSongRow(
    song: Song,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onOptions: () -> Unit,
) {
    val subtitleInfo = remember(song.artist, song.localPath, song.localUri) {
        val formatBadge = song.audioFormatBadge()
        if (formatBadge != null) {
            "${song.artist} · $formatBadge"
        } else {
            song.artist
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFF25262C) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Thumbnail
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF222328)),
        ) {
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (selectionMode) SelectionMark(selected, Modifier.align(Alignment.TopEnd).padding(3.dp))
        }

        Spacer(Modifier.width(14.dp))

        // Title and Subtitle (Artist · Codec · Bitrate)
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (song.isExplicit) {
                    ExplicitBadge()
                }
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitleInfo,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                ),
                color = Color(0xFF9E9EA5),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Duration text
        song.durationText?.let {
            Spacer(Modifier.width(8.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                ),
                color = Color(0xFF8E8E95),
            )
        }

        Spacer(Modifier.width(6.dp))

        // 3-dots More options
        IconButton(
            onClick = onOptions,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Options",
                tint = Color(0xFF9E9EA5),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalSongGridCard(
    song: Song,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFF25262C) else Color(0xFF18181C))
            .border(if (selected) 1.5.dp else 0.5.dp, if (selected) MaterialTheme.colorScheme.primary else Color(0xFF26262C), RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Play circle badge overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp),
                )
            }
            song.durationText?.let { duration ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = duration,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                        ),
                    )
                }
            }
            if (selectionMode) SelectionMark(selected, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = song.artist,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = Color(0xFF9E9EA5),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SelectionMark(selected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.62f))
            .border(1.dp, Color.White.copy(alpha = if (selected) 0.2f else 0.85f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
    }
}

@Composable
private fun LocalArtistRow(
    name: String,
    songs: List<Song>,
    onClick: () -> Unit,
) {
    val avatarUrl = remember(songs) { songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFF222328))
                .border(1.dp, Color(0xFF2E2F35), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color(0xFF8E8E95),
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${songs.size} ${if (songs.size == 1) "song" else "songs"}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                ),
                color = Color(0xFF9E9EA5),
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF6E6E75),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun LocalArtistGridCard(
    name: String,
    songs: List<Song>,
    onClick: () -> Unit,
) {
    val avatarUrl = remember(songs) { songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Clean Circular Avatar (Armonia Artists Grid)
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(Color(0xFF222328))
                .border(1.dp, Color(0xFF2E2F35), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color(0xFF8E8E95),
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${songs.size} ${if (songs.size == 1) "song" else "songs"}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = Color(0xFF9E9EA5),
            ),
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalAlbumGridCard(
    title: String,
    artist: String,
    songs: List<Song>,
    artworkUrl: String?,
    selectedCount: Int,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val art = remember(artworkUrl, songs) {
        artworkUrl ?: songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selectedCount > 0) Color(0xFF25262C) else Color.Transparent)
            .border(
                if (selectedCount > 0) 1.dp else 0.dp,
                if (selectedCount > 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                RoundedCornerShape(14.dp),
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF222328))
                .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (!art.isNullOrBlank()) {
                AsyncImage(
                    model = art.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                )
            } else {
                CoverPlaceholder(
                    icon = Icons.Rounded.Album,
                    base = Color(0xFF222328),
                    tint = Color(0xFF8E8E95),
                    iconFraction = 0.36f,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (selectionMode) {
                SelectionMark(
                    selected = selectedCount == songs.size && songs.isNotEmpty(),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                )
                if (selectedCount in 1 until songs.size) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("–", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (artist.isNotBlank() && artist != title) artist else "${songs.size} ${if (songs.size == 1) "track" else "tracks"}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = Color(0xFF9E9EA5),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LocalPlaylistGridCard(
    title: String,
    subtitle: String,
    songs: List<Song>,
    artworkUrl: String?,
    onClick: () -> Unit,
) {
    val art = remember(artworkUrl, songs) {
        artworkUrl ?: songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF222328))
                .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (!art.isNullOrBlank()) {
                AsyncImage(
                    model = art.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                )
            } else {
                CoverPlaceholder(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    base = Color(0xFF222328),
                    tint = Color(0xFF8E8E95),
                    iconFraction = 0.36f,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = Color(0xFF9E9EA5),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LocalFolderGridCard(
    folder: LocalFolder,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        // Folder Artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF222328))
                .border(1.dp, Color(0xFF2E2F35), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (!folder.coverArt.isNullOrBlank()) {
                AsyncImage(
                    model = folder.coverArt.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                )
            } else {
                CoverPlaceholder(
                    icon = Icons.Rounded.Folder,
                    base = Color(0xFF222328),
                    tint = Color(0xFF8E8E95),
                    iconFraction = 0.36f,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${folder.parentLocation} · ${folder.songs.size} ${if (folder.songs.size == 1) "song" else "songs"}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = Color(0xFF9E9EA5),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DrillDownView(
    label: String,
    artworkUrl: String?,
    isArtist: Boolean,
    songs: List<Song>,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    val haptics = rememberHaptics()
    val shape = if (isArtist) CircleShape else RoundedCornerShape(14.dp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = maxOf(contentPadding.calculateTopPadding(), 96.dp) + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(18.dp))
                // Header Artwork
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(shape)
                        .background(Color(0xFF222328))
                        .border(1.dp, Color(0xFF2E2F35), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = artworkUrl.artworkAt(ROW_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(shape),
                        )
                    } else {
                        Icon(
                            imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.Album,
                            contentDescription = null,
                            tint = Color(0xFF8E8E95),
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "${songs.size} ${if (songs.size == 1) "track" else "tracks"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9E9EA5),
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))

                // Play / Shuffle pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .clickable {
                                if (songs.isNotEmpty()) {
                                    haptics.play(Haptic.Resume)
                                    onSongClick(songs, 0)
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF222328))
                            .border(1.dp, Color(0xFF32333A), RoundedCornerShape(50))
                            .clickable {
                                if (songs.isNotEmpty()) {
                                    haptics.play(Haptic.Resume)
                                    onShuffle(songs)
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(14.dp))
            }
        }

        itemsIndexed(
            items = songs,
            key = { index, s -> "${s.videoId}_$index" },
            contentType = { _, _ -> "song" },
        ) { index, song ->
            LocalSongRow(
                song = song,
                selected = false,
                selectionMode = false,
                onClick = { onSongClick(songs, index) },
                onLongPress = { onSongLongPress(song) },
                onOptions = { onSongLongPress(song) },
            )
            if (index < songs.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                    thickness = 0.5.dp,
                    color = Color(0xFF222328),
                )
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 54.dp, horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF7E7E85),
                fontSize = 14.sp,
            ),
            textAlign = TextAlign.Center,
        )
    }
}
