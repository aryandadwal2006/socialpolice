package com.aryandadwal.socialpolice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Forest = Color(0xFF246B55)
private val ForestDark = Color(0xFF164B3B)
private val Ink = Color(0xFF17231F)
private val Muted = Color(0xFF65716B)
private val Canvas = Color(0xFFF5F7F4)
private val Card = Color(0xFFFFFFFF)
private val Border = Color(0xFFE4EAE5)
private val Mint = Color(0xFFDDEFE5)

private val LightColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = ForestDark,
    secondary = Color(0xFF657D70),
    background = Canvas,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEDF1ED),
    onSurfaceVariant = Muted,
    outline = Border,
    error = Color(0xFFB54745)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF91D2B3),
    onPrimary = Color(0xFF063A2B),
    primaryContainer = Color(0xFF174B39),
    onPrimaryContainer = Color(0xFFC2F0D6),
    secondary = Color(0xFFB4C9BC),
    background = Color(0xFF101713),
    onBackground = Color(0xFFE6EDE8),
    surface = Color(0xFF19221D),
    onSurface = Color(0xFFE6EDE8),
    surfaceVariant = Color(0xFF252F29),
    onSurfaceVariant = Color(0xFFB0BDB5),
    outline = Color(0xFF344239),
    error = Color(0xFFFFB4AB)
)

@Composable
fun SocialPoliceTheme(
    content: @Composable () -> Unit
) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
