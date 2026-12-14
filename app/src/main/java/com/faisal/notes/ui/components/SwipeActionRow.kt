package com.faisal.notes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val FLING_COMMIT = 900f
private const val COMMIT_FRACTION = 0.34f

@Composable
fun SwipeActionRow(
    rightIcon: ImageVector,
    rightTint: Color,
    leftIcon: ImageVector,
    leftTint: Color,
    onSwipeRight: (() -> Unit)?,
    onSwipeLeft: (() -> Unit)?,
    rightLabel: String,
    leftLabel: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier.fillMaxWidth(), content = content)
        return
    }
    val scope = rememberCoroutineScope()
    val haptics = rememberControlHaptics()
    val offset = remember { Animatable(0f) }
    val settleJob = remember { arrayOfNulls<Job>(1) }
    val committing = remember { booleanArrayOf(false) }
    val rightNow = rememberUpdatedState(onSwipeRight)
    val leftNow = rememberUpdatedState(onSwipeLeft)
    val rowWidthPxState = remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { rowWidthPxState.floatValue = it.width.toFloat().coerceAtLeast(1f) }
            .semantics {
                customActions = buildList {
                    if (onSwipeRight != null) add(CustomAccessibilityAction(rightLabel) { onSwipeRight(); true })
                    if (onSwipeLeft != null) add(CustomAccessibilityAction(leftLabel) { onSwipeLeft(); true })
                }
            }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .matchParentSize(),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = rightIcon,
                contentDescription = rightLabel,
                tint = rightTint,
                modifier = Modifier
                    .padding(start = 22.dp)
                    .size(26.dp)
                    .graphicsLayer {
                        val threshold = (rowWidthPxState.floatValue * COMMIT_FRACTION).coerceAtLeast(1f)
                        val pull = (offset.value / threshold).coerceIn(0f, 1f)
                        scaleX = 0.65f + 0.35f * pull
                        scaleY = 0.65f + 0.35f * pull
                        alpha = pull
                    }
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .matchParentSize(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = leftIcon,
                contentDescription = leftLabel,
                tint = leftTint,
                modifier = Modifier
                    .padding(end = 22.dp)
                    .size(26.dp)
                    .graphicsLayer {
                        val threshold = (rowWidthPxState.floatValue * COMMIT_FRACTION).coerceAtLeast(1f)
                        val pull = (-offset.value / threshold).coerceIn(0f, 1f)
                        scaleX = 0.65f + 0.35f * pull
                        scaleY = 0.65f + 0.35f * pull
                        alpha = pull
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = offset.value }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val widthPx = rowWidthPxState.floatValue.coerceAtLeast(1f)
                        val commitPx = widthPx * COMMIT_FRACTION
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (committing[0]) return@awaitEachGesture
                        settleJob[0]?.cancel()
                        var dx = offset.value
                        var dy = 0f
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, Offset.Zero)
                        val lockSlop = viewConfiguration.touchSlop
                        var locked = false
                        var pastCommit = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val step = change.positionChangeIgnoreConsumed()
                            dx += step.x
                            dy += step.y
                            tracker.addPosition(change.uptimeMillis, Offset(dx, dy))
                            if (!locked && change.isConsumed) break
                            if (!locked) {
                                if (abs(dx - offset.value) < lockSlop && abs(dy) < lockSlop) {
                                    if (!change.pressed) break
                                    continue
                                }
                                if (abs(dx - offset.value) >= abs(dy) * 1.8f) {
                                    locked = true
                                } else {
                                    break
                                }
                            }
                            if (locked) {
                                change.consume()
                                val pulled = MotionPhysics.dragBeyond(dx, commitPx, commitPx)
                                scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo(pulled) }
                                val past = abs(pulled) >= commitPx
                                if (past != pastCommit) {
                                    pastCommit = past
                                    haptics.tick()
                                }
                            }
                            if (!change.pressed) break
                        }
                        if (!locked) {
                            if (offset.value != 0f) {
                                settleJob[0] = scope.launch { offset.animateTo(0f, MotionSprings.SettleBack) }
                            }
                            return@awaitEachGesture
                        }
                        val velocity = tracker.calculateVelocity().x
                        val pulled = offset.value
                        val rowSpeed = velocity * if (abs(dx) <= commitPx) {
                            1f
                        } else {
                            MotionPhysics.rubberBandSlope(abs(dx) - commitPx, commitPx, MotionPhysics.BEYOND_CONSTANT)
                        }
                        val commit = abs(pulled) >= commitPx || abs(velocity) > FLING_COMMIT
                        if (!commit) {
                            settleJob[0] = scope.launch {
                                offset.animateTo(0f, MotionSprings.SettleBack, initialVelocity = rowSpeed)
                            }
                            return@awaitEachGesture
                        }
                        val isRight = if (abs(pulled) > 1f) pulled > 0f else velocity > 0f
                        if (isRight) {
                            haptics.toggle(true)
                            rightNow.value?.invoke()
                            settleJob[0] = scope.launch {
                                offset.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f), initialVelocity = rowSpeed)
                            }
                        } else {
                            val action = leftNow.value
                            if (action == null) {
                                settleJob[0] = scope.launch {
                                    offset.animateTo(0f, MotionSprings.SettleBack, initialVelocity = rowSpeed)
                                }
                            } else {
                                haptics.toggle(true)
                                committing[0] = true
                                settleJob[0] = scope.launch {
                                    try {
                                        offset.animateTo(-widthPx * 1.1f, tween(170, easing = FastOutLinearInEasing))
                                        action()
                                        offset.snapTo(0f)
                                    } finally {
                                        committing[0] = false
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            content()
        }
    }
}
