package com.faisal.notes.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Signature electric blue palette (light/dark gradients and brand logo)
val DayBlueSecondary = Color(0xFF217DD1)
val DayBluePrimary = Color(0xFF2B41DD)
val DayBlueTertiary = Color(0xFF312BDA)

val DarkBlueSecondary = Color(0xFF134E82)
val DarkBluePrimary = Color(0xFF17288E)
val DarkBlueTertiary = Color(0xFF1C178B)
val DarkBlueText = Color(0xFF9DB7FF)

val BrandLogoCyan = Color(0xFF1FC8FF)
val BrandLogoBlue = Color(0xFF2563FF)
val BrandLogoViolet = Color(0xFF3B1FF5)

// Pure white light surfaces
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOnBackground = Color(0xFF18181B)
val LightOnSurface = Color(0xFF18181B)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFE2E8F0)
val LightOutlineVariant = Color(0xFFEDF2F7)

// Dark midnight & AMOLED pure black surfaces
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF000000)
val DarkSurfaceVariant = Color(0xFF0A0D16)
val DarkOnBackground = Color(0xFFFFFFFF)
val DarkOnSurface = Color(0xFFFFFFFF)
val DarkOnSurfaceVariant = Color(0xFFE2E8F0)
val DarkOutline = Color(0xFF262626)
val DarkOutlineVariant = Color(0xFF171717)

val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF000000)
val AmoledSurfaceVariant = Color(0xFF141414)
val AmoledOnBackground = Color(0xFFFFFFFF)
val AmoledOnSurface = Color(0xFFFFFFFF)
val AmoledOnSurfaceVariant = Color(0xFFD4D4D4)
val AmoledOutline = Color(0xFF262626)
val AmoledOutlineVariant = Color(0xFF171717)

// Semantic colors
val SuccessEmerald = Color(0xFF10B981)
val DangerRose = Color(0xFFEF4444)

@Composable
@ReadOnlyComposable
fun isAppInDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Readable accent color for small text and icons on light or dark/black surfaces. */
val ColorScheme.primaryText: Color
    @Composable
    @ReadOnlyComposable
    get() = if (isAppInDark()) LocalAccentTheme.current.darkText else primary

@Composable
fun accentGradient(): Brush {
    val accent = LocalAccentTheme.current
    val isDark = isAppInDark()
    val isAmoled = LocalAmoledBlack.current
    return accent.gradient(isDark = isDark, isAmoled = isAmoled)
}
