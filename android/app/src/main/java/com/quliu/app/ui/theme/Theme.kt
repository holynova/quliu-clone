package com.quliu.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

object LingerColors {
    val Background = Color(0xFF08080A)
    val Surface = Color(0xFF14141A)
    val SurfaceElevated = Color(0xFF1C1C24)
    val Indigo = Color(0xFF5B6CF9)
    val IndigoBright = Color(0xFF6E7EFF)
    val IndigoDeep = Color(0xFF3E39C9)
    val CoralRed = Color(0xFFFF4D4F)
    val LimeGreen = Color(0xFFA3E635)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xB8FFFFFF)
    val TextMuted = Color(0x78FFFFFF)
    val Hairline = Color(0x1EFFFFFF)
    val GlassBg = Color(0xB816161E)
    val GlassBorder = Color(0x26FFFFFF)
    val SerifFamily = FontFamily.Serif
}

private val LingerColorScheme = darkColorScheme(
    primary = LingerColors.Indigo,
    onPrimary = Color.White,
    background = LingerColors.Background,
    onBackground = Color.White,
    surface = LingerColors.Surface,
    onSurface = Color.White,
    error = LingerColors.CoralRed
)

@Composable
fun QuliuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LingerColorScheme,
        content = content
    )
}
