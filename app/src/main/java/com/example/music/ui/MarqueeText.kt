package com.example.music.ui

import androidx.compose.foundation.basicMarquee
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Скорость бегущей строки названий, dp/с; 0 — обычный текст с «…». */
val LocalMarqueeSpeed = compositionLocalOf { 0 }

/**
 * Название песни, которое не обрезается, а плавно проезжает слева направо.
 * Использует нативный аппаратно-ускоренный basicMarquee, который не потребляет CPU,
 * когда текст полностью помещается в строку.
 */
@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    speedDpPerSec: Int = LocalMarqueeSpeed.current
) {
    if (speedDpPerSec <= 0) {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            fontWeight = fontWeight,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    } else {
        Text(
            text = text,
            modifier = modifier.basicMarquee(
                iterations = Int.MAX_VALUE,
                velocity = speedDpPerSec.dp
            ),
            style = style,
            fontWeight = fontWeight,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}
