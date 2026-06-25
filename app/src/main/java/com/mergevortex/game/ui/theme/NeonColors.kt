package com.mergevortex.game.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mergevortex.game.game.ColorSchemeMode

var NeonCyan by mutableStateOf(Color(0xFF00F5FF))
var NeonBlue by mutableStateOf(Color(0xFF00BFFF))
var NeonViolet by mutableStateOf(Color(0xFF7B2FFF))
var NeonMagenta by mutableStateOf(Color(0xFFFF00FF))
var NeonDeepPink by mutableStateOf(Color(0xFFFF1493))
var NeonOrangeRed by mutableStateOf(Color(0xFFFF4500))
var NeonGold by mutableStateOf(Color(0xFFFFD700))
var NeonGreenYellow by mutableStateOf(Color(0xFFADFF2F))
var NeonGreen by mutableStateOf(Color(0xFF39FF14))
var NeonPink by mutableStateOf(Color(0xFFFF6EC7))
var NeonWhite by mutableStateOf(Color(0xFFFFFFFF))

var NeonHotPink by mutableStateOf(Color(0xFFFF0080))
var NeonDeepOrange by mutableStateOf(Color(0xFFFF6600))
var NeonElectricPurple by mutableStateOf(Color(0xFFCC00FF))
var NeonEmerald by mutableStateOf(Color(0xFF00FF88))

// Colors extracted from the app icon
var NeonLavender by mutableStateOf(Color(0xFFD8B4FF))
var NeonDeepPurple by mutableStateOf(Color(0xFFA200FF))
var NeonGlowMagenta by mutableStateOf(Color(0xFFD100FF))

var BackgroundDark by mutableStateOf(Color(0xFF050505)) // Near black matching the icon background
var GridLines by mutableStateOf(Color(0xFF1A1525)) // Slightly tinted dark purple-gray for grid

fun applyColorScheme(mode: ColorSchemeMode) {
    when (mode) {
        ColorSchemeMode.CYBER_PINK -> {
            NeonCyan = Color(0xFF00F5FF)
            NeonMagenta = Color(0xFFFF00FF)
            NeonLavender = Color(0xFFD8B4FF)
            NeonDeepPurple = Color(0xFFA200FF)
            NeonGlowMagenta = Color(0xFFD100FF)
            BackgroundDark = Color(0xFF050505)
            GridLines = Color(0xFF1A1525)
            NeonViolet = Color(0xFF7B2FFF)
        }
        ColorSchemeMode.ELECTRIC_BLUE -> {
            NeonCyan = Color(0xFF00FF88) // Emerald as secondary
            NeonMagenta = Color(0xFF00BFFF) // Blue as primary
            NeonLavender = Color(0xFF88CCFF)
            NeonDeepPurple = Color(0xFF0055AA)
            NeonGlowMagenta = Color(0xFF0088CC)
            BackgroundDark = Color(0xFF000510)
            GridLines = Color(0xFF001133)
            NeonViolet = Color(0xFF0088CC)
        }
        ColorSchemeMode.ACID_GREEN -> {
            NeonCyan = Color(0xFFADFF2F) // Yellow-green
            NeonMagenta = Color(0xFF39FF14) // Green
            NeonLavender = Color(0xFFCCFF88)
            NeonDeepPurple = Color(0xFF22AA00)
            NeonGlowMagenta = Color(0xFF11CC00)
            BackgroundDark = Color(0xFF051000)
            GridLines = Color(0xFF113300)
            NeonViolet = Color(0xFF11CC00)
        }
    }
}

fun getTileColor(value: Int): Color {
    return when (value) {
        2 -> NeonCyan
        4 -> NeonBlue
        8 -> NeonViolet
        16 -> NeonMagenta
        32 -> NeonDeepPink
        64 -> NeonOrangeRed
        128 -> NeonGold
        256 -> NeonGreenYellow
        512 -> NeonGreen
        1024 -> NeonPink
        2048 -> NeonWhite
        4096 -> NeonHotPink
        8192 -> NeonDeepOrange
        16384 -> NeonElectricPurple
        32768 -> NeonEmerald
        else -> NeonWhite // > 32768 use White with rainbow pulse
    }
}
