package com.example.likhipedia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PastelLavender,
    secondary = PastelBlue,
    tertiary = PastelPink,

    background = DiaryBackground,
    surface = DiarySurface,
    surfaceVariant = DiaryCard,

    onPrimary = DiaryText,
    onSecondary = DiaryText,
    onTertiary = DiaryText,

    onBackground = DiaryText,
    onSurface = DiaryText
)

private val DarkColorScheme = darkColorScheme(
    primary = PastelLavender,
    secondary = PastelBlue,
    tertiary = PastelPink,

    background = Color(0xFF211D24),
    surface = Color(0xFF2B252E),
    surfaceVariant = Color(0xFF39313D),

    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,

    onBackground = Color(0xFFF5EDF5),
    onSurface = Color(0xFFF5EDF5)
)

@Composable
fun LikhipediaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}