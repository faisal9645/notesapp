package com.faisal.notes.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.sp

@Immutable
internal class ResponsiveTextDensity(
    private val system: Density,
    widthDp: Int
) : Density {
    override val density: Float = system.density
    override val fontScale: Float = system.fontScale

    private val room = ((widthDp - 320f) / 280f).coerceIn(0f, 1f)
    private val bodySlope = 0.875f + 0.125f * room
    private val headingSlope = 0.65f + 0.35f * room
    private val bodyEnd = 12f + 8f * bodySlope

    private fun fit(size: Float): Float = when {
        size <= 12f -> size
        size <= 20f -> 12f + (size - 12f) * bodySlope
        else -> bodyEnd + (size - 20f) * headingSlope
    }

    private fun unfit(size: Float): Float = when {
        size <= 12f -> size
        size <= bodyEnd -> 12f + (size - 12f) / bodySlope
        else -> 20f + (size - bodyEnd) / headingSlope
    }

    override fun TextUnit.toDp(): Dp {
        check(type == TextUnitType.Sp) { "Only Sp can convert to Dp" }
        val fitted = fit(value).sp
        return with(system) { fitted.toDp() }
    }

    override fun Dp.toSp(): TextUnit {
        val systemSp = with(system) { this@toSp.toSp() }
        return unfit(systemSp.value).sp
    }
}
