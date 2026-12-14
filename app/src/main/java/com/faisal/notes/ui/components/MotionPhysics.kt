package com.faisal.notes.ui.components

import kotlin.math.abs
import kotlin.math.sign

internal object MotionPhysics {
    const val BEYOND_CONSTANT = 1f

    fun dragBeyond(drag: Float, stage: Float, dimension: Float = stage * 4f): Float {
        if (stage <= 0f || dimension <= 0f) return 0f
        val distance = abs(drag)
        if (distance <= stage) return drag
        val resisted = rubberBand(distance - stage, dimension, BEYOND_CONSTANT)
        return sign(drag) * (stage + abs(resisted))
    }

    fun rubberBand(distance: Float, dimension: Float, constant: Float = 0.55f): Float {
        if (dimension <= 0f) return 0f
        val d = abs(distance)
        val resisted = (1f - 1f / (d * constant / dimension + 1f)) * dimension
        return sign(distance) * resisted
    }

    fun rubberBandSlope(distance: Float, dimension: Float, constant: Float = 0.55f): Float {
        if (dimension <= 0f) return 0f
        val k = abs(distance) * constant / dimension + 1f
        return constant / (k * k)
    }
}
