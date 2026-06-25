package com.mergevortex.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mergevortex.game.game.ColorSchemeMode

@Composable
fun MergeVortexTheme(
    mode: ColorSchemeMode = ColorSchemeMode.CYBER_PINK,
    content: @Composable () -> Unit
) {
    androidx.compose.runtime.LaunchedEffect(mode) {
        applyColorScheme(mode)
    }

    val colorScheme = when (mode) {
        ColorSchemeMode.CYBER_PINK -> darkColorScheme(
            background = BackgroundDark,
            surface = BackgroundDark,
            onBackground = NeonCyan,
            onSurface = NeonCyan,
            primary = NeonGlowMagenta,
            onPrimary = NeonWhite,
            secondary = NeonLavender,
            tertiary = NeonDeepPurple,
            surfaceVariant = GridLines,
            primaryContainer = NeonViolet,
            outline = NeonMagenta
        )
        ColorSchemeMode.ELECTRIC_BLUE -> darkColorScheme(
            background = Color(0xFF000510),
            surface = Color(0xFF000510),
            onBackground = NeonEmerald,
            onSurface = NeonEmerald,
            primary = NeonBlue,
            onPrimary = NeonWhite,
            secondary = Color(0xFF88CCFF),
            tertiary = Color(0xFF0055AA),
            surfaceVariant = Color(0xFF001133),
            primaryContainer = Color(0xFF0088CC),
            outline = NeonBlue
        )
        ColorSchemeMode.ACID_GREEN -> darkColorScheme(
            background = Color(0xFF051000),
            surface = Color(0xFF051000),
            onBackground = NeonGreenYellow,
            onSurface = NeonGreenYellow,
            primary = NeonGreen,
            onPrimary = NeonWhite,
            secondary = Color(0xFFCCFF88),
            tertiary = Color(0xFF22AA00),
            surfaceVariant = Color(0xFF113300),
            primaryContainer = Color(0xFF11CC00),
            outline = NeonGreen
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
