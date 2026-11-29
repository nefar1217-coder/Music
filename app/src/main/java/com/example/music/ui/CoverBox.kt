package com.example.music.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.example.music.splitArtists
import com.example.music.ui.theme.LocalExclusiveTheme

/** Розовый цвет сердечек избранного. */
val FavoritePink = Color(0xFFE91E63)

/** Цвет сердечек / звёзд избранного в зависимости от активной темы. */
@Composable
fun favoriteIconColor(): Color {
    val exclusiveTheme = LocalExclusiveTheme.current
    return if (exclusiveTheme == 1) {
        Color(0xFFEF4444) // Concept 1: Vampire Crimson
    } else {
        FavoritePink
    }
}

/** Иконка избранного: в стиле VIPERR используется звезда вместо сердца. */
@Composable
fun favoriteIcon(isFavorite: Boolean): ImageVector {
    val exclusiveTheme = LocalExclusiveTheme.current
    return if (exclusiveTheme == 1) {
        if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder
    } else {
        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder
    }
}

/** Проверка, активна ли эксклюзивная тема VIPERR. */
@Composable
fun isViperrTheme(): Boolean = LocalExclusiveTheme.current == 1

/** Проверка, относится ли отдельный исполнитель к вселенной VIPERR (Kai Angel, 9mice, Zavet, Viperr). */
fun isViperrArtist(artist: String?): Boolean {
    if (artist.isNullOrBlank()) return false
    val clean = artist.trim().lowercase()
    return clean == "kai angel" || clean == "9mice" || clean == "viperr" || clean == "zavet" ||
           clean == "kaiangel" || clean == "9 mice" ||
           clean.startsWith("kai angel") || clean.startsWith("9mice") || clean.startsWith("viperr") || clean.startsWith("zavet")
}

/**
 * Необычное эксклюзивное оформление подписи автора:
 * - VIPERR // Gothic Archive: ✦ KAI ANGEL ✦ в титановой плашке с готической рамкой
 * Выделяет только артистов VIPERR (Kai Angel, 9mice, Zavet, Viperr), сторонние фиты остаются обычным текстом.
 */
@Composable
fun ViperrArtistLabel(
    artist: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    onClick: (() -> Unit)? = null
) {
    val exclusiveTheme = LocalExclusiveTheme.current
    val artists = remember(artist) { splitArtists(artist).ifEmpty { listOf(artist) } }

    if (exclusiveTheme == 1 && artists.any { isViperrArtist(it) }) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            artists.forEachIndexed { index, item ->
                if (isViperrArtist(item)) {
                    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF16161C),
                        border = BorderStroke(1.dp, Color(0xFF3E3E48)),
                        modifier = clickMod.padding(vertical = 1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "✦ ${item.uppercase()} ✦",
                                style = style.copy(
                                    fontSize = if (style.fontSize.isSpecified && style.fontSize > 12.sp) 11.sp else 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    val textMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                    Text(
                        text = item,
                        style = style,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = textMod
                    )
                }
                if (index < artists.size - 1) {
                    Text(
                        text = " • ",
                        style = style,
                        color = Color.Gray
                    )
                }
            }
        }
    } else {
        val textMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
        Text(
            text = artist,
            style = style,
            color = Color.Gray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = textMod
        )
    }
}

/** Круглые обложки: включается настройкой «Круглые обложки». */
val LocalRoundCovers = compositionLocalOf { false }

/** Компактные строки списков: меньше обложки и отступы. */
val LocalCompactRows = compositionLocalOf { false }

/**
 * Обложка с цветным плейсхолдером: пока картинка не загрузилась (или её нет),
 * показываем цвет, вычисленный из хэша песни, и нотку.
 */
@Composable
fun CoverBox(
    seed: Long,
    data: Any?,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 4.dp,
    requestSize: Int = 150,
    /** Запросить максимальное доступное разрешение (полноэкранный плеер). */
    original: Boolean = false,
    iconFraction: Float = 0.5f
) {
    val hue = ((seed % 360) + 360) % 360
    val isRound = LocalRoundCovers.current
    val shape = remember(isRound, cornerRadius) {
        if (isRound && cornerRadius != 0.dp) CircleShape else RoundedCornerShape(cornerRadius)
    }
    val context = LocalContext.current
    val imageRequest = remember(data, original, requestSize) {
        ImageRequest.Builder(context)
            .data(data)
            .size(if (original) Size.ORIGINAL else Size(requestSize, requestSize))
            // Coil кэширует по URI без размера: без отдельного ключа плеер
            // получал маленькую обложку, уже загруженную для списка.
            .apply { if (original) memoryCacheKey("cover-original:$data") }
            .crossfade(150)
            .build()
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.hsv(hue.toFloat(), 0.55f, 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxSize(iconFraction)
        )
        AsyncImage(
            model = imageRequest,
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
