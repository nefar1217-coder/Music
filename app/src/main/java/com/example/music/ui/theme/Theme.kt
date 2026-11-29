package com.example.music.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Активная эксклюзивная тема: 0 — выкл, 1 — VIPERR Архив, 2 — VIPERR Кибер. */
val LocalExclusiveTheme = compositionLocalOf { 0 }

/**
 * Эксклюзивная тема VIPERR // Gothic Archive (Концепт 1):
 * Монохром, полированный титан, жидкое серебро, вампирский кримсон и глубокий Vantablack.
 */
val ViperrChromeColorScheme = darkColorScheme(
    primary = Color(0xFFF8FAFC),            // Жидкое серебро / White Chrome
    onPrimary = Color(0xFF000000),          // Vantablack текст
    primaryContainer = Color(0xFF18181D),   // Тёмный титан
    onPrimaryContainer = Color(0xFFF8FAFC),
    secondary = Color(0xFF94A3B8),          // Brushed Steel
    onSecondary = Color(0xFF0B0F19),
    secondaryContainer = Color(0xFF1E2128),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFEF4444),           // Blood Red для звёзд/избранного
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF2B1114),
    onTertiaryContainer = Color(0xFFFCA5A5),
    background = Color(0xFF050507),         // Чистый ночной Vantablack
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0A0A0E),            // Поверхности и шторка
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF131318),     // Карточки треков и поиск
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceDim = Color(0xFF050507),
    surfaceBright = Color(0xFF1A1A22),
    surfaceContainerLowest = Color(0xFF030305),
    surfaceContainerLow = Color(0xFF07070A),
    surfaceContainer = Color(0xFF0C0C10),
    surfaceContainerHigh = Color(0xFF141419),
    surfaceContainerHighest = Color(0xFF1B1B22),
    outline = Color(0xFF2E2E33),            // Чёткие 1px металлические грани
    outlineVariant = Color(0xFF1C1C20),
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Color(0xFF0E0E12),
    inversePrimary = Color(0xFF000000),
    error = Color(0xFFEF4444)
)

/**
 * Эксклюзивная тема VIPERR // Cyber Chrome (Концепт 2):
 * Монохромная кибер-эстетика, ледяной хром, платиновые маркеры и абсолютный Vantablack.
 */
val ViperrCyberColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),            // Чистейший холодный хром
    onPrimary = Color(0xFF000000),          // Vantablack текст
    primaryContainer = Color(0xFF16161B),   // Dark Cyber Slate
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFA1A1AA),          // High-tech Zinc
    onSecondary = Color(0xFF09090B),
    secondaryContainer = Color(0xFF202026),
    onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFFFFFFFF),           // Белоснежная хромированная звезда
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF27272A),
    onTertiaryContainer = Color(0xFFFAFAFA),
    background = Color(0xFF040406),         // Абсолютная бездна
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF08080C),            // Шторка и поверхности
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF111116),     // Карточки треков
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceDim = Color(0xFF040406),
    surfaceBright = Color(0xFF181820),
    surfaceContainerLowest = Color(0xFF020203),
    surfaceContainerLow = Color(0xFF060608),
    surfaceContainer = Color(0xFF0A0A0D),
    surfaceContainerHigh = Color(0xFF121217),
    surfaceContainerHighest = Color(0xFF191920),
    outline = Color(0xFF383842),            // Стальные кибер-грани
    outlineVariant = Color(0xFF181820),
    inverseSurface = Color(0xFFF4F4F5),
    inverseOnSurface = Color(0xFF09090B),
    inversePrimary = Color(0xFF000000),
    error = Color(0xFFFF3333)
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

/** Стандартный оттенок темы приложения (фиолетовый). */
val DefaultAccentColor = Color(0xFF6750A4)

/**
 * Схема из одного оттенка: primary/контейнеры/вторичный подобраны по HSV,
 * а нейтральные поверхности лишь слегка тонируются оттенком — иначе карточки,
 * шторка и выделение остаются стандартными бледно-фиолетовыми.
 */
private fun accentScheme(hue: Float, dark: Boolean) =
    if (dark) {
        darkColorScheme(
            primary = Color.hsv(hue, 0.55f, 0.85f),
            onPrimary = Color.hsv(hue, 0.8f, 0.15f),
            primaryContainer = Color.hsv(hue, 0.6f, 0.32f),
            onPrimaryContainer = Color.hsv(hue, 0.25f, 0.95f),
            secondary = Color.hsv(hue, 0.35f, 0.80f),
            onSecondary = Color.hsv(hue, 0.6f, 0.15f),
            secondaryContainer = Color.hsv(hue, 0.35f, 0.30f),
            onSecondaryContainer = Color.hsv(hue, 0.2f, 0.95f),
            tertiary = Color.hsv((hue + 60f) % 360f, 0.40f, 0.80f),
            onTertiary = Color.hsv((hue + 60f) % 360f, 0.6f, 0.15f),
            tertiaryContainer = Color.hsv((hue + 60f) % 360f, 0.4f, 0.30f),
            onTertiaryContainer = Color.hsv((hue + 60f) % 360f, 0.25f, 0.95f),
            background = Color.hsv(hue, 0.06f, 0.08f),
            onBackground = Color.hsv(hue, 0.05f, 0.92f),
            surface = Color.hsv(hue, 0.06f, 0.08f),
            onSurface = Color.hsv(hue, 0.05f, 0.92f),
            surfaceVariant = Color.hsv(hue, 0.10f, 0.26f),
            onSurfaceVariant = Color.hsv(hue, 0.08f, 0.80f),
            surfaceDim = Color.hsv(hue, 0.06f, 0.06f),
            surfaceBright = Color.hsv(hue, 0.06f, 0.24f),
            surfaceContainerLowest = Color.hsv(hue, 0.06f, 0.05f),
            surfaceContainerLow = Color.hsv(hue, 0.06f, 0.10f),
            surfaceContainer = Color.hsv(hue, 0.06f, 0.12f),
            surfaceContainerHigh = Color.hsv(hue, 0.06f, 0.17f),
            surfaceContainerHighest = Color.hsv(hue, 0.06f, 0.22f),
            outline = Color.hsv(hue, 0.08f, 0.55f),
            outlineVariant = Color.hsv(hue, 0.10f, 0.35f),
            inverseSurface = Color.hsv(hue, 0.05f, 0.92f),
            inverseOnSurface = Color.hsv(hue, 0.10f, 0.15f),
            inversePrimary = Color.hsv(hue, 0.60f, 0.45f)
        )
    } else {
        lightColorScheme(
            primary = Color.hsv(hue, 0.65f, 0.45f),
            onPrimary = Color.White,
            primaryContainer = Color.hsv(hue, 0.30f, 0.92f),
            onPrimaryContainer = Color.hsv(hue, 0.70f, 0.18f),
            secondary = Color.hsv(hue, 0.40f, 0.40f),
            onSecondary = Color.White,
            secondaryContainer = Color.hsv(hue, 0.22f, 0.90f),
            onSecondaryContainer = Color.hsv(hue, 0.55f, 0.20f),
            tertiary = Color.hsv((hue + 60f) % 360f, 0.45f, 0.42f),
            onTertiary = Color.White,
            tertiaryContainer = Color.hsv((hue + 60f) % 360f, 0.25f, 0.92f),
            onTertiaryContainer = Color.hsv((hue + 60f) % 360f, 0.60f, 0.18f),
            background = Color.hsv(hue, 0.04f, 0.98f),
            onBackground = Color.hsv(hue, 0.10f, 0.12f),
            surface = Color.hsv(hue, 0.03f, 0.99f),
            onSurface = Color.hsv(hue, 0.10f, 0.12f),
            surfaceVariant = Color.hsv(hue, 0.10f, 0.92f),
            onSurfaceVariant = Color.hsv(hue, 0.12f, 0.34f),
            surfaceDim = Color.hsv(hue, 0.06f, 0.87f),
            surfaceBright = Color.hsv(hue, 0.03f, 0.99f),
            surfaceContainerLowest = Color.hsv(hue, 0.02f, 1f),
            surfaceContainerLow = Color.hsv(hue, 0.03f, 0.97f),
            surfaceContainer = Color.hsv(hue, 0.04f, 0.95f),
            surfaceContainerHigh = Color.hsv(hue, 0.05f, 0.93f),
            surfaceContainerHighest = Color.hsv(hue, 0.06f, 0.91f),
            outline = Color.hsv(hue, 0.08f, 0.50f),
            outlineVariant = Color.hsv(hue, 0.08f, 0.80f),
            inverseSurface = Color.hsv(hue, 0.10f, 0.20f),
            inverseOnSurface = Color.hsv(hue, 0.05f, 0.95f),
            inversePrimary = Color.hsv(hue, 0.45f, 0.80f)
        )
    }

@Composable
fun MusicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    // -1 — стандартная фиолетовая тема, иначе оттенок акцента 0..359.
    accentHue: Int = -1,
    // Эксклюзивная тема: 0 — выкл, 1 — VIPERR Архив.
    exclusiveTheme: Int = 0,
    content: @Composable () -> Unit
) {
    val colorScheme = when (exclusiveTheme) {
        1 -> ViperrChromeColorScheme
        else -> when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            accentHue in 0..359 -> accentScheme(accentHue.toFloat(), darkTheme)
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
    }

    CompositionLocalProvider(
        LocalExclusiveTheme provides exclusiveTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
