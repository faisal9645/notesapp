package com.faisal.notes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.faisal.notes.data.local.NotesFontSize
import com.faisal.notes.data.local.NotesFontStyle
import com.faisal.notes.data.local.ThemeMode

val LocalAmoledBlack = staticCompositionLocalOf { false }
val LocalAccentTheme = staticCompositionLocalOf { AccentTheme.Royal }
val LocalBodyFontSize = staticCompositionLocalOf { NotesFontSize.DEFAULT }

@Composable
fun NotesTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    accentTheme: AccentTheme = AccentTheme.Royal,
    fontStyle: NotesFontStyle = NotesFontStyle.ROUNDED,
    fontSize: NotesFontSize = NotesFontSize.DEFAULT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == ThemeMode.AMOLED

    val colorScheme = remember(isDark, isAmoled, accentTheme) {
        when {
            !isDark -> lightColorScheme(
                primary = accentTheme.lightPrimary,
                onPrimary = Color.White,
                primaryContainer = accentTheme.lightContainer,
                onPrimaryContainer = accentTheme.lightPrimary,
                secondary = accentTheme.lightSecondary,
                onSecondary = Color.White,
                secondaryContainer = accentTheme.lightContainer,
                onSecondaryContainer = LightOnSurface,
                tertiary = accentTheme.lightTertiary,
                onTertiary = Color.White,
                background = LightBackground,
                onBackground = LightOnBackground,
                surface = LightSurface,
                onSurface = LightOnSurface,
                surfaceVariant = LightSurfaceVariant,
                onSurfaceVariant = LightOnSurfaceVariant,
                surfaceTint = Color.Transparent,
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFFAFBFD),
                surfaceContainer = Color(0xFFF8FAFC),
                surfaceContainerHigh = Color(0xFFF1F5F9),
                surfaceContainerHighest = Color(0xFFE2E8F0),
                outline = LightOutline,
                outlineVariant = LightOutlineVariant,
                error = DangerRose,
                onError = Color.White
            )
            isAmoled -> darkColorScheme(
                primary = accentTheme.darkPrimary,
                onPrimary = if (accentTheme.id == "slate" || accentTheme.id == "amber") Color(0xFF09090B) else Color.White,
                primaryContainer = accentTheme.darkContainer,
                onPrimaryContainer = Color.White,
                secondary = accentTheme.darkSecondary,
                onSecondary = Color.White,
                tertiary = accentTheme.darkTertiary,
                background = AmoledBackground,
                onBackground = AmoledOnBackground,
                surface = AmoledSurface,
                onSurface = AmoledOnSurface,
                surfaceVariant = AmoledSurfaceVariant,
                onSurfaceVariant = AmoledOnSurfaceVariant,
                surfaceTint = Color.Transparent,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF070709),
                surfaceContainer = Color(0xFF0D0D10),
                surfaceContainerHigh = Color(0xFF141418),
                surfaceContainerHighest = Color(0xFF1C1C22),
                outline = AmoledOutline,
                outlineVariant = AmoledOutlineVariant,
                error = Color(0xFFF87171),
                onError = Color(0xFF450A0A)
            )
            else -> darkColorScheme(
                primary = accentTheme.darkPrimary,
                onPrimary = if (accentTheme.id == "slate" || accentTheme.id == "amber") Color(0xFF0F172A) else Color.White,
                primaryContainer = accentTheme.darkContainer,
                onPrimaryContainer = Color.White,
                secondary = accentTheme.darkSecondary,
                onSecondary = Color.White,
                tertiary = accentTheme.darkTertiary,
                background = DarkBackground,
                onBackground = DarkOnBackground,
                surface = DarkSurface,
                onSurface = DarkOnSurface,
                surfaceVariant = DarkSurfaceVariant,
                onSurfaceVariant = DarkOnSurfaceVariant,
                surfaceTint = Color.Transparent,
                surfaceContainerLowest = Color(0xFF070B14),
                surfaceContainerLow = Color(0xFF0E1525),
                surfaceContainer = Color(0xFF111827),
                surfaceContainerHigh = Color(0xFF182235),
                surfaceContainerHighest = Color(0xFF1F2B42),
                outline = DarkOutline,
                outlineVariant = DarkOutlineVariant,
                error = Color(0xFFF87171),
                onError = Color(0xFF450A0A)
            )
        }
    }

    val typography = remember(fontStyle) { buildNotesTypography(fontStyle) }
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val widthDp = configuration.smallestScreenWidthDp.takeIf { it > 0 }
        ?: configuration.screenWidthDp.coerceAtLeast(1)
    val responsiveDensity = remember(density, widthDp) {
        ResponsiveTextDensity(density, widthDp)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalDensity provides responsiveDensity,
        LocalAmoledBlack provides isAmoled,
        LocalAccentTheme provides accentTheme,
        LocalBodyFontSize provides fontSize
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
