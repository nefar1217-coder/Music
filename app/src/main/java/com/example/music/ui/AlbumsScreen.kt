package com.example.music.ui

import android.content.Context
import android.net.Uri
import com.example.music.data.CoverColorSampler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import com.example.music.R
import com.example.music.Song

/**
 * Альбом или группа исполнителя.
 * [artist] — имя исполнителя (или "Различные исполнители" для альбома).
 * [albumName] — название альбома (если это релиз альбома).
 * [coverUri] — URI обложки альбома (выбирается по большинству треков или задаётся вручную).
 */
data class Album(
    val artist: String,
    val songs: List<Song>,
    val isCustom: Boolean = false,
    val coverUri: String? = null,
    val albumName: String? = null
)

/**
 * Определяет обложку альбома:
 * если у треков альбома большинство с одинаковой обложкой (или все с одной),
 * выбирается самая частая обложка среди треков на основе визуального подобия (перцептивного хэша).
 */
fun resolveAlbumCover(
    songs: List<Song>,
    customCoverUri: String? = null,
    coverHashes: Map<Long, Long>? = null
): Uri? {
    if (!customCoverUri.isNullOrBlank()) {
        return Uri.parse(customCoverUri)
    }
    if (songs.isEmpty()) return null

    class VisualGroup(val representativeSong: Song, val hashes: MutableList<Long>, val customUri: String? = null) {
        val members = mutableListOf<Song>(representativeSong)
    }

    val visualGroups = mutableListOf<VisualGroup>()
    val noArtworkSongs = mutableListOf<Song>()

    for (song in songs) {
        if (song.customCover != null) {
            val uriStr = song.customCover.toString()
            val existing = visualGroups.firstOrNull { it.customUri == uriStr }
            if (existing != null) {
                existing.members.add(song)
            } else {
                visualGroups.add(VisualGroup(song, mutableListOf(), customUri = uriStr))
            }
            continue
        }

        val hash = coverHashes?.get(song.id)

        if (hash == null || hash == 0L) {
            noArtworkSongs.add(song)
        } else {
            // Группируем схожие обложки (расстояние Хэмминга <= 14 бит)
            val matching = visualGroups.firstOrNull { g ->
                g.hashes.any { mHash -> java.lang.Long.bitCount(mHash xor hash) <= 14 }
            }
            if (matching != null) {
                matching.members.add(song)
                matching.hashes.add(hash)
            } else {
                visualGroups.add(VisualGroup(song, mutableListOf(hash)))
            }
        }
    }

    // Выбираем группу с наибольшим числом треков
    val bestVisualGroup = visualGroups.maxByOrNull { it.members.size }
    if (bestVisualGroup != null) {
        val rep = bestVisualGroup.representativeSong
        return rep.customCover ?: rep.uri
    }

    // Если ни у одного трека нет обложки
    return noArtworkSongs.firstOrNull()?.let { it.customCover ?: it.uri }
}

/**
 * Определяет артиста для альбома:
 * если все треки принадлежат одному исполнителю — выводит его, иначе [defaultMixed].
 */
fun resolveAlbumArtist(songs: List<Song>, defaultMixed: String): String {
    if (songs.isEmpty()) return defaultMixed
    val firstArtist = songs.first().artist.trim()
    val allSame = songs.all { it.artist.trim().equals(firstArtist, ignoreCase = true) }
    return if (allSame) firstArtist else defaultMixed
}

/**
 * Экран исполнителей: группирует треки по авторам.
 */
@Composable
fun ArtistsScreen(
    artists: List<Album>,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    artistSort: Int = 0,
    onArtistSortChange: (Int) -> Unit = {},
    onOpenArtist: (Album) -> Unit,
    onOpenSettings: () -> Unit,
    onShareArtist: (Album) -> Unit = {}
) {
    val allArtists = remember(artists, artistSort) {
        when (artistSort) {
            0 -> artists.sortedWith(
                compareByDescending<Album> { it.songs.size }
                    .thenBy { it.artist.lowercase() }
            )
            1 -> artists.sortedWith(
                compareBy<Album> { it.songs.size }
                    .thenBy { it.artist.lowercase() }
            )
            2 -> artists.sortedBy { it.artist.lowercase() }
            3 -> artists.sortedByDescending { it.artist.lowercase() }
            else -> artists.sortedWith(
                compareByDescending<Album> { it.songs.size }
                    .thenBy { it.artist.lowercase() }
            )
        }
    }

    var lastSort by rememberSaveable { mutableIntStateOf(artistSort) }
    LaunchedEffect(artistSort) {
        if (artistSort != lastSort) {
            lastSort = artistSort
            listState.scrollToItem(0)
        }
    }

    var query by remember { mutableStateOf("") }
    val visibleArtists = remember(query, allArtists) {
        if (query.isBlank()) {
            allArtists
        } else {
            val q = query.trim()
            allArtists.filter { artist ->
                artist.artist.contains(q, ignoreCase = true) ||
                    artist.songs.any { it.artist.contains(q, ignoreCase = true) || it.title.contains(q, ignoreCase = true) }
            }
        }
    }

    if (allArtists.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.artists_empty_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.albums_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.open_settings))
            }
        }
        return
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.artists_search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Box {
                IconButton(onClick = { sortMenuExpanded = true }) {
                    Icon(
                        Icons.AutoMirrored.Filled.Sort,
                        contentDescription = stringResource(R.string.sort)
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_tracks_desc)) },
                        leadingIcon = { if (artistSort == 0) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onArtistSortChange(0)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_tracks_asc)) },
                        leadingIcon = { if (artistSort == 1) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onArtistSortChange(1)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_name_asc)) },
                        leadingIcon = { if (artistSort == 2) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onArtistSortChange(2)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_name_desc)) },
                        leadingIcon = { if (artistSort == 3) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onArtistSortChange(3)
                            sortMenuExpanded = false
                        }
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            if (visibleArtists.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.albums_search_empty),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            itemsIndexed(
                visibleArtists,
                key = { index, artist -> "artist:" + artist.artist + "#" + index }
            ) { _, artist ->
                AlbumRow(
                    album = artist,
                    imageLoader = imageLoader,
                    onClick = { onOpenArtist(artist) },
                    onShare = { onShareArtist(artist) }
                )
            }
        }
    }
}

/**
 * Экран альбомов: релизы альбомов с возможностью редактирования названий и обложек.
 */
@Composable
fun AlbumsScreen(
    albums: List<Album>,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    albumSort: Int = 0,
    onAlbumSortChange: (Int) -> Unit = {},
    onOpenAlbum: (Album) -> Unit,
    onRenameAlbum: (Album) -> Unit = {},
    onCreateAlbum: () -> Unit = {},
    onCreateFromArchive: () -> Unit = {},
    onChangeAlbumCover: (Album) -> Unit = {},
    onDeleteAlbum: (Album) -> Unit = {},
    onShareAlbum: (Album) -> Unit = {}
) {
    val allAlbums = remember(albums, albumSort) {
        when (albumSort) {
            0 -> albums.sortedWith(
                compareByDescending<Album> { it.songs.size }
                    .thenBy { (it.albumName ?: it.artist).lowercase() }
            )
            1 -> albums.sortedWith(
                compareBy<Album> { it.songs.size }
                    .thenBy { (it.albumName ?: it.artist).lowercase() }
            )
            2 -> albums.sortedBy { (it.albumName ?: it.artist).lowercase() }
            3 -> albums.sortedByDescending { (it.albumName ?: it.artist).lowercase() }
            else -> albums.sortedWith(
                compareByDescending<Album> { it.songs.size }
                    .thenBy { (it.albumName ?: it.artist).lowercase() }
            )
        }
    }

    var lastSort by rememberSaveable { mutableIntStateOf(albumSort) }
    LaunchedEffect(albumSort) {
        if (albumSort != lastSort) {
            lastSort = albumSort
            listState.scrollToItem(0)
        }
    }

    var query by remember { mutableStateOf("") }
    val visibleAlbums = remember(query, allAlbums) {
        if (query.isBlank()) {
            allAlbums
        } else {
            val q = query.trim()
            allAlbums.filter { album ->
                (album.albumName ?: album.artist).contains(q, ignoreCase = true) ||
                    album.artist.contains(q, ignoreCase = true) ||
                    album.songs.any { it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true) }
            }
        }
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.albums_search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Box {
                IconButton(onClick = { sortMenuExpanded = true }) {
                    Icon(
                        Icons.AutoMirrored.Filled.Sort,
                        contentDescription = stringResource(R.string.sort)
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_tracks_desc)) },
                        leadingIcon = { if (albumSort == 0) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onAlbumSortChange(0)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_tracks_asc)) },
                        leadingIcon = { if (albumSort == 1) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onAlbumSortChange(1)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_name_asc)) },
                        leadingIcon = { if (albumSort == 2) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onAlbumSortChange(2)
                            sortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.album_sort_name_desc)) },
                        leadingIcon = { if (albumSort == 3) Icon(Icons.Default.Check, null) },
                        onClick = {
                            onAlbumSortChange(3)
                            sortMenuExpanded = false
                        }
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            item(key = "create") {
                Surface(
                    onClick = onCreateAlbum,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.create_album_title),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            item(key = "archive") {
                Surface(
                    onClick = onCreateFromArchive,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Archive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.create_album_from_archive),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            if (visibleAlbums.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.albums_empty_title),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            itemsIndexed(
                visibleAlbums,
                key = { index, album -> "album:" + (album.albumName ?: album.artist) + "#" + index }
            ) { _, album ->
                AlbumRow(
                    album = album,
                    imageLoader = imageLoader,
                    onClick = { onOpenAlbum(album) },
                    onRename = { onRenameAlbum(album) },
                    onChangeCover = { onChangeAlbumCover(album) },
                    onDelete = if (album.isCustom) ({ onDeleteAlbum(album) }) else null,
                    onShare = { onShareAlbum(album) }
                )
            }
        }
    }
}

@Composable
private fun AlbumRow(
    album: Album,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    onRename: (() -> Unit)? = null,
    onChangeCover: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val firstSong = album.songs.firstOrNull()
    Box {
        Surface(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val coverData: Any? = if (album.coverUri != null) {
                    Uri.parse(album.coverUri)
                } else {
                    firstSong?.customCover ?: firstSong?.uri
                }

                if (coverData != null) {
                    CoverBox(
                        seed = (album.albumName ?: album.artist).hashCode().toLong(),
                        data = coverData,
                        imageLoader = imageLoader,
                        requestSize = 128,
                        cornerRadius = 8.dp,
                        modifier = Modifier.size(52.dp)
                    )
                } else {
                    val hue = (((album.albumName ?: album.artist).hashCode() % 360) + 360) % 360
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.hsv(hue.toFloat(), 0.55f, 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f)
                ) {
                    MarqueeText(
                        text = album.albumName ?: album.artist,
                        fontWeight = FontWeight.Medium
                    )
                    val subtitle = if (album.albumName != null) {
                        "${album.artist} • ${pluralStringResource(R.plurals.tracks_count, album.songs.size, album.songs.size)}"
                    } else {
                        pluralStringResource(R.plurals.tracks_count, album.songs.size, album.songs.size)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onShare != null || onChangeCover != null || onDelete != null || onRename != null) {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.menu))
                    }
                }
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            if (onRename != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.rename_album)) },
                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                    onClick = {
                        menuExpanded = false
                        onRename()
                    }
                )
            }
            if (onChangeCover != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.change_cover)) },
                    leadingIcon = { Icon(Icons.Default.Image, null) },
                    onClick = {
                        menuExpanded = false
                        onChangeCover()
                    }
                )
            }
            if (onShare != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.share_album)) },
                    leadingIcon = { Icon(Icons.Default.Share, null) },
                    onClick = {
                        menuExpanded = false
                        onShare()
                    }
                )
            }
            if (onDelete != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.delete_album), color = Color.Red) },
                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

/** Экран деталей альбома или исполнителя. */
@Composable
fun AlbumDetailScreen(
    album: Album,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    favorites: Set<Long> = emptySet(),
    onPlay: (Song) -> Unit,
    onToggleFavorite: ((Long) -> Unit)? = null,
    onAddTracks: (() -> Unit)? = null,
    onShare: ((Song) -> Unit)? = null,
    onDelete: ((Song) -> Unit)? = null,
    onEdit: ((Song) -> Unit)? = null,
    onChangeCover: ((Song) -> Unit)? = null,
    onPlayNext: ((Song) -> Unit)? = null,
    onRenameAlbum: (() -> Unit)? = null
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize()
    ) {
        if (album.albumName != null) {
            item(key = "album_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val coverData: Any? = if (album.coverUri != null) {
                        Uri.parse(album.coverUri)
                    } else {
                        album.songs.firstOrNull()?.customCover ?: album.songs.firstOrNull()?.uri
                    }
                    if (coverData != null) {
                        CoverBox(
                            seed = album.albumName.hashCode().toLong(),
                            data = coverData,
                            imageLoader = imageLoader,
                            requestSize = 180,
                            cornerRadius = 10.dp,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                    Spacer(Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        MarqueeText(
                            text = album.albumName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        MarqueeText(
                            text = album.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = pluralStringResource(R.plurals.tracks_count, album.songs.size, album.songs.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (onRenameAlbum != null) {
                        IconButton(onClick = onRenameAlbum) {
                            Icon(Icons.Default.Edit, stringResource(R.string.rename_album))
                        }
                    }
                }
            }
        }
        if (onAddTracks != null) {
            item(key = "add_tracks") {
                Surface(onClick = onAddTracks, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.add_tracks),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        itemsIndexed(album.songs, key = { _, song -> song.id }) { _, song ->
            SimpleSongRow(
                song = song,
                imageLoader = imageLoader,
                onClick = { onPlay(song) },
                isFavorite = song.id in favorites,
                onToggleFavorite = onToggleFavorite?.let { toggle -> { toggle(song.id) } },
                onShare = onShare?.let { share -> { share(song) } },
                onDelete = onDelete?.let { delete -> { delete(song) } },
                onEdit = onEdit?.let { edit -> { edit(song) } },
                onChangeCover = onChangeCover?.let { cover -> { cover(song) } },
                onPlayNext = onPlayNext?.let { playNext -> { playNext(song) } }
            )
        }
    }
}

/** Простая строка песни с полным меню: один тап — играть, долгий — меню. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SimpleSongRow(
    song: Song,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onChangeCover: (() -> Unit)? = null,
    onPlayNext: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val hasMenu = onPlayNext != null || onShare != null || onDelete != null || onEdit != null || onChangeCover != null
    val compact = LocalCompactRows.current

    Surface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = if (hasMenu) ({ menuExpanded = true }) else null
                )
                .padding(if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverBox(
                seed = song.id,
                data = song.customCover ?: song.uri,
                imageLoader = imageLoader,
                requestSize = 128,
                cornerRadius = 6.dp,
                modifier = Modifier.size(if (compact) 38.dp else 44.dp)
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                MarqueeText(
                    text = song.title,
                    modifier = Modifier.padding(end = 8.dp),
                    fontWeight = FontWeight.Medium
                )
                ViperrArtistLabel(
                    artist = song.artist,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(song.durationText, style = MaterialTheme.typography.labelSmall)
            if (onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
                    Icon(
                        favoriteIcon(isFavorite),
                        stringResource(
                            if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites
                        ),
                        tint = if (isFavorite) favoriteIconColor() else Color.Gray
                    )
                }
            }
        }

        if (hasMenu) {
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                if (onEdit != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_track)) },
                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                } else if (onChangeCover != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_track)) },
                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                        onClick = {
                            menuExpanded = false
                            onChangeCover()
                        }
                    )
                }
                if (onPlayNext != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.play_next_action)) },
                        leadingIcon = { Icon(Icons.Default.SkipNext, null) },
                        onClick = {
                            menuExpanded = false
                            onPlayNext()
                        }
                    )
                }
                if (onShare != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.share)) },
                        leadingIcon = { Icon(Icons.Default.Share, null) },
                        onClick = {
                            menuExpanded = false
                            onShare()
                        }
                    )
                }
                if (onDelete != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_file), color = Color.Red) },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

/** Диалог переименования альбома. */
@Composable
fun RenameAlbumDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (newName: String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_album)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.new_album_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotBlank()) onConfirm(trimmed)
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
