package com.lexilock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MidnightBg = Color(0xFF0B1120)
val GlassCard = Color(0xFF1E293B)
val BorderSlate = Color(0xFF334155)
val EmeraldA1 = Color(0xFF10B981)
val CyanA2 = Color(0xFF06B6D4)
val IndigoB1 = Color(0xFF6366F1)
val AmberB2 = Color(0xFFF59E0B)
val RoseC1 = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val DarkColors = darkColorScheme(
    primary = EmeraldA1,
    secondary = CyanA2,
    tertiary = IndigoB1,
    background = MidnightBg,
    surface = GlassCard,
    onPrimary = MidnightBg,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

fun levelAccentColor(level: String): Color = when (level) {
    "A1" -> EmeraldA1
    "A2" -> CyanA2
    "B1" -> IndigoB1
    "B2" -> AmberB2
    else -> RoseC1
}

@Composable
fun DictionaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
