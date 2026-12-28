package com.weatherclock.vn.ui.theme

import androidx.compose.ui.graphics.Color
import com.weatherclock.vn.core.AppThemeStyle

data class AppPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val innerCardBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val navBg: Color,
    val navActiveBg: Color,
    val navActiveText: Color,
    val navInactiveText: Color,
    val positive: Color,
    val warning: Color
)

fun paletteFor(style: AppThemeStyle): AppPalette = when (style) {
    AppThemeStyle.TET_2027 -> AppPalette(
        isDark = false,
        bgTop = Color(0xFFD65432),
        bgMid = Color(0xFFC44226),
        bgBottom = Color(0xFFAB351E),
        cardBg = Color(0xFFFBF1DD),
        cardBorder = Color(0xFFE6BE78),
        innerCardBg = Color(0xFFFFFFFF).copy(alpha = 0.78f),
        textPrimary = Color(0xFF5A2012),
        textSecondary = Color(0xFF8C5336),
        accent = Color(0xFFD94A22),
        accentSoft = Color(0xFFFDE4B8),
        navBg = Color(0xFFFAF0DC),
        navActiveBg = Color(0xFFF2D4A8),
        navActiveText = Color(0xFFBF360C),
        navInactiveText = Color(0xFF7D553C),
        positive = Color(0xFF2E7D32),
        warning = Color(0xFFD97706)
    )

    AppThemeStyle.LIQUID_GLASS_3D -> AppPalette(
        isDark = true,
        bgTop = Color(0xFF1A2542),
        bgMid = Color(0xFF141C33),
        bgBottom = Color(0xFF0D1324),
        cardBg = Color(0xFF233054).copy(alpha = 0.85f),
        cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.35f),
        innerCardBg = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        textPrimary = Color(0xFFF5F8FF),
        textSecondary = Color(0xFFB6C6E8),
        accent = Color(0xFF5B9BFF),
        accentSoft = Color(0xFF2B4578),
        navBg = Color(0xFF1F2B4C).copy(alpha = 0.94f),
        navActiveBg = Color(0xFF395085),
        navActiveText = Color(0xFFFFFFFF),
        navInactiveText = Color(0xFF9EB0D6),
        positive = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24)
    )

    AppThemeStyle.LIQUID_GLASS_WEBGL -> AppPalette(
        isDark = true,
        bgTop = Color(0xFF182442),
        bgMid = Color(0xFF2A1F48),
        bgBottom = Color(0xFF112C3C),
        cardBg = Color(0xFF232B52).copy(alpha = 0.75f),
        cardBorder = Color(0xFF7DF9FF).copy(alpha = 0.45f),
        innerCardBg = Color(0xFFFFFFFF).copy(alpha = 0.10f),
        textPrimary = Color(0xFFF7FAFF),
        textSecondary = Color(0xFFC5BCE8),
        accent = Color(0xFF4CE3FF),
        accentSoft = Color(0xFF2E3C66),
        navBg = Color(0xFF1C2342).copy(alpha = 0.92f),
        navActiveBg = Color(0xFF39447A),
        navActiveText = Color(0xFF7DF9FF),
        navInactiveText = Color(0xFFA7B3D6),
        positive = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24)
    )

    AppThemeStyle.LIQUID_GLASS_SLAB -> AppPalette(
        isDark = true,
        bgTop = Color(0xFF18202C),
        bgMid = Color(0xFF111722),
        bgBottom = Color(0xFF0A0F18),
        cardBg = Color(0xFF1F2938).copy(alpha = 0.85f),
        cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.28f),
        innerCardBg = Color(0xFFFFFFFF).copy(alpha = 0.10f),
        textPrimary = Color(0xFFF3F6FA),
        textSecondary = Color(0xFFAAB8CC),
        accent = Color(0xFF60A5FA),
        accentSoft = Color(0xFF27354A),
        navBg = Color(0xFF1A2230).copy(alpha = 0.95f),
        navActiveBg = Color(0xFF2D3B52),
        navActiveText = Color(0xFFFFFFFF),
        navInactiveText = Color(0xFF8C9EB5),
        positive = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24)
    )

    AppThemeStyle.LIQUID_GLASS_CLEAR -> AppPalette(
        isDark = true,
        bgTop = Color(0xFF273B5C),
        bgMid = Color(0xFF1F304D),
        bgBottom = Color(0xFF17243B),
        cardBg = Color(0xFFFFFFFF).copy(alpha = 0.16f),
        cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.55f),
        innerCardBg = Color(0xFFFFFFFF).copy(alpha = 0.14f),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFD6E4F7),
        accent = Color(0xFF93C5FD),
        accentSoft = Color(0xFFFFFFFF).copy(alpha = 0.24f),
        navBg = Color(0xFF1F314F).copy(alpha = 0.88f),
        navActiveBg = Color(0xFFFFFFFF).copy(alpha = 0.24f),
        navActiveText = Color(0xFFFFFFFF),
        navInactiveText = Color(0xFFBBD0EE),
        positive = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24)
    )
}
