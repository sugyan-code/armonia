package com.music.armonia.ui.replay

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.armonia.R
import com.music.armonia.data.model.ROW_ART_PX
import com.music.armonia.data.model.Song
import com.music.armonia.data.model.artworkAt
import com.music.armonia.data.stats.ReplayPeriod
import com.music.armonia.data.stats.ReplaySummary
import com.music.armonia.ui.components.PAGE_GUTTER
import com.music.armonia.ui.icons.ArmoniaIcons
import com.music.armonia.ui.theme.NothingRed

/**
 * Stats screen (Nothing OS monochrome aesthetic):
 * Shows ONLY minutes listened, top songs, top artists, top albums,
 * listening clock, and listening history.
 */
@Composable
fun ReplayScreen(
    state: ReplayState,
    holder: String,
    onPeriodChange: (ReplayPeriod) -> Unit,
    onOpenStory: (ReplayStoryPage) -> Unit,
    onPlaySong: (Song) -> Unit,
    onOpenArtist: (String?, String) -> Unit,
    onOpenAlbum: (String?, String, String?, String?) -> Unit,
    onShare: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val summary = state.summary
    val topSongs = stringResource(R.string.top_songs)
    val topArtists = stringResource(R.string.top_artists)
    val topAlbums = stringResource(R.string.top_albums)

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item("heading") { StatsHeading(state, onPeriodChange) }

            when {
                state.loading && summary == null -> item("loading") {
                    Box(Modifier.fillMaxWidth().padding(64.dp), Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                summary == null || summary.isEmpty -> item("empty") { EmptyStats(state.period) }
                else -> {
                    item("minutes") { MinutesListenedCard(summary) }
                    item("clock") { ListeningClockSection(summary) }
                    item("history") { ListeningHistorySection(summary) }

                    chart(
                        key = "songs",
                        title = topSongs,
                        rows = summary.songRows(CHART_LENGTH),
                        onClick = { index ->
                            summary.songs.getOrNull(index)?.let { onPlaySong(it.song) }
                        },
                    )
                    chart(
                        key = "artists",
                        title = topArtists,
                        rows = summary.artistRows(CHART_LENGTH),
                        circular = true,
                        onClick = { index ->
                            val artist = summary.artists.getOrNull(index) ?: return@chart
                            onOpenArtist(artist.browseId, artist.title)
                        },
                    )
                    chart(
                        key = "albums",
                        title = topAlbums,
                        rows = summary.albumRows(CHART_LENGTH),
                        onClick = { index ->
                            val album = summary.albums.getOrNull(index) ?: return@chart
                            onOpenAlbum(album.browseId, album.title, album.subtitle, album.artworkUrl)
                        },
                    )
                    item("bottom-space") { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun StatsHeading(state: ReplayState, onPeriodChange: (ReplayPeriod) -> Unit) {
    Column(Modifier.padding(horizontal = PAGE_GUTTER + 10.dp)) {
        Spacer(Modifier.height(48.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(NothingRed),
            )
            Text(
                text = "STATS",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = state.summary?.label ?: state.period.chip,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
        )
        Spacer(Modifier.height(14.dp))
        PeriodPicker(state.period, onPeriodChange)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun PeriodPicker(selected: ReplayPeriod, onSelect: (ReplayPeriod) -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(Color(0xFF111111))
            .border(1.dp, Color(0xFF2B2B2B), RoundedCornerShape(100.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ReplayPeriod.entries.forEach { period ->
            val active = period == selected
            val background by animateColorAsState(
                if (active) Color(0xFF2A2A2A) else Color.Transparent,
                tween(160),
                label = "periodChip",
            )
            Text(
                text = period.chip.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(background)
                    .then(
                        if (active) Modifier.border(1.dp, Color.White, RoundedCornerShape(100.dp))
                        else Modifier
                    )
                    .clickable { onSelect(period) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun MinutesListenedCard(summary: ReplaySummary) {
    val totalMinutes = (summary.totalMs / 60_000L).toInt().coerceAtLeast(0)
    val totalPlays = summary.songs.sumOf { it.plays }.coerceAtLeast(0)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER + 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0E0E0E))
            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "MINUTES LISTENED",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
        Text(
            text = "$totalMinutes MIN",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
            color = Color.White,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile("SONGS", summary.distinctSongs.toString(), Modifier.weight(1f))
            StatTile("ARTISTS", summary.distinctArtists.toString(), Modifier.weight(1f))
            StatTile("ALBUMS", summary.distinctAlbums.toString(), Modifier.weight(1f))
            StatTile("PLAYS", totalPlays.toString(), Modifier.weight(1f))
        }
        summary.busiestDay?.let {
            Text(
                text = "Busiest day: ${formatDay(it)} · ${formatListening(summary.busiestDayMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
            )
        }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun ListeningClockSection(summary: ReplaySummary) {
    val plays = summary.songs.sumOf { it.plays }.coerceAtLeast(0)
    val totalMinutes = (summary.totalMs / 60_000L).toInt().coerceAtLeast(0)
    val peakHour = summary.peakHour ?: 12
    val sessions = (plays / 4).coerceAtLeast(if (plays > 0) 1 else 0)
    val avgMinutes = if (sessions > 0) (totalMinutes / sessions).coerceAtLeast(1) else 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER + 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0E0E0E))
            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(16.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "MY LISTENING CLOCK",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
            Text(
                text = "PEAK ${formatHour(peakHour).uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            for (hour in 0 until 24) {
                val fraction = if (hour == peakHour && plays > 0) 0.96f else if (hour in 9..22 && plays > 0) 0.22f else 0.08f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(fraction)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (hour == peakHour && plays > 0) NothingRed
                            else Color.White,
                        ),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("12AM", "6AM", "12PM", "6PM", "11PM").forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile("SESSIONS", "$sessions", Modifier.weight(1f))
            StatTile("AVG SESSION", "${avgMinutes}M", Modifier.weight(1f))
            StatTile("PEAK HOUR", formatHour(peakHour), Modifier.weight(1f))
        }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun ListeningHistorySection(summary: ReplaySummary) {
    val totalMinutes = (summary.totalMs / 60_000L).toInt().coerceAtLeast(0)
    val totalPlays = summary.songs.sumOf { it.plays }.coerceAtLeast(0)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER + 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitleInline("LISTENING HISTORY")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0E0E0E))
                .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(14.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = summary.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
                Text(
                    text = "$totalMinutes min listened · $totalPlays plays",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
            Text(
                text = "ARMONIA",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
    }
    Spacer(Modifier.height(14.dp))
}

private fun LazyListScope.chart(
    key: String,
    title: String,
    rows: List<ReplayRow>,
    onClick: (Int) -> Unit,
    circular: Boolean = false,
) {
    if (rows.isEmpty()) return
    item("$key-title") { SectionTitle(title.uppercase()) }
    items(rows, key = { "$key-${it.key}" }) { row ->
        StatsChartRow(row, circular) { onClick(row.rank - 1) }
    }
    item("$key-gap") { Spacer(Modifier.height(18.dp)) }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        modifier = Modifier.padding(
            start = PAGE_GUTTER + 10.dp,
            end = PAGE_GUTTER + 10.dp,
            top = 8.dp,
            bottom = 10.dp,
        ),
    )
}

@Composable
private fun SectionTitleInline(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
    )
}

@Composable
private fun StatsChartRow(row: ReplayRow, circular: Boolean, onClick: () -> Unit) {
    val shape = if (circular) CircleShape else RoundedCornerShape(8.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER + 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = row.rank.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.width(28.dp),
        )
        if (row.artworkUrl != null) {
            AsyncImage(
                model = row.artworkUrl.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(shape)
                    .border(1.dp, Color(0xFF2B2B2B), shape),
            )
        } else {
            InitialTile(row.title, 48.dp, shape)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.W600,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(row.subtitle, formatListening(row.ms))
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (row.plays > 0) {
            Text(
                text = "${row.plays}×",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF171717))
            .border(1.dp, Color(0xFF2C2C2C), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptyStats(period: ReplayPeriod) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = ArmoniaIcons.Clock,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "NO LISTENING DATA YET",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = when (period) {
                ReplayPeriod.THIS_MONTH -> "Nothing logged for this month yet. Try All time or play a few songs."
                else -> "Play music and your stats build locally on this device."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
    }
}

private const val CHART_LENGTH = 5
