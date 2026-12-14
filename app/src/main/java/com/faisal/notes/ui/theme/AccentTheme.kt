package com.faisal.notes.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class AccentTheme(
    val id: String,
    val label: String,
    val lightPrimary: Color,
    val lightSecondary: Color,
    val lightTertiary: Color,
    val lightContainer: Color,
    val darkPrimary: Color,
    val darkSecondary: Color,
    val darkTertiary: Color,
    val darkContainer: Color
) {
    fun gradient(isDark: Boolean): Brush = Brush.horizontalGradient(
        0.0f to if (isDark) darkSecondary else lightSecondary,
        0.55f to if (isDark) darkPrimary else lightPrimary,
        1.0f to if (isDark) darkTertiary else lightTertiary
    )

    companion object {
        val Royal = AccentTheme(
            id = "royal",
            label = "Royal Blue",
            lightPrimary = Color(0xFF2563EB),
            lightSecondary = Color(0xFF0EA5E9),
            lightTertiary = Color(0xFF4F46E5),
            lightContainer = Color(0xFFEFF6FF),
            darkPrimary = Color(0xFF3B82F6),
            darkSecondary = Color(0xFF0EA5E9),
            darkTertiary = Color(0xFF6366F1),
            darkContainer = Color(0xFF172554)
        )

        val Indigo = AccentTheme(
            id = "indigo",
            label = "Indigo",
            lightPrimary = Color(0xFF4F46E5),
            lightSecondary = Color(0xFF6366F1),
            lightTertiary = Color(0xFF7C3AED),
            lightContainer = Color(0xFFEEF2FF),
            darkPrimary = Color(0xFF818CF8),
            darkSecondary = Color(0xFF6366F1),
            darkTertiary = Color(0xFFA78BFA),
            darkContainer = Color(0xFF1E1B4B)
        )

        val Emerald = AccentTheme(
            id = "emerald",
            label = "Emerald",
            lightPrimary = Color(0xFF059669),
            lightSecondary = Color(0xFF10B981),
            lightTertiary = Color(0xFF0D9488),
            lightContainer = Color(0xFFECFDF5),
            darkPrimary = Color(0xFF34D399),
            darkSecondary = Color(0xFF10B981),
            darkTertiary = Color(0xFF2DD4BF),
            darkContainer = Color(0xFF064E3B)
        )

        val Amber = AccentTheme(
            id = "amber",
            label = "Amber",
            lightPrimary = Color(0xFFD97706),
            lightSecondary = Color(0xFFF59E0B),
            lightTertiary = Color(0xFFEA580C),
            lightContainer = Color(0xFFFFFBEB),
            darkPrimary = Color(0xFFFBBF24),
            darkSecondary = Color(0xFFF59E0B),
            darkTertiary = Color(0xFFFB923C),
            darkContainer = Color(0xFF451A03)
        )

        val Rose = AccentTheme(
            id = "rose",
            label = "Rose",
            lightPrimary = Color(0xFFE11D48),
            lightSecondary = Color(0xFFF43F5E),
            lightTertiary = Color(0xFFDB2777),
            lightContainer = Color(0xFFFFF1F2),
            darkPrimary = Color(0xFFFB7185),
            darkSecondary = Color(0xFFF43F5E),
            darkTertiary = Color(0xFFF472B6),
            darkContainer = Color(0xFF4C0519)
        )

        val Slate = AccentTheme(
            id = "slate",
            label = "Graphite",
            lightPrimary = Color(0xFF334155),
            lightSecondary = Color(0xFF475569),
            lightTertiary = Color(0xFF1E293B),
            lightContainer = Color(0xFFF1F5F9),
            darkPrimary = Color(0xFFCBD5E1),
            darkSecondary = Color(0xFF94A3B8),
            darkTertiary = Color(0xFFE2E8F0),
            darkContainer = Color(0xFF1E293B)
        )

        val all: List<AccentTheme> = listOf(Royal, Indigo, Emerald, Amber, Rose, Slate)

        fun byId(id: String?): AccentTheme = all.firstOrNull { it.id == id } ?: Royal
    }
}
