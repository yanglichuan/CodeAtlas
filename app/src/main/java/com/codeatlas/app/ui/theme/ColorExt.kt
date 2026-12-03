package com.codeatlas.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Parses `#RRGGBB` / `#AARRGGBB` strings coming from the bundled content file.
 */
fun String.toComposeColor(fallback: Color = Color(0xFF22D3EE)): Color {
    val cleaned = trim().removePrefix("#")
    return runCatching {
        when (cleaned.length) {
            6 -> Color(("FF$cleaned").toLong(16))
            8 -> Color(cleaned.toLong(16))
            else -> fallback
        }
    }.getOrDefault(fallback)
}
