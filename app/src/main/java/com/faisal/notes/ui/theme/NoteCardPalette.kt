package com.faisal.notes.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

data class NoteCardColors(
    val containerColor: Color,
    val borderColor: Color,
    val accentPrimary: Color,
    val accentContainer: Color,
    val badgeText: Color,
    val titleColor: Color,
    val contentColor: Color,
    val secondaryTextColor: Color
)

object NoteCardPalette {
    val options: List<Pair<String, String>> = listOf(
        "#FFFFFF" to "Default",
        "#BBDEFB" to "Sky",
        "#FFF9C4" to "Sun",
        "#FFCDD2" to "Coral",
        "#FFE0B2" to "Amber",
        "#C8E6C9" to "Mint",
        "#E1BEE7" to "Lavender",
        "#F8BBD0" to "Rose",
        "#B2DFDB" to "Teal",
        "#D7CCC8" to "Sand",
        "#CFD8DC" to "Slate",
        "#374151" to "Charcoal"
    )

    fun resolve(
        colorHex: String?,
        isDark: Boolean,
        isAmoled: Boolean,
        accent: AccentTheme
    ): NoteCardColors {
        val hex = (colorHex ?: "#FFFFFF").trim().uppercase()
        val accentColor = if (isDark) accent.darkPrimary else accent.lightPrimary
        val accentContainer = if (isDark) accent.darkContainer else accent.lightContainer

        if (isDark) {
            return when (hex) {
                "#FFFFFF", "#F8FAFC" -> NoteCardColors(
                    containerColor = if (isAmoled) Color(0xFF000000) else Color(0xFF050811),
                    borderColor = if (isAmoled) Color(0xFF262626) else Color(0xFF2A3854),
                    accentPrimary = if (isAmoled) accent.darkText else accentColor,
                    accentContainer = accentContainer.copy(alpha = if (isAmoled) 0.55f else 0.75f),
                    badgeText = if (isAmoled) Color(0xFFE4E4E7) else accent.darkText,
                    titleColor = Color(0xFFF8FAFC),
                    contentColor = Color(0xFFCBD5E1),
                    secondaryTextColor = Color(0xFF94A3B8)
                )
                "#FFF9C4", "#FFF59D", "#FEF08A" -> tintedDark(0xFFF59E0B, 0xFFFBBF24, 0xFFFDE68A, 0xFF78350F, isAmoled)
                "#FFCDD2", "#F87171" -> tintedDark(0xFFEF4444, 0xFFF87171, 0xFFFECACA, 0xFF7F1D1D, isAmoled)
                "#FFE0B2", "#FB923C" -> tintedDark(0xFFF97316, 0xFFFB923C, 0xFFFED7AA, 0xFF7C2D12, isAmoled)
                "#C8E6C9", "#34D399" -> tintedDark(0xFF10B981, 0xFF34D399, 0xFFA7F3D0, 0xFF064E3B, isAmoled)
                "#BBDEFB", "#42A5F5" -> tintedDark(0xFF0EA5E9, 0xFF38BDF8, 0xFFBAE6FD, 0xFF0C4A6E, isAmoled)
                "#E1BEE7", "#AB47BC" -> tintedDark(0xFFA855F7, 0xFFC084FC, 0xFFE9D5FF, 0xFF581C87, isAmoled)
                "#F8BBD0", "#F472B6" -> tintedDark(0xFFEC4899, 0xFFF472B6, 0xFFFBCFE8, 0xFF831843, isAmoled)
                "#B2DFDB", "#2DD4BF" -> tintedDark(0xFF14B8A6, 0xFF2DD4BF, 0xFF99F6E4, 0xFF134E4A, isAmoled)
                "#D7CCC8", "#A1887F" -> tintedDark(0xFF8D6E63, 0xFFA1887F, 0xFFD7CCC8, 0xFF3E2723, isAmoled)
                "#CFD8DC", "#F1F5F9" -> tintedDark(0xFF64748B, 0xFF94A3B8, 0xFFCBD5E1, 0xFF334155, isAmoled)
                "#374151", "#1E293B" -> NoteCardColors(
                    containerColor = if (isAmoled) Color(0xFF121215) else Color(0xFF181E29),
                    borderColor = Color(0xFF52525B).copy(alpha = 0.7f),
                    accentPrimary = Color(0xFFA1A1AA),
                    accentContainer = Color(0xFF27272A),
                    badgeText = Color(0xFFE4E4E7),
                    titleColor = Color(0xFFF8FAFC),
                    contentColor = Color(0xFFD4D4D8),
                    secondaryTextColor = Color(0xFF9CA3AF)
                )
                else -> {
                    val parsed = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(accentColor)
                    val fallbackBg = Color(0xFF000000)
                    NoteCardColors(
                        containerColor = parsed.copy(alpha = if (isAmoled) 0.14f else 0.2f).compositeOver(fallbackBg),
                        borderColor = parsed.copy(alpha = 0.4f),
                        accentPrimary = parsed,
                        accentContainer = parsed.copy(alpha = 0.24f),
                        badgeText = parsed,
                        titleColor = Color(0xFFF8FAFC),
                        contentColor = Color(0xFFCBD5E1),
                        secondaryTextColor = Color(0xFF94A3B8)
                    )
                }
            }
        }

        return when (hex) {
            "#FFFFFF", "#F8FAFC" -> NoteCardColors(
                containerColor = Color.White,
                borderColor = Color(0xFFE2E8F0),
                accentPrimary = accentColor,
                accentContainer = accentContainer,
                badgeText = accentColor,
                titleColor = Color(0xFF0F172A),
                contentColor = Color(0xFF334155),
                secondaryTextColor = Color(0xFF64748B)
            )
            "#FFF9C4", "#FFF59D", "#FEF08A" -> NoteCardColors(
                Color(0xFFFFFDE7), Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFFFEF3C7),
                Color(0xFF92400E), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF78350F)
            )
            "#FFCDD2", "#F87171" -> NoteCardColors(
                Color(0xFFFFF1F2), Color(0xFFFECDD3), Color(0xFFE11D48), Color(0xFFFFE4E6),
                Color(0xFF9F1239), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF9F1239)
            )
            "#FFE0B2", "#FB923C" -> NoteCardColors(
                Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFFEA580C), Color(0xFFFFEDD5),
                Color(0xFF9A3412), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF9A3412)
            )
            "#C8E6C9", "#34D399" -> NoteCardColors(
                Color(0xFFECFDF5), Color(0xFFA7F3D0), Color(0xFF059669), Color(0xFFD1FAE5),
                Color(0xFF065F46), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF065F46)
            )
            "#BBDEFB", "#42A5F5" -> NoteCardColors(
                Color(0xFFF0F9FF), Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFFE0F2FE),
                Color(0xFF075985), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF0369A1)
            )
            "#E1BEE7", "#AB47BC" -> NoteCardColors(
                Color(0xFFFAF5FF), Color(0xFFE9D5FF), Color(0xFF9333EA), Color(0xFFF3E8FF),
                Color(0xFF6B21A8), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF6B21A8)
            )
            "#F8BBD0", "#F472B6" -> NoteCardColors(
                Color(0xFFFDF2F8), Color(0xFFFBCFE8), Color(0xFFDB2777), Color(0xFFFCE7F3),
                Color(0xFF9D174D), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF9D174D)
            )
            "#B2DFDB", "#2DD4BF" -> NoteCardColors(
                Color(0xFFF0FDFA), Color(0xFF99F6E4), Color(0xFF0D9488), Color(0xFFCCFBF1),
                Color(0xFF115E59), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF115E59)
            )
            "#D7CCC8", "#A1887F" -> NoteCardColors(
                Color(0xFFF5F0EC), Color(0xFFD7CCC8), Color(0xFF6D4C41), Color(0xFFEFEBE9),
                Color(0xFF4E342E), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF4E342E)
            )
            "#CFD8DC", "#F1F5F9" -> NoteCardColors(
                Color(0xFFF1F5F9), Color(0xFFCBD5E1), Color(0xFF475569), Color(0xFFE2E8F0),
                Color(0xFF334155), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF475569)
            )
            "#374151", "#1E293B" -> NoteCardColors(
                Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF1E293B), Color(0xFFCBD5E1),
                Color(0xFF0F172A), Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155)
            )
            else -> {
                val parsed = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.White)
                NoteCardColors(
                    containerColor = parsed,
                    borderColor = Color.Black.copy(alpha = 0.08f),
                    accentPrimary = accentColor,
                    accentContainer = accentContainer,
                    badgeText = accentColor,
                    titleColor = Color(0xFF0F172A),
                    contentColor = Color(0xFF334155),
                    secondaryTextColor = Color(0xFF64748B)
                )
            }
        }
    }

    private fun tintedDark(
        borderRgb: Long,
        accentRgb: Long,
        badgeRgb: Long,
        tintRgb: Long,
        isAmoled: Boolean
    ): NoteCardColors {
        val base = if (isAmoled) Color(0xFF060608) else Color(0xFF0F172A)
        val tintColor = Color(tintRgb)
        val container = tintColor.copy(alpha = if (isAmoled) 0.24f else 0.34f).compositeOver(base)
        return NoteCardColors(
            containerColor = container,
            borderColor = Color(borderRgb).copy(alpha = if (isAmoled) 0.42f else 0.48f),
            accentPrimary = Color(accentRgb),
            accentContainer = tintColor.copy(alpha = 0.48f),
            badgeText = Color(badgeRgb),
            titleColor = Color(0xFFF8FAFC),
            contentColor = Color(0xFFD1D5DB),
            secondaryTextColor = Color(0xFF94A3B8)
        )
    }
}
