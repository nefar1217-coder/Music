package com.example.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.music.R
import com.example.music.Song
import com.example.music.splitArtists

data class ArtistStat(
    val name: String,
    val totalTracks: Int,
    val featTracks: Int
)

/** Экран статистики: счётчики, топ исполнителей, самые заигранные и история. */
@Composable
fun StatsScreen(
    songs: List<Song>,
    favoritesCount: Int,
    playCounts: Map<Long, Int>,
    historyIds: List<Long>,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onPlaySong: (Song) -> Unit = {},
    onOpenArtist: (String) -> Unit = {}
) {
    if (songs.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.stats_empty),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val totalMs = remember(songs) { songs.sumOf { it.durationMs } }
    val unknownNames = remember { setOf("", "<unknown>", "unknown", "unknown artist") }
    val artistStats = remember(songs) {
        val artistSongsMap = mutableMapOf<String, MutableList<Song>>()
        val artistDisplayNames = mutableMapOf<String, MutableList<String>>()

        songs.forEach { song ->
            val artists = splitArtists(song.artist)
            val list = if (artists.isNotEmpty()) artists else listOf(song.artist.trim())
            list.forEach { raw ->
                val clean = raw.trim()
                val lower = clean.lowercase()
                if (clean.isNotEmpty() && lower !in unknownNames) {
                    artistSongsMap.getOrPut(lower) { mutableListOf() }.add(song)
                    artistDisplayNames.getOrPut(lower) { mutableListOf() }.add(clean)
                }
            }
        }

        artistSongsMap.map { (lowerName, matchingSongs) ->
            val bestName = artistDisplayNames[lowerName]?.groupingBy { it }?.eachCount()?.maxByOrNull { it.value }?.key ?: lowerName
            val total = matchingSongs.size
            val feats = matchingSongs.count { song ->
                splitArtists(song.artist).size > 1
            }
            ArtistStat(name = bestName, totalTracks = total, featTracks = feats)
        }
    }
    val artistCount = remember(artistStats) { artistStats.size }
    val topArtists = remember(artistStats) {
        artistStats.sortedWith(
            compareByDescending<ArtistStat> { it.totalTracks }
                .thenByDescending { it.featTracks }
                .thenBy { it.name.lowercase() }
        ).take(5)
    }
    val songsById = remember(songs) { songs.associateBy { it.id } }
    val topPlayed = remember(playCounts, songsById) {
        playCounts.toList()
            .filter { (id, _) -> songsById.containsKey(id) }
            .sortedByDescending { it.second }
            .take(5)
    }
    val recent = remember(historyIds, songsById) {
        historyIds.mapNotNull { songsById[it] }.take(5)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    value = songs.size.toString(),
                    label = stringResource(R.string.stats_tracks),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = favoritesCount.toString(),
                    label = stringResource(R.string.stats_favorites),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    value = formatTotalTime(totalMs),
                    label = stringResource(R.string.stats_total_time),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = artistCount.toString(),
                    label = stringResource(R.string.stats_artists),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (topPlayed.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.stats_most_played),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(topPlayed) { (id, count) ->
                songsById[id]?.let { song ->
                    SongCard(
                        song = song,
                        trailing = pluralStringResource(R.plurals.plays_count, count, count),
                        onClick = { onPlaySong(song) }
                    )
                }
            }
        }

        if (recent.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.stats_recent),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(recent, key = { it.id }) { song ->
                SongCard(song = song, trailing = null, onClick = { onPlaySong(song) })
            }
        }

        item {
            Text(
                text = stringResource(R.string.stats_top_artists),
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(topArtists) { stat ->
            Card(
                onClick = { onOpenArtist(stat.name) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stat.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val tracksText = pluralStringResource(R.plurals.tracks_count, stat.totalTracks, stat.totalTracks)
                    val featsText = pluralStringResource(R.plurals.feats_count, stat.featTracks, stat.featTracks)
                    Text(
                        text = "$tracksText • $featsText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 8.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

/** Карточка песни с необязательным текстом справа; тап — включить. */
@Composable
private fun SongCard(song: Song, trailing: String?, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = song.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = song.artist,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (trailing != null) {
                    Text(
                        text = trailing,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/** "3 ч 25 мин" — общее время в часах и минутах. */
private fun formatTotalTime(ms: Long): String {
    val totalMinutes = ms / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "$hours ч $minutes мин"
}
