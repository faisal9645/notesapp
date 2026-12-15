package com.faisal.notes.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.faisal.notes.R
import com.faisal.notes.ui.theme.BrandLogoBlue
import com.faisal.notes.ui.theme.BrandLogoCyan
import com.faisal.notes.ui.theme.BrandLogoViolet
import com.faisal.notes.ui.theme.accentGradient

private val BrandLogoGradient = Brush.linearGradient(
    listOf(BrandLogoCyan, BrandLogoBlue, BrandLogoViolet)
)

/**
 * Renders the Notes app mark: white note card with blue lines and sky-blue pencil on the
 * cyan-to-royal-blue gradient.
 */
@Composable
fun BrandLogoIcon(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    iconScale: Float = 1.42f
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(BrandLogoGradient),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .scale(iconScale)
        )
    }
}

/** Primary action button filled with the active theme's horizontal blue gradient. */
@Composable
fun GradientActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(accentGradient())
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}
