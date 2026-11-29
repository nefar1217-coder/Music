package com.example.music.ui

import android.Manifest
import android.app.Activity
import android.app.RecoverableSecurityException
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import coil.ImageLoader
import com.example.music.R
import com.example.music.PlaybackService
import com.example.music.Song
import com.example.music.data.AlbumArchiveFormat
import com.example.music.data.AlbumArchiver
import com.example.music.data.ArchiveImporter
import com.example.music.data.CustomAlbum
import com.example.music.data.SongCustomMeta
import com.example.music.data.CoverColorSampler
import com.example.music.data.PlaybackTimers
import com.example.music.data.SettingsStore
import com.example.music.data.SongRepository
import com.example.music.data.UpdateCheck
import com.example.music.data.UpdateChecker
import com.example.music.data.UpdateInfo
import com.example.music.formatDuration
import com.example.music.matchesQuery
import com.example.music.splitArtists
import com.example.music.player.AudioCoverFetcher
import com.example.music.toMediaItems
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** Текущий экран приложения. Serializable — чтобы переживать поворот экрана. */
sealed interface Screen : java.io.Serializable {
    data object Songs : Screen
    data object Favorites : Screen
    data object Added : Screen
    data object Folders : Screen
    data class FolderDetail(val path: String) : Screen
    data object Artists : Screen
    data class ArtistDetail(val artist: String) : Screen
    data object Albums : Screen
    data class AlbumDetail(val albumName: String) : Screen
    /** Песни одной обложки (режим «Отдельные экраны»). */
    data class CoverGroup(val key: String, val title: String) : Screen
    data object Stats : Screen
    data object Recap : Screen
    data object Settings : Screen
    data object Player : Screen
}

/** Строка списка песен: заголовок группы одинаковых обложек или сама песня. */
private sealed interface SongListEntry {
    data class Header(
        val key: String,
        val title: String,
        val subtitle: String?,
        val count: Int,
        val cover: Song
    ) : SongListEntry
    data class Track(val song: Song) : SongListEntry
}

/** Название группы: общий исполнитель, иначе общий альбом, иначе «Разные исполнители». */
private fun coverGroupTitle(songs: List<Song>, mixedLabel: String): String {
    val artist = songs.firstOrNull()?.artist?.trim().orEmpty()
    if (artist.isNotEmpty() && songs.all { it.artist.trim().equals(artist, ignoreCase = true) }) {
        return artist
    }
    val album = songs.firstOrNull()?.album?.trim().orEmpty()
    if (album.isNotEmpty() && songs.all { it.album.trim().equals(album, ignoreCase = true) }) {
        return album
    }
    return mixedLabel
}

/** Пункт боковой шторки; key хранится в настройках, чтобы порядок переживал перезапуск. */
private enum class DrawerEntry(
    val key: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    Songs("songs", R.string.menu_songs, Icons.Default.MusicNote),
    Favorites("favorites", R.string.menu_favorites, Icons.Default.Favorite),
    Added("added", R.string.menu_added, Icons.Default.AddCircle),
    Random("random", R.string.play_random, Icons.Default.Casino),
    Artists("artists", R.string.menu_artists, Icons.Default.Person),
    Albums("albums", R.string.menu_albums, Icons.Default.Album),
    Folders("folders", R.string.menu_folders, Icons.Default.Folder),
    Stats("stats", R.string.menu_stats, Icons.Default.BarChart),
    Recap("recap", R.string.menu_recap, Icons.Default.EmojiEvents),
    Settings("settings", R.string.menu_settings, Icons.Default.Settings);

    fun isSelected(screen: Screen): Boolean = when (this) {
        Songs -> screen is Screen.Songs
        Favorites -> screen is Screen.Favorites
        Added -> screen is Screen.Added
        Random -> false
        Artists -> screen is Screen.Artists || screen is Screen.ArtistDetail
        Albums -> screen is Screen.Albums || screen is Screen.AlbumDetail
        Folders -> screen is Screen.Folders || screen is Screen.FolderDetail
        Stats -> screen is Screen.Stats
        Recap -> screen is Screen.Recap
        Settings -> screen is Screen.Settings
    }

    companion object {
        /** Сохранённый порядок + недостающие пункты; неизвестные ключи отбрасываем. */
        fun ordered(saved: List<String>): List<DrawerEntry> {
            val adjusted = if ("artists" !in saved) {
                val list = saved.toMutableList()
                val albumIdx = list.indexOf("albums")
                if (albumIdx >= 0) {
                    list[albumIdx] = "artists"
                    list.add(albumIdx + 1, "albums")
                } else {
                    list.add("artists")
                    list.add("albums")
                }
                list
            } else saved
            val known = adjusted.mapNotNull { key -> entries.firstOrNull { it.key == key } }.distinct()
            return known + entries.filterNot { it in known }
        }
    }
}

private fun requiredStoragePermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

/** С какого возраста трека запоминаем позицию (аудиокниги, лекции). */
private const val RESUME_MIN_MS = 10 * 60 * 1000L
private const val BACKUP_FORMAT = "music-backup"

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(player: MediaController?, settingsStore: SettingsStore) {
    val context = LocalContext.current
    val repository = remember { SongRepository(context.applicationContext) }
    val songs = remember { mutableStateListOf<Song>() }
    var favorites by remember { mutableStateOf(emptySet<Long>()) }
    var playCounts by remember { mutableStateOf(emptyMap<Long, Int>()) }
    var historyIds by remember { mutableStateOf(emptyList<Long>()) }
    var pendingDuplicates by remember { mutableStateOf(emptyList<Song>()) }
    var pendingDownloadsDuplicates by remember { mutableStateOf(emptyList<Song>()) }
    var customAlbums by remember { mutableStateOf(emptyList<CustomAlbum>()) }
    var showCreateAlbum by remember { mutableStateOf(false) }
    var addToAlbumTarget by remember { mutableStateOf<CustomAlbum?>(null) }
    var playEvents by remember { mutableStateOf(repository.loadPlayEvents()) }
    var listenedTotalMs by remember { mutableStateOf(repository.loadListenedTotal().coerceAtLeast(0L)) }
    var showWheel by remember { mutableStateOf(false) }
    var wheelCandidates by remember { mutableStateOf(emptyList<Song>()) }
    var pendingAlbumCoverChange by remember { mutableStateOf<CustomAlbum?>(null) }
    var pendingDeleteAlbum by remember { mutableStateOf<CustomAlbum?>(null) }
    var coverPresence by remember { mutableStateOf(repository.loadCoverPresence()) }
    // После импорта копии перечитываем библиотеку.
    var libraryVersion by remember { mutableIntStateOf(0) }
    val settings by settingsStore.settings.collectAsState()

    // Профиль звучания применяем сразу, не дожидаясь новой аудио-сессии.
    LaunchedEffect(settings.soundProfile) {
        PlaybackService.applySoundProfile(settings.soundProfile)
    }

    // Скрытые папки убираем только из показываемой библиотеки,
    // чтобы не потерять их порядок, обложки и добавленные вручную файлы.
    val hiddenFolders = settings.hiddenFolders
    val minTrackMs = settings.minTrackSeconds * 1000L
    // Список кэшируется: иначе каждая перерисовка заново фильтрует и сортирует 1000+ треков.
    val librarySongs = remember(songs.toList(), hiddenFolders, minTrackMs) {
        songs.filterNot { song ->
            (minTrackMs > 0L && song.durationMs in 1 until minTrackMs) ||
                (song.relativePath.isNotBlank() &&
                    song.relativePath.trimEnd('/') in hiddenFolders)
        }
    }

    // --- Разрешения ---
    var hasStoragePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredStoragePermission()) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasStoragePermission = result[requiredStoragePermission()] == true
    }
    // Запрос показываем один раз за запуск: при повороте экрана не дёргаем систему снова.
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    // Открыт наш выбор файлов: возврат из него не должен запускать перечитывание библиотеки,
    // иначе оно может перетереть ещё не сохранённые добавленные треки.
    var songPickerOpen by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasStoragePermission && !permissionRequested) {
            permissionRequested = true
            val permissions = buildList {
                add(requiredStoragePermission())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }
    // Вернулись из настроек — проверяем разрешение ещё раз, не перезапуская приложение.
    // Заодно перечитываем библиотеку: файлы могли скачать/удалить, пока приложение было свёрнуто.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var wasPaused = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> wasPaused = true
                Lifecycle.Event.ON_RESUME -> {
                    hasStoragePermission = ContextCompat.checkSelfPermission(
                        context,
                        requiredStoragePermission()
                    ) == PackageManager.PERMISSION_GRANTED
                    if (wasPaused) {
                        wasPaused = false
                        // Возврат из выбора файлов — не перечитываем библиотеку, иначе
                        // можно перетереть ещё не сохранённые добавленные треки.
                        if (songPickerOpen) songPickerOpen = false else libraryVersion++
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(hasStoragePermission, libraryVersion) {
        if (hasStoragePermission) {
            val loaded = withContext(Dispatchers.IO) { repository.loadAll() }
            songs.clear()
            songs.addAll(loaded)
            favorites = repository.loadFavorites()
            playCounts = repository.loadPlayCounts()
            historyIds = repository.loadHistory()
            customAlbums = repository.loadCustomAlbums()
            var needsSync = false
            val meta = repository.loadCustomMetadata().toMutableMap()
            for (ca in customAlbums) {
                if (ca.name.equals("Новый альбом", ignoreCase = true)) continue
                for (id in ca.songIds) {
                    val sMeta = meta[id]
                    val currentAlbum = sMeta?.album?.trim()
                    if (currentAlbum.isNullOrBlank() || currentAlbum.equals("Новый альбом", ignoreCase = true)) {
                        meta[id] = (sMeta ?: SongCustomMeta()).copy(album = ca.name.trim())
                        needsSync = true
                    }
                }
            }
            if (needsSync) {
                repository.saveCustomMetadata(meta)
                songs.clear()
                songs.addAll(repository.loadAll())
            }
            playEvents = repository.loadPlayEvents()
            withContext(Dispatchers.IO) {
                repository.seedListenedTotal(loaded.associateBy { it.id })
            }
            listenedTotalMs = repository.loadListenedTotal().coerceAtLeast(0L)
        }
    }

    // Автоудаление дублей: ищем копии с обложкой, у которых есть пара без обложки.
    // Скрытые папки не трогаем — пользователь их специально убрал.
    LaunchedEffect(hasStoragePermission, settings.autoDeleteDuplicates, librarySongs.size) {
        if (hasStoragePermission && settings.autoDeleteDuplicates && librarySongs.isNotEmpty()) {
            val duplicates = withContext(Dispatchers.IO) {
                repository.findCoveredDuplicates(librarySongs.toList())
            }
            if (duplicates.isNotEmpty()) pendingDuplicates = duplicates
        }
    }

    // Наличие обложек — для сортировки «По обложке». Дорогое чтение файлов кэшируем в prefs.
    LaunchedEffect(librarySongs.size, settings.trackSort) {
        if (librarySongs.isNotEmpty() && settings.trackSort == 5) {
            val (cached, missing) = withContext(Dispatchers.IO) {
                val saved = repository.loadCoverPresence()
                saved to librarySongs.filter { it.id !in saved }
            }
            val fresh = if (missing.isEmpty()) {
                emptyMap()
            } else {
                withContext(Dispatchers.IO) {
                    missing.associate { it.id to repository.hasRealCover(it) }.also { repository.saveCoverPresence(cached + it) }
                }
            }
            coverPresence = cached + fresh
        }
    }

    // Автоудаление дублей из системных «Загрузок».
    LaunchedEffect(hasStoragePermission, settings.autoDeleteDownloadsDuplicates, librarySongs.size) {
        if (hasStoragePermission && settings.autoDeleteDownloadsDuplicates && librarySongs.isNotEmpty()) {
            val duplicates = withContext(Dispatchers.IO) {
                repository.findDownloadsDuplicates(librarySongs.toList())
            }
            if (duplicates.isNotEmpty()) pendingDownloadsDuplicates = duplicates
        }
    }

    // --- Состояние воспроизведения ---
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var isSeeking by remember { mutableStateOf(false) }
    // Куда пользователь перемотал: пока плеер не догнал позицию, ползунок не откатываем назад.
    var seekTarget by remember { mutableStateOf<Long?>(null) }
    var currentUri by remember { mutableStateOf<Uri?>(null) }
    // 0 — таймер выключен; иначе сколько треков осталось до паузы.
    var songsUntilStop by remember { mutableIntStateOf(PlaybackTimers.songsUntilStop(context)) }
    // Время (elapsedRealtime) окончания таймера по часам; 0 — выключен.
    var sleepEndAt by remember { mutableLongStateOf(PlaybackTimers.sleepEndAt(context)) }
    var lastMediaId by remember { mutableStateOf<Long?>(null) }
    // Какой трек уже записан в статистику вручную: SEEK-переход к нему не должен считаться второй раз.
    val lastRecordedId = remember { mutableStateOf<Long?>(null) }
    val currentSong = songs.firstOrNull { it.uri == currentUri }

    /** Пишем в статистику: счётчик запусков, историю и события по времени. */
    fun recordPlay(id: Long) {
        lastRecordedId.value = id
        repository.incrementPlayCount(id)
        repository.addToHistory(id)
        repository.recordPlayEvent(id)
        playCounts = repository.loadPlayCounts()
        historyIds = repository.loadHistory()
        playEvents = repository.loadPlayEvents()
    }

    /** Сохраняем место только для длинных треков: обычные песни начинаем с начала. */
    fun saveCurrentPosition() {
        val p = player ?: return
        val id = p.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        val total = p.duration
        if (total < RESUME_MIN_MS) return
        val position = p.currentPosition
        repository.savePosition(id, if (position >= total - 15_000L) 0L else position)
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing) saveCurrentPosition()
            }

            override fun onPlaybackStateChanged(state: Int) {
                duration = player?.duration?.coerceAtLeast(0L) ?: 0L
                // Очередь доигрывает до последнего трека и останавливается.
                // Автоповтор — только если пользователь сам включил повтор кнопкой.
            }

            override fun onShuffleModeEnabledChanged(enabled: Boolean) {
                shuffleEnabled = enabled
            }

            override fun onRepeatModeChanged(mode: Int) {
                repeatMode = mode
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentUri = mediaItem?.localConfiguration?.uri
                val newId = mediaItem?.mediaId?.toLongOrNull()
                val autoAdvance = reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO ||
                    reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT
                if (autoAdvance) {
                    // Дослушанный трек не должен продолжаться с конца при повторном запуске.
                    lastMediaId?.let { repository.clearPosition(it) }
                    newId?.let { recordPlay(it) }
                } else if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK &&
                    newId != null && newId != lastRecordedId.value
                ) {
                    // «Дальше/назад» и выбор из очереди тоже запускают трек — считаем в статистике.
                    recordPlay(newId)
                }
                lastMediaId = newId
                // Отсчёт «стоп через N» ведёт PlaybackService, здесь только обновляем показ.
                songsUntilStop = PlaybackTimers.songsUntilStop(context)
            }
        }
        player?.addListener(listener)
        if (player != null) {
            // После поворота экрана подтягиваем текущее состояние, а не ждём следующего события.
            isPlaying = player.isPlaying
            currentPosition = player.currentPosition
            duration = player.duration.coerceAtLeast(0L)
            currentUri = player.currentMediaItem?.localConfiguration?.uri
            lastMediaId = player.currentMediaItem?.mediaId?.toLongOrNull()
            shuffleEnabled = player.shuffleModeEnabled
            repeatMode = player.repeatMode
        }
        onDispose { player?.removeListener(listener) }
    }

    // Позицию обновляем, пока играет. Ключ — player, а не isPlaying: на стыке
    // кроссфейда isPlaying на миг становится false и тут же true, Compose видит
    // только итоговое true, и эффект с ключом isPlaying больше не перезапускался —
    // ползунок замирал на 0:00 до ручной паузы. snapshotFlow ловит даже короткое false.
    LaunchedEffect(player) {
        snapshotFlow { isPlaying }.collectLatest { playing ->
            if (!playing) return@collectLatest
            var lastSavedAt = SystemClock.elapsedRealtime()
            while (true) {
                // Пока пользователь тянет ползунок, не перезаписываем позицию.
                if (!isSeeking) {
                    val actual = player?.currentPosition ?: 0L
                    val target = seekTarget
                    if (target != null && kotlin.math.abs(actual - target) > 1000L) {
                        currentPosition = target
                    } else {
                        seekTarget = null
                        currentPosition = actual
                    }
                }
                val now = SystemClock.elapsedRealtime()
                val elapsed = now - lastSavedAt
                if (elapsed >= 5000L) {
                    lastSavedAt = now
                    saveCurrentPosition()
                    // Реально прослушанное время — для честных минут в «Итогах».
                    player?.currentMediaItem?.mediaId?.toLongOrNull()?.let { id ->
                        withContext(Dispatchers.IO) {
                            repository.addListeningTime(id, elapsed)
                        }
                        listenedTotalMs += elapsed
                    }
                }
                delay(300)
            }
        }
    }

    // Таймер сна по времени: пауза без остановки сервиса.
    LaunchedEffect(sleepEndAt) {
        if (sleepEndAt <= 0L) return@LaunchedEffect
        while (true) {
            val left = sleepEndAt - SystemClock.elapsedRealtime()
            if (left <= 0L) {
                player?.pause()
                sleepEndAt = 0L
                PlaybackTimers.setSleepEndAt(context, 0L)
                break
            }
            delay(left.coerceAtMost(1000L))
        }
    }

    // --- Обложки ---
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components { add(AudioCoverFetcher.Factory(context)) }
            .build()
    }
    DisposableEffect(imageLoader) {
        onDispose { imageLoader.shutdown() }
    }

    // --- Диалоги и меню ---
    var showMenuIndex by remember { mutableIntStateOf(-1) }
    var isImportingArchive by remember { mutableStateOf(false) }
    var shareAlbumTarget by remember { mutableStateOf<Album?>(null) }
    var isPackingAlbum by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var dismissedUpdateTag by rememberSaveable { mutableStateOf<String?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var pendingCoverChangeId by remember { mutableLongStateOf(-1L) }
    var pendingDeleteId by remember { mutableLongStateOf(-1L) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var pendingDeleteSelected by remember { mutableStateOf(false) }
    var albumCoverToApply by remember { mutableStateOf<Pair<CustomAlbum, Uri>?>(null) }
    var applyAlbumCoverToAll by remember { mutableStateOf(true) }
    var albumPickerForSelection by remember { mutableStateOf(false) }
    var createAlbumPreselected by remember { mutableStateOf(emptySet<Long>()) }
    var showImportConfirm by remember { mutableStateOf(false) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val id = pendingCoverChangeId
        pendingCoverChangeId = -1L
        val index = songs.indexOfFirst { it.id == id }
        if (uri != null && index >= 0) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            songs[index] = songs[index].copy(customCover = uri)
            coverPresence = coverPresence + (id to true)
            repository.saveCoverPresence(coverPresence)
            repository.save(songs)
        }
    }

    val albumCoverPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val album = pendingAlbumCoverChange
        pendingAlbumCoverChange = null
        val index = customAlbums.indexOf(album)
        if (uri != null && album != null && index >= 0) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val updated = album.copy(coverUri = uri.toString())
            customAlbums = customAlbums.toMutableList().also { it[index] = updated }
            repository.saveCustomAlbums(customAlbums)
            applyAlbumCoverToAll = true
            albumCoverToApply = updated to uri
        }
    }

    val scope = rememberCoroutineScope()
    val appVersion = remember { UpdateChecker.currentVersion(context) }
    /** Было ли приложение только что обновлено (версия отличается от прошлого запуска). */
    val updatedFrom = remember {
        val previous = settings.lastSeenVersion
        if (previous.isNotBlank() && previous != appVersion) previous else ""
    }

    /** Проверка обновлений на GitHub (при запуске — молча, вручную — с сообщением). */
    fun runUpdateCheck(manual: Boolean) {
        val repo = settings.updateRepo.trim()
        if (repo.isBlank()) {
            if (manual) {
                Toast.makeText(context, R.string.update_repo_missing, Toast.LENGTH_LONG).show()
            }
            return
        }
        scope.launch {
            when (val result = UpdateChecker.check(context, repo)) {
                is UpdateCheck.Available -> {
                    if (result.info.tag != dismissedUpdateTag) {
                        updateInfo = result.info
                    } else if (manual) {
                        Toast.makeText(context, R.string.update_none, Toast.LENGTH_SHORT).show()
                    }
                }
                UpdateCheck.UpToDate ->
                    if (manual) Toast.makeText(context, R.string.update_none, Toast.LENGTH_SHORT).show()
                UpdateCheck.Failed ->
                    if (manual) Toast.makeText(context, R.string.update_check_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        val previous = settings.lastSeenVersion
        if (previous.isNotBlank() && previous != appVersion) {
            Toast.makeText(context, context.getString(R.string.update_installed, appVersion), Toast.LENGTH_LONG).show()
        }
        if (previous != appVersion) settingsStore.setLastSeenVersion(appVersion)
        if (settings.checkUpdates && settings.updateRepo.isNotBlank()) runUpdateCheck(manual = false)
    }
    val songPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        songPickerOpen = false
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            for (uri in uris) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val song = withContext(Dispatchers.IO) {
                    repository.readMetadata(uri, repository.newAddedId())
                }
                if (song != null && songs.none { it.uri == uri }) songs.add(song)
            }
            repository.save(songs)
        }
    }

    // --- Импорт альбома из архива (zip/rar/7z) ---
    val archivePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isImportingArchive = true
        scope.launch {
            val result = runCatching {
                val imported = withContext(Dispatchers.IO) {
                    ArchiveImporter.import(context, uri)
                }
                val newSongs = withContext(Dispatchers.IO) {
                    imported.songs.mapNotNull { file ->
                        repository.readMetadata(Uri.fromFile(file), repository.newAddedId())
                    }
                }
                if (newSongs.isEmpty()) error("Не удалось прочитать треки из архива")
                songs.addAll(newSongs)
                repository.save(songs)
                val name = uniqueAlbumName(imported.albumName, customAlbums.map { it.name })
                customAlbums = customAlbums + CustomAlbum(
                    name = name,
                    songIds = newSongs.map { it.id },
                    coverUri = imported.cover?.let { Uri.fromFile(it).toString() }
                )
                repository.saveCustomAlbums(customAlbums)
                newSongs.size
            }
            isImportingArchive = false
            Toast.makeText(
                context,
                result.fold(
                    onSuccess = { count -> context.getString(R.string.archive_import_done, count) },
                    onFailure = { error ->
                        error.message ?: context.getString(R.string.archive_import_failed)
                    }
                ),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /** Упаковывает альбом в выбранный формат и открывает системное «Поделиться». */
    fun shareAlbumArchive(album: Album, format: AlbumArchiveFormat) {
        isPackingAlbum = true
        scope.launch {
            val result = runCatching {
                val file = AlbumArchiver.create(
                    context = context,
                    albumName = album.artist,
                    songs = album.songs,
                    coverUri = album.coverUri?.let(Uri::parse),
                    format = format
                )
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = when (format) {
                        AlbumArchiveFormat.Zip -> "application/zip"
                        AlbumArchiveFormat.SevenZip -> "application/x-7z-compressed"
                    }
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri(album.artist, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(send, album.artist))
            }
            isPackingAlbum = false
            result.onFailure { error ->
                Toast.makeText(
                    context,
                    error.message ?: context.getString(R.string.share_archive_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // --- Резервная копия: настройки и библиотека одним JSON-файлом ---
    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val result = runCatching {
            val json = JSONObject()
                .put("format", BACKUP_FORMAT)
                .put("version", 1)
                .put("library", repository.exportPrefs())
                .put("settings", settingsStore.exportPrefs())
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(json.toString(2).toByteArray())
            } ?: error("Не удалось открыть файл")
        }
        Toast.makeText(
            context,
            if (result.isSuccess) R.string.backup_export_done else R.string.backup_export_failed,
            Toast.LENGTH_SHORT
        ).show()
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val result = runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: error("Не удалось открыть файл")
            val json = JSONObject(text)
            require(json.optString("format") == BACKUP_FORMAT)
            val libraryJson = json.optJSONObject("library") ?: error("Нет данных библиотеки")
            val settingsJson = json.optJSONObject("settings") ?: error("Нет данных настроек")
            repository.importPrefs(libraryJson)
            settingsStore.importPrefs(settingsJson)
            libraryVersion++
        }
        Toast.makeText(
            context,
            if (result.isSuccess) R.string.backup_import_done else R.string.backup_import_failed,
            Toast.LENGTH_SHORT
        ).show()
    }

    /** Место, с которого продолжать длинный трек. */
    fun resumePosition(song: Song): Long {
        if (!settings.resumeLongTracks || song.durationMs < RESUME_MIN_MS) return 0L
        val max = (song.durationMs - 10_000L).coerceAtLeast(0L)
        return repository.loadPosition(song.id).coerceIn(0L, max)
    }

    /** Случайная песня + «радио»: дальше треки тоже идут в случайном порядке. */
    fun playRandomFlow(selected: Song) {
        val current = player ?: return
        current.shuffleModeEnabled = false
        current.setMediaItems(librarySongs.toMediaItems())
        val index = librarySongs.indexOf(selected)
        if (index >= 0) current.seekTo(index, resumePosition(selected))
        current.shuffleModeEnabled = true
        current.prepare()
        current.play()
        recordPlay(selected.id)
    }

    fun startRandomPlayback() {
        if (librarySongs.size < 2) return
        if (settings.funRandomMode) {
            // 48 секторов хватает: рисовать и вращать тысячу дуг — лишняя нагрузка.
            wheelCandidates = librarySongs.shuffled().take(48)
            showWheel = true
        } else {
            playRandomFlow(librarySongs.random())
        }
    }

    fun playSong(playlist: List<Song>, selected: Song) {
        val current = player ?: return
        // Выбранный трек должен заиграть сразу, а дальше — снова случайно,
        // если случайный порядок включён: выключаем его на время seekTo и включаем обратно.
        val shuffle = current.shuffleModeEnabled
        if (shuffle) current.shuffleModeEnabled = false
        val index = playlist.indexOf(selected)
        current.setMediaItems(playlist.toMediaItems())
        if (index >= 0) current.seekTo(index, resumePosition(selected))
        current.prepare()
        current.play()
        if (shuffle) current.shuffleModeEnabled = true
        recordPlay(selected.id)
    }

    fun toggleFavorite(id: Long) {
        favorites = if (id in favorites) favorites - id else favorites + id
        repository.saveFavorites(favorites)
    }

    fun shareSong(song: Song) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, song.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, song.title)) }
    }

    fun shareSongs(selected: List<Song>) {
        if (selected.isEmpty()) return
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "audio/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(selected.map { it.uri }))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, null)) }
    }

    // --- Удаление файлов с подтверждением системы (Android 10+) ---
    // Файлы, скачанные браузером/мессенджером, нельзя удалить молча: система
    // требует согласия. На Android 11+ показываем ОДИН системный диалог на
    // весь список (MediaStore.createDeleteRequest), на Android 10 — по одному.
    // Из состояния трек убираем только после того, как файл реально удалён.
    var pendingDeleteTargets by remember { mutableStateOf(emptyList<Song>()) }

    fun removeSongsFromLibrary(ids: Set<Long>) {
        if (ids.isEmpty()) return
        val playingId = player?.currentMediaItem?.mediaId?.toLongOrNull()
        if (player != null && playingId != null && playingId in ids) {
            player.stop()
            player.clearMediaItems()
        }
        songs.removeAll(songs.filter { it.id in ids })
        favorites = favorites - ids
        playCounts = playCounts - ids
        historyIds = historyIds.filterNot { it in ids }
        ids.forEach { repository.clearPosition(it) }
        customAlbums = customAlbums.map { album ->
            album.copy(songIds = album.songIds.filterNot { it in ids })
        }
        repository.saveCustomAlbums(customAlbums)
        repository.save(songs)
        repository.saveFavorites(favorites)
    }

    val recoverDeleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (pendingDeleteTargets.isEmpty()) return@rememberLauncherForActivityResult
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // На Android 11+ файлы удалила система, если пользователь подтвердил.
            val removed = pendingDeleteTargets
            pendingDeleteTargets = emptyList()
            if (result.resultCode == Activity.RESULT_OK) {
                removeSongsFromLibrary(removed.map { it.id }.toSet())
            }
            return@rememberLauncherForActivityResult
        }
        // Android 10: пользователь разрешил — удаляем этот файл и спрашиваем про следующий.
        val first = pendingDeleteTargets.firstOrNull()
        if (result.resultCode == Activity.RESULT_OK && first != null) {
            val deleted = runCatching { context.contentResolver.delete(first.uri, null, null) }.isSuccess
            pendingDeleteTargets = pendingDeleteTargets.drop(1)
            if (deleted) removeSongsFromLibrary(setOf(first.id))
        } else {
            pendingDeleteTargets = emptyList()
        }
    }

    // Android 10 отдаёт согласие только на один файл за раз — идём по очереди.
    LaunchedEffect(pendingDeleteTargets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return@LaunchedEffect
        val target = pendingDeleteTargets.firstOrNull() ?: return@LaunchedEffect
        try {
            context.contentResolver.delete(target.uri, null, null)
            pendingDeleteTargets = pendingDeleteTargets.drop(1)
            removeSongsFromLibrary(setOf(target.id))
        } catch (e: RecoverableSecurityException) {
            runCatching {
                recoverDeleteLauncher.launch(
                    IntentSenderRequest.Builder(e.userAction.actionIntent.intentSender).build()
                )
            }.onFailure { pendingDeleteTargets = pendingDeleteTargets.drop(1) }
        } catch (e: Exception) {
            // Файл уже исчез или удалить нельзя — оставляем трек в библиотеке.
            pendingDeleteTargets = pendingDeleteTargets.drop(1)
            Toast.makeText(context, R.string.delete_failed, Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteSongs(targets: List<Song>) {
        if (targets.isEmpty()) return
        val deletedIds = mutableSetOf<Long>()
        val failed = mutableListOf<Song>()
        for (song in targets) {
            try {
                context.contentResolver.delete(song.uri, null, null)
                deletedIds += song.id
            } catch (e: Exception) {
                failed += song
            }
        }
        removeSongsFromLibrary(deletedIds)
        // Добавленные вручную файлы (SAF-URI) система удалять не умеет — честно говорим об этом.
        val mediaStoreTargets = failed.filterNot { it.isCustom }
        if (mediaStoreTargets.size < failed.size) {
            Toast.makeText(context, R.string.delete_failed, Toast.LENGTH_SHORT).show()
        }
        if (mediaStoreTargets.isEmpty()) return
        pendingDeleteTargets = mediaStoreTargets
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val request = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    mediaStoreTargets.map { it.uri }
                )
                recoverDeleteLauncher.launch(
                    IntentSenderRequest.Builder(request.intentSender).build()
                )
            }.onFailure {
                pendingDeleteTargets = emptyList()
                Toast.makeText(context, R.string.delete_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deleteSelectedSongs() {
        val ids = selectedIds
        if (ids.isEmpty()) return
        deleteSongs(songs.filter { it.id in ids })
        pendingDeleteSelected = false
        selectionMode = false
        selectedIds = emptySet()
    }

    // --- Исполнители ---
    val unknownArtist = context.getString(R.string.unknown_artist)
    val unknownNames = setOf("", "<unknown>", "unknown", "unknown artist", unknownArtist.lowercase())
    val artistsList = remember(librarySongs) {
        val artistToSongs = mutableMapOf<String, MutableList<Song>>()
        val displayNames = mutableMapOf<String, MutableMap<String, Int>>()

        for (song in librarySongs) {
            val parts = splitArtists(song.artist)
            val effectiveArtists = if (parts.isEmpty()) {
                val trimmed = song.artist.trim()
                if (trimmed.isNotEmpty()) listOf(trimmed) else emptyList()
            } else {
                parts
            }
            for (rawName in effectiveArtists) {
                val trimmed = rawName.trim()
                val lower = trimmed.lowercase()
                if (lower.isNotEmpty() && lower !in unknownNames) {
                    val songList = artistToSongs.getOrPut(lower) { mutableListOf() }
                    if (songList.none { it.id == song.id }) {
                        songList.add(song)
                    }
                    val casingCounts = displayNames.getOrPut(lower) { mutableMapOf() }
                    casingCounts[trimmed] = (casingCounts[trimmed] ?: 0) + 1
                }
            }
        }

        artistToSongs.map { (lower, songList) ->
            val bestName = displayNames[lower]?.maxByOrNull { it.value }?.key ?: lower
            Album(bestName, songList)
        }.sortedBy { it.artist.lowercase() }
    }

    var coverHashes by remember { mutableStateOf(repository.loadCoverHashes()) }

    // --- Альбомы (релизы) ---
    val albumsList = remember(librarySongs, customAlbums, coverHashes) {
        val groupedByLower = librarySongs.groupBy {
            val a = it.album.trim()
            (if (a.isBlank()) "Новый альбом" else a).lowercase()
        }
        val customMetaByLower = customAlbums.associateBy { it.name.trim().lowercase() }
        val allNormalizedTitles = (groupedByLower.keys + customMetaByLower.keys)
            .filter { it.isNotBlank() }
            .distinct()

        allNormalizedTitles.map { lowerTitle ->
            val songList = groupedByLower[lowerTitle] ?: emptyList()
            val customMeta = customMetaByLower[lowerTitle]
            val albumTitle = customMeta?.name?.trim()
                ?: songList.firstOrNull()?.album?.trim()?.ifBlank { "Новый альбом" }
                ?: (if (lowerTitle == "новый альбом") "Новый альбом" else lowerTitle)
            val resolvedArtist = resolveAlbumArtist(songList, context.getString(R.string.various_artists))
            val coverUri = resolveAlbumCover(songList, customMeta?.coverUri, coverHashes)?.toString()
            Album(
                artist = resolvedArtist,
                songs = songList,
                albumName = albumTitle,
                coverUri = coverUri,
                isCustom = customMeta != null || !albumTitle.equals("Новый альбом", ignoreCase = true)
            )
        }.sortedWith(
            compareBy<Album> { if (it.albumName.equals("Новый альбом", ignoreCase = true)) 1 else 0 }
                .thenBy { it.albumName?.lowercase() ?: it.artist.lowercase() }
        )
    }

    // --- Автодополнение для редактирования ---
    val existingArtists = remember(librarySongs) {
        librarySongs.flatMap { splitArtists(it.artist) }
            .map { it.trim() }
            .filter { it.isNotBlank() && it.lowercase() !in unknownNames }
            .distinct()
            .sorted()
    }
    val existingAlbums = remember(librarySongs, customAlbums) {
        (librarySongs.mapNotNull { it.album.trim().takeIf { a -> a.isNotBlank() } } + customAlbums.map { it.name.trim() })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    // --- Поиск ---
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val visibleSongs = if (searchQuery.isBlank()) {
        null
    } else {
        librarySongs.filter { it.matchesQuery(searchQuery) }
    }

    // --- Сортировка треков ---
    val songsById = librarySongs.associateBy { it.id }
    val shuffledOrder = remember(librarySongs.size) { librarySongs.map { it.id }.shuffled() }
    val unknownArtistName = context.getString(R.string.unknown_artist)

    // Оттенки обложек для сортировки: считаем в фоне (пачками) и кэшируем в настройках.
    var coverColors by remember { mutableStateOf(repository.loadCoverColors()) }
    var samplingTotal by remember { mutableIntStateOf(0) }
    var samplingDone by remember { mutableIntStateOf(0) }

    // Фоновое сэмплирование обложек и перцептивных хэшей для всей библиотеки
    LaunchedEffect(librarySongs.size) {
        val missing = librarySongs.filter { it.id !in coverHashes }
        if (missing.isEmpty()) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val fresh = HashMap<Long, Int>(missing.size)
            val freshHashes = HashMap<Long, Long>(missing.size)
            for (chunk in missing.chunked(16)) {
                val results = chunk.map { song ->
                    async { song.id to CoverColorSampler.sample(context, song) }
                }.awaitAll()
                results.forEach { (id, sample) ->
                    if (sample != null) {
                        fresh[id] = sample.hue
                        freshHashes[id] = sample.hash
                    }
                }
            }
            if (freshHashes.isNotEmpty()) {
                val mergedColors = coverColors + fresh
                val mergedHashes = coverHashes + freshHashes
                repository.saveCoverColors(mergedColors)
                repository.saveCoverHashes(mergedHashes)
                withContext(Dispatchers.Main) {
                    coverColors = mergedColors
                    coverHashes = mergedHashes
                }
            }
        }
    }

    LaunchedEffect(settings.trackSort, librarySongs.size, coverHashes.size) {
        if (settings.trackSort != 5 && settings.trackSort != 12) {
            samplingTotal = 0
            samplingDone = 0
            return@LaunchedEffect
        }
        val missingCount = librarySongs.count { it.id !in coverHashes }
        if (missingCount == 0) {
            samplingTotal = 0
            samplingDone = 0
        } else {
            samplingTotal = missingCount
        }
    }

    /** Ключ «по обложке»: свои обложки → настоящие альбомы → по исполнителю → остальное. */
    fun albumCoverKey(song: Song): String {
        if (song.customCover != null) return "0|custom"
        if (song.albumId != 0L) return "1|${song.albumId}"
        val artist = song.artist.trim()
        return if (artist.isEmpty() || artist.equals(unknownArtistName, ignoreCase = true)) {
            "9|"
        } else {
            "2|${artist.lowercase()}"
        }
    }

    /** Ключ «та же обложка»: своя картинка или хэш встроенной картинки. */
    fun coverGroupKey(song: Song): String = when {
        song.customCover != null -> "c:${song.customCover}"
        coverHashes[song.id] != null -> "h:${coverHashes[song.id]}"
        else -> "n:${song.id}"
    }

    val sortedSongs = remember(
        settings.trackSort, librarySongs, coverPresence, coverColors, coverHashes, favorites, playCounts, shuffledOrder
    ) {
        when (settings.trackSort) {
        1 -> librarySongs.sortedBy { it.title.lowercase() }
        2 -> librarySongs.sortedByDescending { it.title.lowercase() }
        3 -> librarySongs.sortedBy { it.durationMs }
        4 -> librarySongs.sortedByDescending { it.durationMs }
        5, 12 -> {
            // Ключ «та же обложка»: своя картинка или хэш встроенной картинки.
            val counts = HashMap<String, Int>()
            librarySongs.forEach { song ->
                val key = coverGroupKey(song)
                counts[key] = (counts[key] ?: 0) + 1
            }
            val bySize = if (settings.trackSort == 12) {
                // «Мало → много»: сначала одиночки, большие группы в конце.
                compareBy<Song> { counts[coverGroupKey(it)] ?: 0 }
            } else {
                // «Много → мало»: самые большие группы обложек сверху.
                compareByDescending<Song> { counts[coverGroupKey(it)] ?: 0 }
            }
            librarySongs.sortedWith(
                bySize.thenBy {
                    val hue = coverColors[it.id] ?: return@thenBy 13
                    if (hue < 0) 12 else hue / 30
                }.thenBy { it.title.lowercase() }
            )
        }
        6 -> librarySongs.sortedByDescending { it.dateAdded }
        7 -> librarySongs.sortedWith(
            compareBy<Song> { if (it.id in favorites) 0 else 1 }
                .thenBy { it.title.lowercase() }
        )
        8 -> librarySongs.sortedWith(
            compareByDescending<Song> { playCounts[it.id] ?: 0 }
                .thenBy { it.title.lowercase() }
        )
        9 -> shuffledOrder.mapNotNull { songsById[it] }
        10 -> librarySongs.sortedWith(
            compareBy<Song> { it.artist.lowercase() }.thenBy { it.title.lowercase() }
        )
        11 -> librarySongs.sortedWith(
            compareBy<Song> { it.album.lowercase() }.thenBy { it.title.lowercase() }
        )
        else -> librarySongs.toList()
    }
    }
    val trackSortOptions = remember {
        listOf(
            0 to R.string.sort_default,
            1 to R.string.sort_title_asc,
            2 to R.string.sort_title_desc,
            3 to R.string.sort_shortest,
            4 to R.string.sort_longest,
            6 to R.string.sort_newest,
            7 to R.string.sort_favorites,
            8 to R.string.sort_played,
            9 to R.string.sort_shuffle
        )
    }
    LaunchedEffect(settings.trackSort) {
        if (settings.trackSort in listOf(5, 10, 11, 12)) {
            settingsStore.setTrackSort(0)
        }
    }

    // --- Группы одинаковых обложек (сортировка «Обложки») ---
    val coverSortActive = settings.trackSort == 5 || settings.trackSort == 12
    val coverGrouped = settings.coverGroupEnabled && coverSortActive
    val coverGroupMode = settings.coverGroupMode
    val mixedGroupLabel = stringResource(R.string.cover_group_mixed)
    // Какие группы раскрыты вручную; по умолчанию крупные свёрнуты.
    val expandedCoverGroups = remember { mutableStateMapOf<String, Boolean>() }
    var coverGroupVersion by remember { mutableIntStateOf(0) }
    val coverEntries: List<SongListEntry> = remember(
        sortedSongs, coverGrouped, coverGroupMode, coverGroupVersion
    ) {
        if (!coverGrouped) {
            emptyList()
        } else {
            sortedSongs.groupBy { coverGroupKey(it) }.flatMap { (key, group) ->
                val header = SongListEntry.Header(
                    key = key,
                    title = coverGroupTitle(group, mixedGroupLabel),
                    subtitle = group.map { it.album.trim() }
                        .distinct()
                        .singleOrNull()
                        ?.takeIf { it.isNotBlank() && !it.equals(group.first().artist.trim(), true) },
                    count = group.size,
                    cover = group.first()
                )
                val expanded = expandedCoverGroups[key] ?: (group.size <= 4)
                when (coverGroupMode) {
                    // A: крупные свёрнуты, тап раскрывает; одиночки — без заголовка.
                    0 -> when {
                        group.size == 1 -> listOf(SongListEntry.Track(group.first()))
                        expanded -> listOf(header) + group.map { SongListEntry.Track(it) }
                        else -> listOf(header)
                    }
                    // C: в списке только группы, песни — на отдельном экране.
                    2 -> listOf(header)
                    // B и D: заголовок + все песни.
                    else -> listOf(header) + group.map { SongListEntry.Track(it) }
                }
            }
        }
    }
    val displayEntries = remember(sortedSongs, coverEntries, coverGrouped) {
        if (coverGrouped) coverEntries else sortedSongs.map { SongListEntry.Track(it) }
    }
    // В режиме «Отдельные экраны» выбирать отдельные песни из общего списка нечем.
    val coverGroupScreens = coverGrouped && coverGroupMode == 2

    // --- Быстрая прокрутка по алфавиту ---
    val scrollerText: (Song) -> String = when (settings.trackSort) {
        10 -> { song -> song.artist }
        11 -> { song -> song.album }
        else -> { song -> song.title }
    }
    val letterIndexes = linkedMapOf<String, Int>()
    sortedSongs.forEachIndexed { index, song ->
        val first = scrollerText(song).trim().firstOrNull()?.uppercaseChar()
        // Русские и латинские буквы — как есть, цифры и символы — в «#».
        val letter = if (first != null && first.isLetter()) first.toString() else "#"
        letterIndexes.getOrPut(letter) { index }
    }
    val scrollerLetters = letterIndexes.keys.toList()
    // На узкой полосе больше ~24 букв не читается — показываем каждую N-ю.
    val scrollerStep = if (scrollerLetters.size > 24) (scrollerLetters.size + 23) / 24 else 1
    val visibleScrollerLetters = scrollerLetters.filterIndexed { index, _ -> index % scrollerStep == 0 }
    // Полоса букв имеет смысл только когда список реально в алфавитном порядке.
    val showLetterScroller = settings.trackSort == 1 || settings.trackSort == 2 ||
        settings.trackSort == 10 || settings.trackSort == 11

    // --- Перетаскивание ---
    val lazyListState = rememberLazyListState()
    // После смены сортировки показываем начало списка, а не середину алфавита.
    var lastSort by rememberSaveable { mutableIntStateOf(settings.trackSort) }
    LaunchedEffect(settings.trackSort) {
        if (settings.trackSort != lastSort) {
            lastSort = settings.trackSort
            lazyListState.scrollToItem(0)
        }
    }
    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // Индексы относятся к видимому списку: ищем песни по id,
        // потому что в полном списке могут быть скрытые папки.
        val fromSong = sortedSongs.getOrNull(from.index)
        val toSong = sortedSongs.getOrNull(to.index)
        if (fromSong != null && toSong != null) {
            val fromIndex = songs.indexOfFirst { it.id == fromSong.id }
            val toIndex = songs.indexOfFirst { it.id == toSong.id }
            if (fromIndex >= 0 && toIndex >= 0) {
                songs.add(toIndex, songs.removeAt(fromIndex))
                repository.save(songs)
            }
        }
    }

    // --- Навигация ---
    val addedSongs = remember(librarySongs) { librarySongs.filter { it.isCustom } }
    var screen by rememberSaveable { mutableStateOf<Screen>(Screen.Songs) }
    val backStack = remember { mutableStateListOf<Screen>() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    fun navigateTo(newScreen: Screen) {
        if (screen == newScreen) return
        if (backStack.lastOrNull() == newScreen) {
            backStack.removeAt(backStack.size - 1)
        } else if (backStack.lastOrNull() != screen) {
            backStack.add(screen)
        }
        screen = newScreen
    }

    fun goBack() {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
            return
        }
        while (backStack.isNotEmpty()) {
            val prev = backStack.removeAt(backStack.size - 1)
            if (prev != screen) {
                screen = prev
                return
            }
        }
        // Безопасный переход назад при пустом стеке: никогда не закрывает приложение на экранах деталей
        screen = when (screen) {
            is Screen.ArtistDetail -> Screen.Artists
            is Screen.AlbumDetail -> Screen.Albums
            is Screen.FolderDetail -> Screen.Folders
            is Screen.CoverGroup -> Screen.Songs
            is Screen.Player -> Screen.Songs
            is Screen.Settings -> Screen.Songs
            is Screen.Stats -> Screen.Songs
            is Screen.Recap -> Screen.Songs
            is Screen.Favorites -> Screen.Songs
            is Screen.Added -> Screen.Songs
            is Screen.Artists -> Screen.Songs
            is Screen.Albums -> Screen.Songs
            is Screen.Folders -> Screen.Songs
            else -> Screen.Songs
        }
    }

    var editingSong by remember { mutableStateOf<Song?>(null) }
    var renamingAlbum by remember { mutableStateOf<Album?>(null) }
    var artistSort by rememberSaveable { mutableIntStateOf(0) }
    var albumSort by rememberSaveable { mutableIntStateOf(0) }
    // Порядок пунктов шторки: перетаскивается за ручку и сохраняется в настройках.
    val drawerOrder = DrawerEntry.ordered(settings.drawerOrder)
    val drawerListState = rememberLazyListState()
    val drawerReorderState = rememberReorderableLazyListState(drawerListState) { from, to ->
        val order = DrawerEntry.ordered(settingsStore.settings.value.drawerOrder).toMutableList()
        if (from.index in order.indices && to.index in order.indices) {
            order.add(to.index, order.removeAt(from.index))
            settingsStore.setDrawerOrder(order.map { it.key })
        }
    }

    BackHandler(enabled = screen !is Screen.Songs || drawerState.isOpen) {
        goBack()
    }

    LaunchedEffect(screen) {
        if (screen !is Screen.Songs) {
            selectionMode = false
            selectedIds = emptySet()
        }
        if (screen is Screen.Recap) {
            playEvents = repository.loadPlayEvents()
            listenedTotalMs = repository.loadListenedTotal().coerceAtLeast(0L)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // По краям шторки — переключение треков назад/вперёд.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { player?.seekToPrevious() }) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            stringResource(R.string.previous),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = currentSong?.title ?: "—",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = { player?.seekToNext() }) {
                        Icon(
                            Icons.Default.SkipNext,
                            stringResource(R.string.next),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    state = drawerListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    itemsIndexed(drawerOrder, key = { _, entry -> entry.key }) { _, entry ->
                        ReorderableItem(drawerReorderState, key = entry.key) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NavigationDrawerItem(
                                    label = { Text(stringResource(entry.labelRes)) },
                                    icon = { Icon(entry.icon, null) },
                                    selected = entry.isSelected(screen),
                                    onClick = {
                                        when (entry) {
                                            DrawerEntry.Random -> {
                                                navigateTo(Screen.Songs)
                                                startRandomPlayback()
                                            }
                                            DrawerEntry.Songs -> navigateTo(Screen.Songs)
                                            DrawerEntry.Favorites -> navigateTo(Screen.Favorites)
                                            DrawerEntry.Added -> navigateTo(Screen.Added)
                                            DrawerEntry.Artists -> navigateTo(Screen.Artists)
                                            DrawerEntry.Albums -> navigateTo(Screen.Albums)
                                            DrawerEntry.Folders -> navigateTo(Screen.Folders)
                                            DrawerEntry.Stats -> navigateTo(Screen.Stats)
                                            DrawerEntry.Recap -> navigateTo(Screen.Recap)
                                            DrawerEntry.Settings -> navigateTo(Screen.Settings)
                                        }
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (settings.drawerEditable) {
                                    Icon(
                                        Icons.Default.DragHandle,
                                        contentDescription = stringResource(R.string.reorder),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .draggableHandle()
                                    )
                                }
                            }
                        }
                    }
                }
                if (settings.exclusiveTheme == 1) {
                    // Concept 1: VIPERR Archive Gothic - Lilac Kai Angel from album cover
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp, top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_kai_angel),
                            contentDescription = "Kai Angel",
                            modifier = Modifier
                                .size(95.dp)
                                .alpha(0.9f),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "✦ VIPERR ARCHIVE ✦",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            ),
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    ) {
        CompositionLocalProvider(
            LocalRoundCovers provides settings.roundCovers,
            LocalCompactRows provides settings.compactRows
        ) {
        if (screen is Screen.Player) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                PlayerScreen(
                    player = player,
                    imageLoader = imageLoader,
                    favoriteSongIds = favorites,
                    onToggleFavorite = ::toggleFavorite,
                    songsUntilStop = songsUntilStop.takeIf { it > 0 },
                    onSongsUntilStopChange = { count ->
                        songsUntilStop = count ?: 0
                        PlaybackTimers.setSongsUntilStop(context, count ?: 0)
                        if (count != null) {
                            sleepEndAt = 0L
                            PlaybackTimers.setSleepEndAt(context, 0L)
                        }
                    },
                    sleepTimerEndAt = sleepEndAt.takeIf { it > 0 },
                    onSleepTimerChange = { endAt ->
                        sleepEndAt = endAt ?: 0L
                        PlaybackTimers.setSleepEndAt(context, endAt ?: 0L)
                        if (endAt != null) {
                            songsUntilStop = 0
                            PlaybackTimers.setSongsUntilStop(context, 0)
                        }
                    },
                    onOpenQueue = { showQueue = true },
                    coverRotation = settings.coverRotation,
                    rotateBackground = settings.backgroundRotation,
                    backgroundBlur = settings.playerBackgroundBlur,
                    onClose = { goBack() },
                    onOpenArtist = { artist ->
                        if (backStack.isNotEmpty() && backStack.last() is Screen.Player) {
                            backStack.removeAt(backStack.size - 1)
                        }
                        navigateTo(Screen.ArtistDetail(artist))
                    },
                    onOpenAlbum = { albumName ->
                        if (backStack.isNotEmpty() && backStack.last() is Screen.Player) {
                            backStack.removeAt(backStack.size - 1)
                        }
                        navigateTo(Screen.AlbumDetail(albumName))
                    }
                )
            }
        } else {
            Scaffold(
                topBar = {
                    AppTopBar(
                        screen = screen,
                        trackCount = if (screen is Screen.Added) addedSongs.size else librarySongs.size,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onBack = { goBack() }
                    )
                },
                floatingActionButton = {
                    if (screen is Screen.Songs || screen is Screen.Added) {
                        FloatingActionButton(onClick = {
                            songPickerOpen = true
                            songPickerLauncher.launch(arrayOf("audio/*"))
                        }) {
                            Icon(Icons.Default.Add, stringResource(R.string.add_song))
                        }
                    }
                },
                bottomBar = {
                    // Без текущего трека мини-плеер не показываем: иначе при запуске
                    // висит пустая полоса с «0:00 / 0:00» и кнопками.
                    if (player != null && currentSong != null) {
                        BottomControlBar(
                            isPlaying = isPlaying,
                            shuffleEnabled = shuffleEnabled,
                            repeatMode = repeatMode,
                            currentPosition = currentPosition,
                            duration = duration,
                            songTitle = currentSong?.title,
                            onTitleClick = {
                                if (currentSong != null) {
                                    navigateTo(Screen.Player)
                                }
                            },
                            onPlayPause = { if (isPlaying) player.pause() else player.play() },
                            onNext = { player.seekToNext() },
                            onPrevious = { player.seekToPrevious() },
                            onSeek = { position ->
                    player.seekTo(position)
                    seekTarget = position
                    currentPosition = position
                },
                            onToggleShuffle = { player.shuffleModeEnabled = !shuffleEnabled },
                            onCycleRepeat = { player.repeatMode = nextRepeatMode(repeatMode) },
                            onScrubbingChange = { isSeeking = it }
                        )
                    }
                }
            ) { padding ->
                if (samplingTotal > 0) {
                    LinearProgressIndicator(
                        progress = { samplingDone.toFloat() / samplingTotal.coerceAtLeast(1) },
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxWidth()
                    )
                }
                when (val current = screen) {
                    is Screen.Songs -> if (!hasStoragePermission) {
                        PermissionRequiredScreen(
                            modifier = Modifier.padding(padding),
                            onGrant = {
                                val permissions = buildList {
                                    add(requiredStoragePermission())
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                permissionLauncher.launch(permissions.toTypedArray())
                            },
                            onOpenSettings = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        )
                                    )
                                }
                            }
                        )
                    } else Column(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    if (it.isNotBlank() && selectionMode) {
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text(stringResource(R.string.search_hint)) },
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                singleLine = true
                            )
                            if (visibleSongs == null && !selectionMode && !coverGroupScreens) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    showMenuIndex = -1
                                    selectionMode = true
                                }) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        stringResource(R.string.select_songs)
                                    )
                                }
                            }
                            if (coverSortActive && !selectionMode &&
                                settings.coverGroupButtonVisible
                            ) {
                                IconButton(
                                    onClick = {
                                        settingsStore.setCoverGroupEnabled(
                                            !settings.coverGroupEnabled
                                        )
                                    }
                                ) {
                                    Icon(
                                        if (settings.coverGroupEnabled) {
                                            Icons.Default.Layers
                                        } else {
                                            Icons.Default.LayersClear
                                        },
                                        stringResource(
                                            if (settings.coverGroupEnabled) {
                                                R.string.cover_group_toggle_on
                                            } else {
                                                R.string.cover_group_toggle_off
                                            }
                                        )
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { sortMenuExpanded = true }) {
                                    Icon(Icons.AutoMirrored.Filled.Sort, stringResource(R.string.sort))
                                }
                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false },
                                    modifier = Modifier.widthIn(min = 190.dp, max = 250.dp)
                                ) {
                                    trackSortOptions.forEach { (index, labelRes) ->
                                        val isSelected = (index == settings.trackSort)
                                        DropdownMenuItem(
                                            modifier = Modifier.height(38.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                            text = {
                                                Text(
                                                    text = stringResource(labelRes),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            trailingIcon = if (isSelected) {
                                                {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                settingsStore.setTrackSort(index)
                                                sortMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (selectionMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.selected_count, selectedIds.size),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                IconButton(
                                    onClick = {
                                        selectedIds = if (selectedIds.size == sortedSongs.size) {
                                            emptySet()
                                        } else {
                                            sortedSongs.map { it.id }.toSet()
                                        }
                                    },
                                    enabled = sortedSongs.isNotEmpty(),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.Check, stringResource(R.string.select_all))
                                }
                                IconButton(
                                    onClick = { albumPickerForSelection = true },
                                    enabled = selectedIds.isNotEmpty(),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Album,
                                        stringResource(R.string.add_selected_to_album)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        shareSongs(librarySongs.filter { it.id in selectedIds })
                                    },
                                    enabled = selectedIds.isNotEmpty(),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        stringResource(R.string.share_selected)
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDeleteSelected = true },
                                    enabled = selectedIds.isNotEmpty(),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        stringResource(R.string.delete_selected),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        stringResource(R.string.close_selection)
                                    )
                                }
                            }
                        }
                        if (visibleSongs == null) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                LazyColumn(
                                    state = lazyListState,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    itemsIndexed(
                                        displayEntries,
                                        key = { _, entry ->
                                            when (entry) {
                                                is SongListEntry.Header -> "g:" + entry.key
                                                is SongListEntry.Track -> entry.song.id
                                            }
                                        }
                                    ) { index, entry ->
                                        when (entry) {
                                            is SongListEntry.Header -> CoverGroupHeader(
                                                cover = entry.cover,
                                                title = entry.title,
                                                subtitle = entry.subtitle,
                                                count = entry.count,
                                                imageLoader = imageLoader,
                                                mode = coverGroupMode,
                                                expanded = expandedCoverGroups[entry.key]
                                                    ?: (entry.count <= 4),
                                                onClick = {
                                                    when (coverGroupMode) {
                                                        0 -> {
                                                            expandedCoverGroups[entry.key] =
                                                                !(expandedCoverGroups[entry.key]
                                                                    ?: (entry.count <= 4))
                                                            coverGroupVersion++
                                                        }
                                                        2 -> navigateTo(Screen.CoverGroup(
                                                            entry.key,
                                                            entry.title
                                                        ))
                                                    }
                                                }
                                            )

                                            is SongListEntry.Track -> {
                                                val song = entry.song
                                                ReorderableItem(
                                                    reorderableState,
                                                    key = song.id
                                                ) { isDragging ->
                                                    SongRow(
                                                        song = song,
                                                        isDragging = isDragging,
                                                        menuExpanded = showMenuIndex == index,
                                                        imageLoader = imageLoader,
                                                        isFavorite = song.id in favorites,
                                                        isSelected = song.id in selectedIds,
                                                        selectionMode = selectionMode,
                                                        showDragHandle = settings.trackSort == 0 &&
                                                            !selectionMode,
                                                        showArtist = coverGroupMode != 3,
                                                        onClick = { playSong(sortedSongs, song) },
                                                        onToggleSelection = {
                                                            selectedIds = if (song.id in selectedIds) {
                                                                selectedIds - song.id
                                                            } else {
                                                                selectedIds + song.id
                                                            }
                                                        },
                                                        onLongClick = { showMenuIndex = index },
                                                        onDismissMenu = { showMenuIndex = -1 },
                                                        onEdit = {
                                                            showMenuIndex = -1
                                                            editingSong = song
                                                        },
                                                        onDelete = {
                                                            showMenuIndex = -1
                                                            pendingDeleteId = song.id
                                                        },
                                                        onToggleFavorite = {
                                                            toggleFavorite(song.id)
                                                        },
                                                        onShare = { shareSong(song) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (showLetterScroller) {
                                    FastScroller(
                                        listState = lazyListState,
                                        letters = visibleScrollerLetters,
                                        indexOfLetter = { letterIndexes[it] },
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .width(28.dp)
                                            .padding(vertical = 8.dp)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(visibleSongs, key = { _, song -> song.id }) { _, song ->
                                    SimpleSongRow(
                                        song = song,
                                        imageLoader = imageLoader,
                                        isFavorite = song.id in favorites,
                                        onToggleFavorite = { toggleFavorite(song.id) },
                                        onClick = { playSong(librarySongs, song) },
                                        onShare = { shareSong(song) },
                                        onDelete = { pendingDeleteId = song.id },
                                        onEdit = { editingSong = song }
                                    )
                                }
                            }
                        }
                    }

                    is Screen.Favorites -> {
                        val favoriteSongs = librarySongs.filter { it.id in favorites }
                        if (favoriteSongs.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.favorites_empty),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                            ) {
                                itemsIndexed(favoriteSongs, key = { _, song -> song.id }) { _, song ->
                                    SimpleSongRow(
                                        song = song,
                                        imageLoader = imageLoader,
                                        isFavorite = true,
                                        onToggleFavorite = { toggleFavorite(song.id) },
                                        onClick = { playSong(favoriteSongs, song) },
                                        onShare = { shareSong(song) },
                                        onDelete = { pendingDeleteId = song.id },
                                        onEdit = { editingSong = song }
                                    )
                                }
                            }
                        }
                    }

                    is Screen.Added -> {
                        if (addedSongs.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.added_empty),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                            ) {
                                itemsIndexed(addedSongs, key = { _, song -> song.id }) { _, song ->
                                    SimpleSongRow(
                                        song = song,
                                        imageLoader = imageLoader,
                                        isFavorite = song.id in favorites,
                                        onToggleFavorite = { toggleFavorite(song.id) },
                                        onClick = { playSong(addedSongs, song) },
                                        onShare = { shareSong(song) },
                                        onDelete = { pendingDeleteId = song.id },
                                        onEdit = { editingSong = song }
                                    )
                                }
                            }
                        }
                    }

                    is Screen.Artists -> ArtistsScreen(
                        artists = artistsList,
                        imageLoader = imageLoader,
                        modifier = Modifier.padding(padding),
                        artistSort = artistSort,
                        onArtistSortChange = { artistSort = it },
                        onOpenArtist = {
                            navigateTo(Screen.ArtistDetail(it.artist))
                        },
                        onOpenSettings = { navigateTo(Screen.Settings) },
                        onShareArtist = { shareAlbumTarget = it }
                    )

                    is Screen.ArtistDetail -> {
                        val matchingSongs = remember(current.artist, librarySongs) {
                            librarySongs.filter { song ->
                                val parts = splitArtists(song.artist)
                                parts.any { it.equals(current.artist, ignoreCase = true) }
                                    || song.artist.equals(current.artist, ignoreCase = true)
                            }
                        }
                        val artistAlbum = remember(current.artist, matchingSongs) {
                            if (matchingSongs.isNotEmpty()) Album(current.artist, matchingSongs) else null
                        }

                        if (artistAlbum != null) {
                            AlbumDetailScreen(
                                album = artistAlbum,
                                imageLoader = imageLoader,
                                modifier = Modifier.padding(padding),
                                favorites = favorites,
                                onPlay = { song -> playSong(artistAlbum.songs, song) },
                                onToggleFavorite = ::toggleFavorite,
                                onShare = ::shareSong,
                                onDelete = { song -> pendingDeleteId = song.id },
                                onEdit = { song -> editingSong = song }
                            )
                        } else {
                            LaunchedEffect(current.artist) { goBack() }
                        }
                    }

                    is Screen.Albums -> AlbumsScreen(
                        albums = albumsList,
                        imageLoader = imageLoader,
                        modifier = Modifier.padding(padding),
                        albumSort = albumSort,
                        onAlbumSortChange = { albumSort = it },
                        onOpenAlbum = {
                            navigateTo(Screen.AlbumDetail(it.albumName ?: it.artist))
                        },
                        onRenameAlbum = { renamingAlbum = it },
                        onCreateAlbum = { showCreateAlbum = true },
                        onCreateFromArchive = {
                            archivePickerLauncher.launch(
                                arrayOf(
                                    "application/zip",
                                    "application/x-zip-compressed",
                                    "application/x-rar-compressed",
                                    "application/vnd.rar",
                                    "application/x-7z-compressed",
                                    "application/octet-stream"
                                )
                            )
                        },
                        onChangeAlbumCover = { album ->
                            customAlbums.firstOrNull { it.name.equals(album.albumName ?: album.artist, ignoreCase = true) }?.let { target ->
                                pendingAlbumCoverChange = target
                                albumCoverPickerLauncher.launch(arrayOf("image/*"))
                            }
                        },
                        onDeleteAlbum = { album ->
                            customAlbums.firstOrNull { it.name.equals(album.albumName ?: album.artist, ignoreCase = true) }?.let {
                                pendingDeleteAlbum = it
                            }
                        },
                        onShareAlbum = { shareAlbumTarget = it }
                    )

                    is Screen.AlbumDetail -> {
                        val albumRelease = albumsList.firstOrNull {
                            (it.albumName ?: it.artist).equals(current.albumName, ignoreCase = true)
                        } ?: run {
                            val matchingSongs = librarySongs.filter {
                                (it.album.trim().ifBlank { "Новый альбом" }).equals(current.albumName, ignoreCase = true)
                            }
                            if (matchingSongs.isNotEmpty()) {
                                Album(
                                    artist = resolveAlbumArtist(matchingSongs, context.getString(R.string.various_artists)),
                                    songs = matchingSongs,
                                    albumName = current.albumName,
                                    coverUri = resolveAlbumCover(matchingSongs, coverHashes = coverHashes)?.toString()
                                )
                            } else null
                        }

                        if (albumRelease != null) {
                            val customIndex = customAlbums.indexOfFirst {
                                it.name.equals(albumRelease.albumName ?: albumRelease.artist, ignoreCase = true)
                            }
                            AlbumDetailScreen(
                                album = albumRelease,
                                imageLoader = imageLoader,
                                modifier = Modifier.padding(padding),
                                favorites = favorites,
                                onPlay = { song -> playSong(albumRelease.songs, song) },
                                onToggleFavorite = ::toggleFavorite,
                                onShare = ::shareSong,
                                onDelete = { song -> pendingDeleteId = song.id },
                                onEdit = { song -> editingSong = song },
                                onRenameAlbum = { renamingAlbum = albumRelease },
                                onAddTracks = {
                                    val target = customAlbums.getOrNull(customIndex)
                                        ?: CustomAlbum(name = albumRelease.albumName ?: albumRelease.artist, songIds = albumRelease.songs.map { it.id })
                                    addToAlbumTarget = target
                                }
                            )
                        } else {
                            LaunchedEffect(current.albumName) { goBack() }
                        }
                    }

                    is Screen.CoverGroup -> {
                        val groupSongs = remember(current.key, sortedSongs) {
                            sortedSongs.filter { coverGroupKey(it) == current.key }
                        }
                        CoverGroupScreen(
                            songs = groupSongs,
                            imageLoader = imageLoader,
                            favorites = favorites,
                            modifier = Modifier.padding(padding),
                            onPlay = { song -> playSong(groupSongs, song) },
                            onToggleFavorite = ::toggleFavorite,
                            onShare = ::shareSong,
                            onDelete = { song -> pendingDeleteId = song.id },
                            onEdit = { song -> editingSong = song }
                        )
                    }

                    is Screen.Folders -> FoldersScreen(
                        songs = songs.toList(),
                        hiddenFolders = hiddenFolders,
                        modifier = Modifier.padding(padding),
                        onOpen = { navigateTo(Screen.FolderDetail(it)) },
                        onHide = { path ->
                            settingsStore.setHiddenFolders(hiddenFolders + path)
                        },
                        onShow = { path ->
                            settingsStore.setHiddenFolders(hiddenFolders - path)
                        }
                    )

                    is Screen.FolderDetail -> {
                        val folderSongs = songs.filter {
                            it.relativePath.trimEnd('/') == current.path
                        }
                        if (folderSongs.isEmpty()) {
                            Text(
                                text = stringResource(R.string.folder_empty),
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                                    .padding(32.dp),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .padding(padding)
                                    .fillMaxSize()
                            ) {
                                items(folderSongs, key = { it.id }) { song ->
                                    SimpleSongRow(
                                        song = song,
                                        imageLoader = imageLoader,
                                        isFavorite = song.id in favorites,
                                        onToggleFavorite = { toggleFavorite(song.id) },
                                        onClick = { playSong(folderSongs, song) },
                                        onShare = { shareSong(song) },
                                        onDelete = { pendingDeleteId = song.id },
                                        onEdit = { editingSong = song }
                                    )
                                }
                            }
                        }
                    }

                    is Screen.Stats -> StatsScreen(
                        songs = librarySongs,
                        favoritesCount = librarySongs.count { it.id in favorites },
                        playCounts = playCounts,
                        historyIds = historyIds,
                        modifier = Modifier.padding(padding),
                        onPlaySong = { song -> playSong(librarySongs, song) },
                        onOpenArtist = { artist ->
                            navigateTo(Screen.ArtistDetail(artist))
                        }
                    )

                    is Screen.Recap -> RecapScreen(
                        songs = librarySongs,
                        playEvents = playEvents,
                        playCounts = playCounts,
                        listenedTotalMs = listenedTotalMs,
                        modifier = Modifier.padding(padding),
                        onOpenSong = { song -> playSong(librarySongs, song) },
                        onOpenArtist = { artist ->
                            navigateTo(Screen.ArtistDetail(artist))
                        },
                        onOpenAlbum = { albumName ->
                            navigateTo(Screen.AlbumDetail(albumName))
                        }
                    )

                    is Screen.Settings -> SettingsScreen(
                        settings = settings,
                        appVersion = appVersion,
                        updatedFrom = updatedFrom,
                        previewArtwork = currentSong?.customCover ?: currentSong?.uri
                            ?: player?.currentMediaItem?.mediaMetadata?.artworkUri,
                        imageLoader = imageLoader,
                        modifier = Modifier.padding(padding),
                        onExclusiveThemeChange = settingsStore::setExclusiveTheme,
                        onAutoAlbumsChange = settingsStore::setAutoAlbums,
                        onMinSongsChange = settingsStore::setMinSongsForAlbum,
                        onDynamicColorChange = settingsStore::setDynamicColor,
                        onDarkModeChange = settingsStore::setDarkMode,
                        onAutoDeleteDuplicatesChange = settingsStore::setAutoDeleteDuplicates,
                        onAutoDeleteDownloadsDuplicatesChange = settingsStore::setAutoDeleteDownloadsDuplicates,
                        onPauseOnOtherAudioChange = settingsStore::setPauseOnOtherAudio,
                        onPauseOnHeadphonesUnplugChange = settingsStore::setPauseOnHeadphonesUnplug,
                        onFadeOutMsChange = settingsStore::setFadeOutMs,
                        onFunRandomModeChange = settingsStore::setFunRandomMode,
                        onWheelVariantChange = settingsStore::setWheelVariant,
                        onResumeOnFocusGainChange = settingsStore::setResumeOnFocusGain,
                        onWheelSpeedPercentChange = settingsStore::setWheelSpeedPercent,
                        onResumeLongTracksChange = settingsStore::setResumeLongTracks,
                        onDrawerEditableChange = settingsStore::setDrawerEditable,
                        onAccentHueChange = settingsStore::setAccentHue,
                        onCrossfadeMsChange = settingsStore::setCrossfadeMs,
                        onCoverRotationChange = settingsStore::setCoverRotation,
                        onBackgroundRotationChange = settingsStore::setBackgroundRotation,
                        onPlayerBackgroundBlurChange = settingsStore::setPlayerBackgroundBlur,
                        onSoundProfileChange = settingsStore::setSoundProfile,
                        onVolumeBalanceChange = settingsStore::setVolumeBalance,
                        onTargetLoudnessDbChange = settingsStore::setTargetLoudnessDb,
                        onMinTrackSecondsChange = settingsStore::setMinTrackSeconds,
                        onRoundCoversChange = settingsStore::setRoundCovers,
                        onCompactRowsChange = settingsStore::setCompactRows,
                        onCoverGroupModeChange = settingsStore::setCoverGroupMode,
                        onTitleMarqueeSpeedChange = settingsStore::setTitleMarqueeSpeed,
                        onCoverGroupButtonVisibleChange = settingsStore::setCoverGroupButtonVisible,
                        onCheckUpdatesChange = settingsStore::setCheckUpdates,                        onUpdateRepoChange = settingsStore::setUpdateRepo,
                        onCheckNow = { runUpdateCheck(manual = true) },
                        onExportBackup = { backupExportLauncher.launch("music-backup.json") },
                        onImportBackup = { showImportConfirm = true }
                    )

                    is Screen.Player -> Unit
                }
            }
        }
        }
    }

    if (showQueue && player != null) {
        QueueSheet(player = player, onDismiss = { showQueue = false })
    }

    if (pendingDeleteSelected) {
        AlertDialog(
            onDismissRequest = { pendingDeleteSelected = false },
            title = { Text(stringResource(R.string.delete_selected_title)) },
            text = {
                Text(stringResource(R.string.delete_selected_message, selectedIds.size))
            },
            confirmButton = {
                TextButton(onClick = { deleteSelectedSongs() }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSelected = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (albumPickerForSelection) {
        AlertDialog(
            onDismissRequest = { albumPickerForSelection = false },
            title = { Text(stringResource(R.string.add_to_album_title)) },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    TextButton(onClick = {
                        albumPickerForSelection = false
                        createAlbumPreselected = selectedIds
                        selectionMode = false
                        selectedIds = emptySet()
                    }) {
                        Text(stringResource(R.string.new_album))
                    }
                    val selectableAlbums = albumsList.filter {
                        !it.albumName.equals("Новый альбом", ignoreCase = true)
                    }
                    selectableAlbums.forEach { album ->
                        val albumName = album.albumName ?: album.artist
                        TextButton(onClick = {
                            val targetName = albumName.trim()
                            val meta = repository.loadCustomMetadata().toMutableMap()
                            selectedIds.forEach { id ->
                                val existing = meta[id]
                                meta[id] = (existing ?: SongCustomMeta(
                                    title = librarySongs.firstOrNull { it.id == id }?.title,
                                    artist = librarySongs.firstOrNull { it.id == id }?.artist
                                )).copy(album = targetName)
                            }
                            repository.saveCustomMetadata(meta)

                            val customIndex = customAlbums.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
                            if (customIndex >= 0) {
                                val updated = customAlbums[customIndex].copy(
                                    songIds = (customAlbums[customIndex].songIds + selectedIds).distinct()
                                )
                                customAlbums = customAlbums.toMutableList().also {
                                    it[customIndex] = updated
                                }
                            } else {
                                customAlbums = customAlbums + CustomAlbum(targetName, selectedIds.toList())
                            }
                            repository.saveCustomAlbums(customAlbums)
                            songs.clear()
                            songs.addAll(repository.loadAll())

                            albumPickerForSelection = false
                            selectionMode = false
                            selectedIds = emptySet()
                        }) {
                            Text(albumName)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { albumPickerForSelection = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text(stringResource(R.string.backup_import_confirm_title)) },
            text = { Text(stringResource(R.string.backup_import_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showImportConfirm = false
                    backupImportLauncher.launch(
                        arrayOf("application/json", "text/plain")
                    )
                }) {
                    Text(stringResource(R.string.backup_import))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (isImportingArchive) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.archive_importing))
                }
            }
        )
    }

    albumCoverToApply?.let { (album, uri) ->
        AlertDialog(
            onDismissRequest = { albumCoverToApply = null },
            title = { Text(stringResource(R.string.album_cover_dialog_title)) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = applyAlbumCoverToAll,
                        onCheckedChange = { applyAlbumCoverToAll = it }
                    )
                    Text(stringResource(R.string.album_cover_apply_all))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (applyAlbumCoverToAll) {
                        val ids = album.songIds.toSet()
                        var changed = false
                        songs.forEachIndexed { index, song ->
                            if (song.id in ids && song.customCover != uri) {
                                songs[index] = song.copy(customCover = uri)
                                coverPresence = coverPresence + (song.id to true)
                                changed = true
                            }
                        }
                        if (changed) {
                            repository.saveCoverPresence(coverPresence)
                            repository.save(songs)
                        }
                    }
                    albumCoverToApply = null
                }) {
                    Text(stringResource(R.string.album_cover_apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { albumCoverToApply = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    updateInfo?.let { info ->
        AlertDialog(
            onDismissRequest = {
                dismissedUpdateTag = info.tag
                updateInfo = null
            },
            title = { Text(stringResource(R.string.update_available_title, info.version)) },
            text = {
                Column {
                    if (info.notes.isNotBlank()) {
                        Text(
                            text = info.notes.take(600),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    updateInfo = null
                    isDownloadingUpdate = true
                    scope.launch {
                        val result = runCatching { UpdateChecker.download(context, info) }
                        isDownloadingUpdate = false
                        result.onSuccess { file ->
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(uri, "application/vnd.android.package-archive")
                                addFlags(
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                        Intent.FLAG_ACTIVITY_NEW_TASK
                                )
                            }
                            runCatching { context.startActivity(intent) }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        R.string.update_install_failed,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }.onFailure { error ->
                            Toast.makeText(
                                context,
                                error.message ?: context.getString(R.string.update_check_failed),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }) {
                    Text(stringResource(R.string.update_install))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dismissedUpdateTag = info.tag
                    updateInfo = null
                }) {
                    Text(stringResource(R.string.update_later))
                }
            }
        )
    }

    if (isDownloadingUpdate) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.update_downloading))
                }
            }
        )
    }

    shareAlbumTarget?.let { album ->
        AlertDialog(
            onDismissRequest = { shareAlbumTarget = null },
            title = { Text(stringResource(R.string.archive_format_title)) },
            text = {
                Column {
                    TextButton(onClick = {
                        shareAlbumTarget = null
                        shareAlbumArchive(album, AlbumArchiveFormat.Zip)
                    }) {
                        Text(stringResource(R.string.archive_format_zip))
                    }
                    TextButton(onClick = {
                        shareAlbumTarget = null
                        shareAlbumArchive(album, AlbumArchiveFormat.SevenZip)
                    }) {
                        Text(stringResource(R.string.archive_format_7z))
                    }
                    TextButton(onClick = {
                        shareAlbumTarget = null
                        Toast.makeText(context, R.string.rar_not_supported, Toast.LENGTH_LONG).show()
                    }) {
                        Text(stringResource(R.string.archive_format_rar))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { shareAlbumTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (isPackingAlbum) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.packing_album))
                }
            }
        )
    }

    songs.firstOrNull { it.id == pendingDeleteId }?.let { candidate ->
        DeleteSongDialog(
            title = candidate.title,
            onConfirm = {
                pendingDeleteId = -1L
                deleteSongs(listOf(candidate))
            },
            onDismiss = { pendingDeleteId = -1L }
        )
    }

    if (pendingDuplicates.isNotEmpty()) {
        DuplicatesDialog(
            title = stringResource(R.string.duplicates_found_title),
            message = stringResource(R.string.duplicates_found_message, pendingDuplicates.size),
            songs = pendingDuplicates,
            onDelete = { targets ->
                deleteSongs(targets)
                pendingDuplicates = emptyList()
            },
            onDismiss = { pendingDuplicates = emptyList() }
        )
    }

    if (pendingDownloadsDuplicates.isNotEmpty()) {
        DuplicatesDialog(
            title = stringResource(R.string.downloads_duplicates_found_title),
            message = stringResource(
                R.string.downloads_duplicates_found_message,
                pendingDownloadsDuplicates.size
            ),
            songs = pendingDownloadsDuplicates,
            onDelete = { targets ->
                deleteSongs(targets)
                pendingDownloadsDuplicates = emptyList()
            },
            onDismiss = { pendingDownloadsDuplicates = emptyList() }
        )
    }

    if (showCreateAlbum || createAlbumPreselected.isNotEmpty()) {
        SongPickerDialog(
            title = stringResource(R.string.create_album_title),
            songs = librarySongs.toList(),
            initialSelectedIds = createAlbumPreselected,
            existingNames = (customAlbums.map { it.name.trim().lowercase() } + albumsList.mapNotNull { it.albumName?.trim()?.lowercase() }).toSet(),
            showNameField = true,
            confirmLabel = stringResource(R.string.create),
            onDismiss = {
                showCreateAlbum = false
                createAlbumPreselected = emptySet()
            },
            onConfirm = { name, ids ->
                val albumName = name.trim().ifBlank { "Новый альбом" }
                val meta = repository.loadCustomMetadata().toMutableMap()
                ids.forEach { id ->
                    val existing = meta[id]
                    meta[id] = (existing ?: SongCustomMeta(
                        title = librarySongs.firstOrNull { it.id == id }?.title,
                        artist = librarySongs.firstOrNull { it.id == id }?.artist
                    )).copy(album = albumName)
                }
                repository.saveCustomMetadata(meta)

                customAlbums = customAlbums.filterNot { it.name.equals(albumName, ignoreCase = true) } + CustomAlbum(albumName, ids)
                repository.saveCustomAlbums(customAlbums)
                songs.clear()
                songs.addAll(repository.loadAll())
                showCreateAlbum = false
                createAlbumPreselected = emptySet()
                selectionMode = false
                selectedIds = emptySet()
            }
        )
    }

    addToAlbumTarget?.let { target ->
        val targetName = target.name.trim().ifBlank { "Новый альбом" }
        SongPickerDialog(
            title = stringResource(R.string.add_to_album_title),
            songs = librarySongs.toList(),
            excludeIds = librarySongs.filter {
                (it.album.trim().ifBlank { "Новый альбом" }).equals(targetName, ignoreCase = true)
            }.map { it.id }.toSet(),
            confirmLabel = stringResource(R.string.add),
            onDismiss = { addToAlbumTarget = null },
            onConfirm = { _, ids ->
                val meta = repository.loadCustomMetadata().toMutableMap()
                ids.forEach { id ->
                    val existing = meta[id]
                    meta[id] = (existing ?: SongCustomMeta(
                        title = librarySongs.firstOrNull { it.id == id }?.title,
                        artist = librarySongs.firstOrNull { it.id == id }?.artist
                    )).copy(album = targetName)
                }
                repository.saveCustomMetadata(meta)

                val updated = target.copy(songIds = (target.songIds + ids).distinct())
                val index = customAlbums.indexOfFirst { it.name.equals(targetName, ignoreCase = true) }
                if (index >= 0) {
                    customAlbums = customAlbums.toMutableList().also { it[index] = updated }
                } else {
                    customAlbums = customAlbums + updated
                }
                repository.saveCustomAlbums(customAlbums)
                songs.clear()
                songs.addAll(repository.loadAll())
                addToAlbumTarget = null
            }
        )
    }

    if (showWheel) {
        FortuneWheelOverlay(
            candidates = wheelCandidates,
            onDismiss = { showWheel = false },
            onWin = { winner ->
                playRandomFlow(winner)
                showWheel = false
            },
            speedMultiplier = settings.wheelSpeedPercent / 100f,
            friction = 0.962f + (settings.wheelSpeedPercent - 50) / 250f * 0.026f,
            variant = settings.wheelVariant
        )
    }

    pendingDeleteAlbum?.let { album ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAlbum = null },
            title = { Text(stringResource(R.string.delete_album_title)) },
            text = { Text(stringResource(R.string.delete_album_message, album.name)) },
            confirmButton = {
                TextButton(onClick = {
                    val albumToDelete = album
                    val meta = repository.loadCustomMetadata().toMutableMap()
                    librarySongs.filter {
                        (it.album.trim().ifBlank { "Новый альбом" }).equals(albumToDelete.name.trim(), ignoreCase = true)
                    }.forEach { s ->
                        val existing = meta[s.id]
                        meta[s.id] = (existing ?: SongCustomMeta(
                            title = s.title,
                            artist = s.artist
                        )).copy(album = "Новый альбом")
                    }
                    repository.saveCustomMetadata(meta)

                    customAlbums = customAlbums.filterNot { it.name.equals(albumToDelete.name, ignoreCase = true) }
                    repository.saveCustomAlbums(customAlbums)
                    songs.clear()
                    songs.addAll(repository.loadAll())
                    pendingDeleteAlbum = null
                    navigateTo(Screen.Albums)
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAlbum = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    editingSong?.let { song ->
        EditTrackDialog(
            song = song,
            existingArtists = existingArtists,
            existingAlbums = existingAlbums,
            imageLoader = imageLoader,
            onDismiss = { editingSong = null },
            onSave = { title, artist, album, coverUri, resetCover ->
                val targetAlbum = album.trim().ifBlank { "Новый альбом" }
                repository.updateSongMetadata(
                    songId = song.id,
                    title = title,
                    artist = artist,
                    album = targetAlbum,
                    customCover = coverUri,
                    resetCover = resetCover
                )
                customAlbums = customAlbums.map { alb ->
                    if (alb.name.equals(targetAlbum, ignoreCase = true)) {
                        alb.copy(songIds = (alb.songIds + song.id).distinct())
                    } else {
                        alb.copy(songIds = alb.songIds - song.id)
                    }
                }
                repository.saveCustomAlbums(customAlbums)
                songs.clear()
                songs.addAll(repository.loadAll())
                editingSong = null
            }
        )
    }

    renamingAlbum?.let { album ->
        RenameAlbumDialog(
            currentName = album.albumName ?: album.artist,
            onDismiss = { renamingAlbum = null },
            onConfirm = { newName ->
                val oldName = album.albumName ?: album.artist
                val customIndex = customAlbums.indexOfFirst { it.name.equals(oldName, ignoreCase = true) }
                if (customIndex >= 0) {
                    val updated = customAlbums[customIndex].copy(name = newName)
                    customAlbums = customAlbums.toMutableList().also { it[customIndex] = updated }
                    repository.saveCustomAlbums(customAlbums)
                }
                repository.renameAlbum(oldName, newName, album.songs)
                songs.clear()
                songs.addAll(repository.loadAll())
                renamingAlbum = null
            }
        )
    }
}

/** Имя альбома, которого ещё нет: «Имя», «Имя (2)», ... */
private fun uniqueAlbumName(base: String, existing: List<String>): String {
    if (existing.none { it.equals(base, ignoreCase = true) }) return base
    var index = 2
    while (existing.any { it.equals("$base ($index)", ignoreCase = true) }) index++
    return "$base ($index)"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
    screen: Screen,
    trackCount: Int,
    onMenuClick: () -> Unit,
    onBack: () -> Unit
) {
    when (screen) {
        is Screen.Songs -> CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.my_music), fontWeight = FontWeight.Bold)
                    Text(
                        text = pluralStringResource(R.plurals.tracks_count, trackCount, trackCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            },
            actions = {
                if (isViperrTheme()) {
                    Image(
                        painter = painterResource(R.drawable.ic_9mice_logo),
                        contentDescription = "9M",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(34.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        )

        is Screen.Artists -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_artists), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.ArtistDetail -> CenterAlignedTopAppBar(
            title = {
                MarqueeText(
                    text = screen.artist,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )

        is Screen.Albums -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_albums), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.Favorites -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_favorites), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.Added -> CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.menu_added), fontWeight = FontWeight.Bold)
                    Text(
                        text = pluralStringResource(R.plurals.tracks_count, trackCount, trackCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.Folders -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_folders), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.FolderDetail -> CenterAlignedTopAppBar(
            title = {
                Text(
                    text = screen.path.substringAfterLast('/').ifBlank { screen.path },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )

        is Screen.Stats -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_stats), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.Recap -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_recap), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.Settings -> CenterAlignedTopAppBar(
            title = { Text(stringResource(R.string.menu_settings), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, stringResource(R.string.menu))
                }
            }
        )

        is Screen.AlbumDetail -> CenterAlignedTopAppBar(
            title = {
                MarqueeText(
                    text = screen.albumName,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )

        is Screen.CoverGroup -> CenterAlignedTopAppBar(
            title = {
                Text(
                    text = screen.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        )

        is Screen.Player -> Unit
    }
}

/** Заголовок группы одинаковых обложек: обложка, название, число треков. */
@Composable
private fun CoverGroupHeader(
    cover: Song,
    title: String,
    subtitle: String?,
    count: Int,
    imageLoader: ImageLoader,
    mode: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = mode == 0 || mode == 2, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverBox(
                seed = cover.id,
                data = cover.customCover ?: cover.uri,
                imageLoader = imageLoader,
                requestSize = 120,
                cornerRadius = 6.dp,
                modifier = Modifier.size(44.dp)
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        if (subtitle != null) {
                            append(subtitle)
                            append(" · ")
                        }
                        append(pluralStringResource(R.plurals.tracks_count, count, count))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            when (mode) {
                0 -> Icon(
                    imageVector = if (expanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = stringResource(
                        if (expanded) R.string.cover_group_collapse_action
                        else R.string.cover_group_expand
                    ),
                    tint = MaterialTheme.colorScheme.secondary
                )
                2 -> Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cover_group_expand),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

/** Режим «Отдельные экраны»: песни одной обложки. */
@Composable
private fun CoverGroupScreen(
    songs: List<Song>,
    imageLoader: ImageLoader,
    favorites: Set<Long>,
    modifier: Modifier = Modifier,
    onPlay: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onShare: (Song) -> Unit,
    onDelete: (Song) -> Unit,
    onEdit: (Song) -> Unit
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(songs, key = { it.id }) { song ->
            SimpleSongRow(
                song = song,
                imageLoader = imageLoader,
                isFavorite = song.id in favorites,
                onToggleFavorite = { onToggleFavorite(song.id) },
                onClick = { onPlay(song) },
                onShare = { onShare(song) },
                onDelete = { onDelete(song) },
                onEdit = { onEdit(song) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReorderableCollectionItemScope.SongRow(
    song: Song,
    isDragging: Boolean,
    menuExpanded: Boolean,
    imageLoader: ImageLoader,
    isFavorite: Boolean,
    isSelected: Boolean = false,
    selectionMode: Boolean = false,
    onToggleSelection: () -> Unit = {},
    showDragHandle: Boolean = true,
    showArtist: Boolean = true,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDismissMenu: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp)
    Surface(
        tonalElevation = elevation,
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = if (selectionMode) onToggleSelection else onClick,
                onLongClick = if (selectionMode) onToggleSelection else onLongClick
            )
    ) {
        val compact = LocalCompactRows.current
        Row(
            modifier = Modifier.padding(if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelection() }
                )
            } else if (showDragHandle) {
                Icon(
                    Icons.Default.DragHandle,
                    contentDescription = stringResource(R.string.reorder),
                    modifier = Modifier.draggableHandle(),
                    tint = Color.LightGray
                )
            }
            CoverBox(
                seed = song.id,
                data = song.customCover ?: song.uri,
                imageLoader = imageLoader,
                requestSize = 150,
                cornerRadius = 4.dp,
                modifier = Modifier
                    .size(if (compact) 38.dp else 50.dp)
                    .padding(start = if (compact) 4.dp else 8.dp)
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
                if (showArtist) {
                    ViperrArtistLabel(
                        artist = song.artist,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text(song.durationText, style = MaterialTheme.typography.labelSmall)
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

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = onDismissMenu
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.edit_track)) },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                onClick = onEdit
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.share)) },
                leadingIcon = { Icon(Icons.Default.Share, null) },
                onClick = onShare
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete_file), color = Color.Red) },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) },
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun DeleteSongDialog(
    title: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_dialog_title)) },
        text = { Text(stringResource(R.string.delete_dialog_message, title)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun BottomControlBar(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    currentPosition: Long,
    duration: Long,
    songTitle: String?,
    onTitleClick: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onScrubbingChange: (Boolean) -> Unit
) {
    val isViperr = isViperrTheme()
    Surface(
        tonalElevation = if (isViperr) 0.dp else 12.dp,
        color = if (isViperr) Color.Transparent else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isViperr) {
                    Modifier.drawBehind {
                        // 1. Multi-tone brushed steel/metallic gradient
                        val metalBase = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF131518),
                                Color(0xFF282C34),
                                Color(0xFF16181D),
                                Color(0xFF3E4452),
                                Color(0xFF1F2228),
                                Color(0xFF333844),
                                Color(0xFF141619)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height * 1.2f)
                        )
                        drawRect(brush = metalBase)

                        // 2. Gloss / metallic sheen reflection streaks (angled chrome highlights)
                        val glossStreak = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x18FFFFFF),
                                Color(0x38FFFFFF),
                                Color(0x10FFFFFF),
                                Color.Transparent
                            ),
                            start = Offset(size.width * 0.15f, 0f),
                            end = Offset(size.width * 0.55f, size.height)
                        )
                        drawRect(brush = glossStreak)

                        val secondGleam = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x22FFFFFF),
                                Color.Transparent
                            ),
                            start = Offset(size.width * 0.7f, 0f),
                            end = Offset(size.width * 0.95f, size.height)
                        )
                        drawRect(brush = secondGleam)

                        // 3. Specular chrome border highlight along the top edge (1.5 dp)
                        val specularTop = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0x20FFFFFF),
                                Color(0x80CBD5E1),
                                Color(0xFFFFFFFF),
                                Color(0x7094A3B8),
                                Color(0xFFFFFFFF),
                                Color(0x90E2E8F0),
                                Color(0x20FFFFFF)
                            )
                        )
                        drawLine(
                            brush = specularTop,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                } else Modifier
            )
    ) {
        // Пока тянем ползунок, показываем позицию пальца, а не позицию плеера.
        var dragValue by remember { mutableStateOf<Float?>(null) }
        val sliderValue = dragValue ?: currentPosition.coerceIn(0L, duration).toFloat()
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(top = 4.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            if (songTitle != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onTitleClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = songTitle,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isViperr) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (isViperr) Color(0xFFF8FAFC) else Color.Unspecified,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (isViperr) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Slider(
                value = sliderValue,
                onValueChange = {
                    dragValue = it
                    onScrubbingChange(true)
                },
                onValueChangeFinished = {
                    dragValue?.let { onSeek(it.toLong()) }
                    dragValue = null
                    onScrubbingChange(false)
                },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                colors = if (isViperr) {
                    SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color(0xFFF1F5F9),
                        inactiveTrackColor = Color(0xFF333842)
                    )
                } else SliderDefaults.colors()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    formatDuration(sliderValue.toLong()),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isViperr) Color(0xFF94A3B8) else Color.Unspecified
                )
                Text(
                    formatDuration(duration),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isViperr) Color(0xFF94A3B8) else Color.Unspecified
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShuffleButton(enabled = shuffleEnabled, onClick = onToggleShuffle)
                IconButton(onClick = onPrevious) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        stringResource(R.string.previous),
                        modifier = Modifier.size(32.dp),
                        tint = if (isViperr) Color(0xFFF1F5F9) else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onPlayPause) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        stringResource(if (isPlaying) R.string.pause else R.string.play),
                        modifier = Modifier.size(48.dp),
                        tint = if (isViperr) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.Default.SkipNext,
                        stringResource(R.string.next),
                        modifier = Modifier.size(32.dp),
                        tint = if (isViperr) Color(0xFFF1F5F9) else MaterialTheme.colorScheme.onSurface
                    )
                }
                RepeatButton(repeatMode = repeatMode, onClick = onCycleRepeat)
            }
        }
    }
}

/** Папки библиотеки: открыть содержимое или убрать папку из основной выдачи. */
@Composable
private fun FoldersScreen(
    songs: List<Song>,
    hiddenFolders: Set<String>,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit,
    onHide: (String) -> Unit,
    onShow: (String) -> Unit
) {
    val counts = songs
        .mapNotNull { song ->
            song.relativePath.trimEnd('/').takeIf { it.isNotBlank() }
        }
        .groupingBy { it }
        .eachCount()
    val visible = counts.keys.filterNot { it in hiddenFolders }.sortedBy { it.lowercase() }
    val hidden = hiddenFolders.filter { it.isNotBlank() }.sortedBy { it.lowercase() }

    if (visible.isEmpty() && hidden.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.folders_empty),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(visible, key = { "folder:$it" }) { path ->
            FolderRow(
                path = path,
                count = counts[path] ?: 0,
                hidden = false,
                onOpen = { onOpen(path) },
                onToggle = { onHide(path) }
            )
        }
        if (hidden.isNotEmpty()) {
            item(key = "hidden-folders-title") {
                Text(
                    text = stringResource(R.string.folders_hidden),
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            items(hidden, key = { "hidden-folder:$it" }) { path ->
                FolderRow(
                    path = path,
                    count = counts[path] ?: 0,
                    hidden = true,
                    onOpen = {},
                    onToggle = { onShow(path) }
                )
            }
        }
    }
}

@Composable
private fun FolderRow(
    path: String,
    count: Int,
    hidden: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !hidden, onClick = onOpen)
            .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Folder,
            contentDescription = null,
            tint = if (hidden) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = path.substringAfterLast('/').ifBlank { path },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (count > 0) {
                    "${path} · " + pluralStringResource(R.plurals.tracks_count, count, count)
                } else {
                    path
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onToggle) {
            Icon(
                if (hidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                stringResource(if (hidden) R.string.folders_show else R.string.folders_hide)
            )
        }
    }
}

/** Заглушка вместо списка, пока нет доступа к музыке: без него список всегда пуст. */
@Composable
private fun PermissionRequiredScreen(
    modifier: Modifier = Modifier,
    onGrant: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.permission_needed_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.permission_needed_message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onGrant) {
            Text(stringResource(R.string.grant_access))
        }
        TextButton(onClick = onOpenSettings) {
            Text(stringResource(R.string.open_settings))
        }
    }
}

/** Список дублей с галочками: видно, какие именно песни будут удалены, и можно снять лишние. */
@Composable
private fun DuplicatesDialog(
    title: String,
    message: String,
    songs: List<Song>,
    onDelete: (List<Song>) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember(songs) { mutableStateOf(songs.map { it.id }.toSet()) }
    // Имя файла: по нему проще понять, что это за копия, если тег битый.
    val context = androidx.compose.ui.platform.LocalContext.current
    val fileNames = remember(songs) {
        songs.associate { song ->
            song.id to (runCatching {
                context.contentResolver.query(
                    song.uri,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null, null, null
                )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            }.getOrNull() ?: song.relativePath)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(message)
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    songs.forEach { song ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = song.id in selected,
                                onCheckedChange = { checked ->
                                    selected = if (checked) selected + song.id else selected - song.id
                                }
                            )
                            Column(Modifier.padding(start = 4.dp)) {
                                val fileName = fileNames[song.id].orEmpty()
                                // Битый тег («??????») показываем как имя файла — так понятнее.
                                val displayTitle = if ((song.title.none { it.isLetterOrDigit() } || com.example.music.data.TagText.looksBroken(song.title)) && fileName.isNotBlank()) {
                                    fileName.substringBeforeLast('.')
                                } else {
                                    song.title
                                }
                                Text(
                                    text = displayTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = fileNames[song.id] ?: song.relativePath,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.isNotEmpty(),
                onClick = { onDelete(songs.filter { it.id in selected }) }
            ) {
                Text(
                    text = stringResource(R.string.delete) +
                        if (selected.size != songs.size) " (${selected.size})" else "",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}