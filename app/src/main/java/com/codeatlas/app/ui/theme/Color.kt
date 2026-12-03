package com.codeatlas.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens supplementing the Material 3 [androidx.compose.material3.ColorScheme].
 */
@Immutable
data class AppColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val elevatedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentAlt: Color,
    val accentSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val codeBackground: Color,
    val codeHeader: Color,
    val glowTop: Color,
    val glowBottom: Color
) {
    /** Primary brand gradient used by hero cards and CTAs. */
    val brandGradient: List<Color> get() = listOf(accent, accentAlt)
}

/**
 * Cyber-terminal inspired palettes: deep navy canvas, neon cyan + violet accents.
 */
object AppPalette {
    val Light = AppColors(
        canvasBackground = Color(0xFFF4F7FE),
        cardSurface = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFDDE5F4),
        elevatedSurface = Color(0xFFEDF2FC),
        inkPrimary = Color(0xFF0A1120),
        inkSecondary = Color(0xFF4C5C78),
        inkMuted = Color(0xFF8A9BB5),
        accent = Color(0xFF0E7490),
        accentAlt = Color(0xFF7C3AED),
        accentSoft = Color(0xFFE6F6FA),
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        codeBackground = Color(0xFF0B1220),
        codeHeader = Color(0xFF162034),
        glowTop = Color(0x3314B8A6),
        glowBottom = Color(0x227C3AED)
    )

    val Dark = AppColors(
        canvasBackground = Color(0xFF05080F),
        cardSurface = Color(0xFF0B1220),
        cardBorder = Color(0xFF1B2740),
        elevatedSurface = Color(0xFF111C30),
        inkPrimary = Color(0xFFE9F1FF),
        inkSecondary = Color(0xFF97A9C7),
        inkMuted = Color(0xFF5F7291),
        accent = Color(0xFF22D3EE),
        accentAlt = Color(0xFFA855F7),
        accentSoft = Color(0xFF0E2A38),
        success = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFFB7185),
        codeBackground = Color(0xFF070D18),
        codeHeader = Color(0xFF0F1A2C),
        glowTop = Color(0x2E22D3EE),
        glowBottom = Color(0x2EA855F7)
    )
}

/**
 * Colors used by the syntax highlighter, resolved from the active theme.
 */
fun AppColors.codePalette(): com.codeatlas.app.core.common.CodePalette =
    com.codeatlas.app.core.common.CodePalette(
        plain = Color(0xFFD6E4FF),
        keyword = accent,
        string = Color(0xFF7EE7A8),
        comment = Color(0xFF64748B),
        number = Color(0xFFFBBF24),
        function = Color(0xFF7DD3FC),
        type = Color(0xFFC4B5FD)
    )
