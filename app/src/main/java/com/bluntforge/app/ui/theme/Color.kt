package com.bluntforge.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Utility: parse a hex string to Compose Color.
 * Supports 6-digit (#RRGGBB) and 8-digit (#AARRGGBB) formats with or without #.
 */
fun parseHexColor(hex: String, default: Color = Color.Black): Color {
    val h = hex.trimStart('#')
    val int = h.toLongOrNull(16) ?: return default
    return when (h.length) {
        6 -> Color(
            red = ((int shr 16) and 0xFF).toInt(),
            green = ((int shr 8) and 0xFF).toInt(),
            blue = (int and 0xFF).toInt(),
            alpha = 255
        )
        8 -> Color(
            red = ((int shr 16) and 0xFF).toInt(),
            green = ((int shr 8) and 0xFF).toInt(),
            blue = (int and 0xFF).toInt(),
            alpha = ((int shr 24) and 0xFF).toInt()
        )
        else -> default
    }
}

/**
 * Returns black or white text color based on W3C relative luminance of a background hex.
 */
fun contrastingTextForHex(hex: String): Color {
    val h = hex.trimStart('#')
    val int = h.take(6).toLongOrNull(16) ?: return Color.Black
    val r = ((int shr 16) and 0xFF) / 255.0
    val g = ((int shr 8) and 0xFF) / 255.0
    val b = (int and 0xFF) / 255.0
    val luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b
    return if (luminance > 0.55) Color.Black else Color.White
}
