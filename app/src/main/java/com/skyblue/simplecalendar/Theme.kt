package com.skyblue.simplecalendar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF04A44A)
private val GreenLight = Color(0xFF5CC98A)
private val Red = Color(0xFFF5260F)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    secondary = Red,
    background = Color(0xFFF7F7F2),
    onBackground = Color(0xFF1A1A1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1A1A),
)

private val DarkColors = darkColorScheme(
    primary = GreenLight,
    onPrimary = Color(0xFF00391A),
    secondary = Red,
    background = Color(0xFF101210),
    onBackground = Color(0xFFE6E8E3),
    surface = Color(0xFF171A17),
    onSurface = Color(0xFFE6E8E3),
)

@Composable
fun SimpleCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
