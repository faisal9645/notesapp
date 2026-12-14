package com.faisal.notes.ui.components

import androidx.compose.animation.core.AnimationScope
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sqrt

private const val LANDING_SPEED_DP = 140f
private const val LANDING_DAMPING = 0.58f
private const val LANDING_STIFFNESS = 260f
private const val BRAKE_WINDOW_NANOS = 48_000_000L

private val JellyLanding = spring(
    dampingRatio = LANDING_DAMPING,
    stiffness = LANDING_STIFFNESS,
    visibilityThreshold = 0.5f
)

private val FullSpeedScroll = object : MotionDurationScale {
    override val scaleFactor: Float get() = 1f
}

@Composable
fun rememberSoftLandingFlingBehavior(): FlingBehavior {
    val plain = ScrollableDefaults.flingBehavior()
    val context = LocalContext.current
    val disabled = remember(context) { context.areAnimationsDisabled() }
    val decay = rememberSplineBasedDecay<Float>()
    val landingSpeedPx = with(LocalDensity.current) { LANDING_SPEED_DP.dp.toPx() }
    return remember(disabled, plain, decay, landingSpeedPx) {
        if (disabled) plain else SoftLandingFlingBehavior(decay, landingSpeedPx)
    }
}

private class SoftLandingFlingBehavior(
    private val decay: DecayAnimationSpec<Float>,
    private val landingSpeedPx: Float
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        if (abs(initialVelocity) <= 1f) return initialVelocity
        return withContext(FullSpeedScroll) {
            val motion = AnimationState(initialValue = 0f, initialVelocity = initialVelocity)
            var lastValue = 0f
            var blocked = false
            var glideNanos = 0L

            fun AnimationScope<Float, AnimationVector1D>.scrollStep() {
                val delta = value - lastValue
                val consumed = scrollBy(delta)
                lastValue = value
                if (abs(delta - consumed) > 0.5f) {
                    blocked = true
                    cancelAnimation()
                }
            }

            motion.animateDecay(decay) {
                scrollStep()
                glideNanos = lastFrameTimeNanos - startTimeNanos
                if (abs(velocity) < landingSpeedPx) cancelAnimation()
            }

            val speed = motion.velocity
            if (blocked || abs(speed) <= 1f) return@withContext speed
            val rest = jellyLandingRest(speed, glideBraking(initialVelocity, glideNanos))
            motion.animateTo(motion.value + rest, JellyLanding, sequentialAnimation = true) {
                scrollStep()
            }
            if (blocked) motion.velocity else 0f
        }
    }

    private fun jellyLandingRest(speed: Float, braking: Float): Float {
        val ahead = (2f * LANDING_DAMPING * sqrt(LANDING_STIFFNESS) * abs(speed) - braking) / LANDING_STIFFNESS
        return ahead.coerceAtLeast(0f) * speed.sign
    }

    private fun glideBraking(initialVelocity: Float, playNanos: Long): Float {
        val glide = decay.vectorize(Float.VectorConverter)
        val start = AnimationVector1D(initialVelocity)
        val zero = AnimationVector1D(0f)
        val from = if (playNanos >= BRAKE_WINDOW_NANOS / 2) {
            (playNanos - BRAKE_WINDOW_NANOS).coerceAtLeast(0L)
        } else {
            playNanos
        }
        val to = if (from < playNanos) playNanos else playNanos + BRAKE_WINDOW_NANOS
        val before = abs(glide.getVelocityFromNanos(from, zero, start).value)
        val after = abs(glide.getVelocityFromNanos(to, zero, start).value)
        return (before - after) / ((to - from) / 1_000_000_000f)
    }
}
