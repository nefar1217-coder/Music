package com.example.music.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import com.example.music.R
import com.example.music.Song

/**
 * Диалог редактирования метаданных трека:
 * - Обложка (просмотр, выбор из галереи, сброс)
 * - Название трека
 * - Имя исполнителя (с автоподстановкой существующих)
 * - Название альбома (с автоподстановкой существующих)
 */
@Composable
fun EditTrackDialog(
    song: Song,
    existingArtists: List<String>,
    existingAlbums: List<String>,
    imageLoader: ImageLoader,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, album: String, coverUri: Uri?, resetCover: Boolean) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(song.title) }
    var artist by remember { mutableStateOf(song.artist) }
    var album by remember { mutableStateOf(song.album.ifBlank { "Новый альбом" }) }
    var customCoverUri by remember { mutableStateOf<Uri?>(song.customCover) }
    var resetCover by remember { mutableStateOf(false) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            customCoverUri = uri
            resetCover = false
        }
    }

    // Подсказки автодополнения для исполнителя
    val artistSuggestions = remember(artist, existingArtists) {
        val trimmed = artist.trim()
        if (trimmed.length >= 1) {
            existingArtists.filter {
                it.startsWith(trimmed, ignoreCase = true) && !it.equals(trimmed, ignoreCase = true)
            }.take(5)
        } else {
            emptyList()
        }
    }

    // Подсказки автодополнения для альбома
    val albumSuggestions = remember(album, existingAlbums) {
        val trimmed = album.trim()
        if (trimmed.length >= 1) {
            existingAlbums.filter {
                it.startsWith(trimmed, ignoreCase = true) && !it.equals(trimmed, ignoreCase = true)
            }.take(5)
        } else {
            emptyList()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.edit_track_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Блок обложки
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentCoverData = if (resetCover) {
                        song.uri
                    } else {
                        customCoverUri ?: song.uri
                    }
                    CoverBox(
                        seed = song.id,
                        data = currentCoverData,
                        imageLoader = imageLoader,
                        requestSize = 180,
                        cornerRadius = 8.dp,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { coverPickerLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Image, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.edit_choose_cover), fontSize = 12.sp)
                        }
                        if (customCoverUri != null && !resetCover) {
                            Spacer(Modifier.height(4.dp))
                            TextButton(
                                onClick = {
                                    customCoverUri = null
                                    resetCover = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.edit_reset_cover), fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Название трека
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.edit_track_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                // Имя исполнителя
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text(stringResource(R.string.edit_artist_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (artistSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        artistSuggestions.forEach { suggestion ->
                            AssistChip(
                                onClick = { artist = suggestion },
                                label = {
                                    Text(
                                        suggestion,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Название альбома
                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text(stringResource(R.string.edit_album_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (albumSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        albumSuggestions.forEach { suggestion ->
                            AssistChip(
                                onClick = { album = suggestion },
                                label = {
                                    Text(
                                        suggestion,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.trim().ifBlank { song.title },
                        artist.trim().ifBlank { song.artist },
                        album.trim().ifBlank { "Новый альбом" },
                        if (customCoverUri != song.customCover) customCoverUri else null,
                        resetCover
                    )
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
