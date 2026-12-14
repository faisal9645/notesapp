package com.faisal.notes.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.faisal.notes.data.local.NotesPreferences

fun Context.areAnimationsDisabled(): Boolean = runCatching {
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}.getOrDefault(false)

class ControlHaptics internal constructor(
    private val haptic: HapticFeedback,
    private val prefs: NotesPreferences
) {
    fun toggle(on: Boolean) = play(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
    fun tick() = play(HapticFeedbackType.TextHandleMove)

    private fun play(type: HapticFeedbackType) {
        if (prefs.isHapticsEnabled()) {
            haptic.performHapticFeedback(type)
        }
    }
}

@Composable
fun rememberControlHaptics(): ControlHaptics {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    return remember(haptic, context) { ControlHaptics(haptic, NotesPreferences.getInstance(context)) }
}
