package com.faisal.notes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Light surfaces (warm crisp editorial neutral)
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFE2E8F0)
val LightOutlineVariant = Color(0xFFEDF2F7)

// Dark surfaces (deep rich midnight slate)
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkOnBackground = Color(0xFFF8FAFC)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF283548)
val DarkOutlineVariant = Color(0xFF1E293B)

// Pure Black AMOLED surfaces
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF08080A)
val AmoledSurfaceVariant = Color(0xFF141418)
val AmoledOnBackground = Color(0xFFFFFFFF)
val AmoledOnSurface = Color(0xFFFFFFFF)
val AmoledOnSurfaceVariant = Color(0xFFA1A1AA)
val AmoledOutline = Color(0xFF27272A)
val AmoledOutlineVariant = Color(0xFF18181B)

// Semantic colors
val SuccessEmerald = Color(0xFF10B981)
val DangerRose = Color(0xFFEF4444)

@Composable
@ReadOnlyComposable
fun isAppInDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun accentGradient(): Brush {
    val accent = LocalAccentTheme.current
    val isDark = isAppInDark()
    return accent.gradient(isDark)
}
