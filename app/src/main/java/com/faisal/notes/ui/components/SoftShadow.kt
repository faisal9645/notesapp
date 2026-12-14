package com.faisal.notes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

private val SoftShadowColor = Color.Black.copy(alpha = 0.10f)

fun Modifier.softShadow(
    elevation: Dp,
    shape: Shape = RectangleShape,
    clip: Boolean = elevation > 0.dp,
    color: Color = DefaultShadowColor
): Modifier {
    val clipped = if (clip) Modifier.clip(shape) else Modifier
    if (elevation <= 0.dp) return this.then(clipped)
    val resolved = if (color != DefaultShadowColor) color else SoftShadowColor
    return this
        .dropShadow(
            shape,
            Shadow(
                radius = elevation * 1.6f,
                color = resolved,
                offset = DpOffset(0.dp, elevation * 0.45f)
            )
        )
        .then(clipped)
}
