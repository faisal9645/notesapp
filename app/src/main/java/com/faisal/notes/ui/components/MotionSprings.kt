package com.faisal.notes.ui.components

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

internal object MotionSprings {
    val SettleBack: SpringSpec<Float> = spring(dampingRatio = 0.78f, stiffness = 380f)
}
