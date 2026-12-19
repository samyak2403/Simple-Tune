package com.samyak.simpletube.ui.component

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val TrackWidth = 52.dp
private val TrackHeight = 32.dp
private val ThumbPadding = 2.dp
private val ThumbDiameter = TrackHeight - ThumbPadding * 2
private val ThumbPressedWidth = ThumbDiameter + 5.dp

@Composable
fun AppleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val rtlSign = if (isRtl) -1f else 1f
    val coroutineScope = rememberCoroutineScope()

    val currentChecked by rememberUpdatedState(checked)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)

    val trackWidthPx = with(density) { TrackWidth.toPx() }
    val thumbPaddingPx = with(density) { ThumbPadding.toPx() }
    val thumbDiameterPx = with(density) { ThumbDiameter.toPx() }
    val travelPx = (trackWidthPx - thumbPaddingPx * 2f - thumbDiameterPx).coerceAtLeast(1f)

    val thumbFraction = remember { Animatable(if (checked) 1f else 0f) }
    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "AppleSwitchPress",
    )

    // Sync external state changes (e.g. row tap or preference update) from live position.
    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (!isDragging && thumbFraction.targetValue != target) {
            if (ValueAnimator.areAnimatorsEnabled()) {
                thumbFraction.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 500f,
                    ),
                )
            } else {
                thumbFraction.snapTo(target)
            }
        }
    }

    val checkedTrackColor = MaterialTheme.colorScheme.primary
    val uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val onIndicatorColor = MaterialTheme.colorScheme.onPrimary
    val offIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant
    val uncheckedRimColor = MaterialTheme.colorScheme.outlineVariant

    val fraction = thumbFraction.value.coerceIn(0f, 1f)
    val trackColor = lerp(uncheckedTrackColor, checkedTrackColor, fraction)
    val thumbWidthDp = lerp(ThumbDiameter.value, ThumbPressedWidth.value, pressProgress).dp
    val thumbWidthPx = with(density) { thumbWidthDp.toPx() }
    val thumbOffsetX = if (isRtl) {
        trackWidthPx - thumbPaddingPx - thumbWidthPx - fraction * (trackWidthPx - thumbPaddingPx * 2f - thumbWidthPx)
    } else {
        thumbPaddingPx + fraction * (trackWidthPx - thumbPaddingPx * 2f - thumbWidthPx)
    }

    Box(
        modifier = modifier
            .size(width = TrackWidth, height = TrackHeight)
            .alpha(if (enabled) 1f else 0.55f)
            .semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                if (enabled && currentOnCheckedChange != null) {
                    onClick {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnCheckedChange?.invoke(!currentChecked)
                        true
                    }
                }
            }
            .pointerInput(enabled) {
                if (!enabled || currentOnCheckedChange == null) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    var dragging = false
                    var localFraction = thumbFraction.value
                    var totalDx = 0f
                    var totalDy = 0f
                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPosition(down.uptimeMillis, down.position)

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                                ?: break

                            if (!change.pressed) {
                                val animatorsOn = ValueAnimator.areAnimatorsEnabled()
                                if (dragging) {
                                    val vx = velocityTracker.calculateVelocity().x * rtlSign
                                    // Exponential momentum projection scaled to switch travel distance.
                                    val projectedPx =
                                        localFraction * travelPx + (vx / 1000f) * (0.95f / 0.05f)
                                    val targetChecked = projectedPx >= travelPx * 0.5f
                                    val targetFraction = if (targetChecked) 1f else 0f
                                    val hasMomentum = abs(vx) > 250f

                                    if (targetChecked != currentChecked) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentOnCheckedChange?.invoke(targetChecked)
                                    }
                                    coroutineScope.launch {
                                        if (animatorsOn) {
                                            thumbFraction.animateTo(
                                                targetValue = targetFraction,
                                                animationSpec = spring(
                                                    dampingRatio = if (hasMomentum) 0.8f else Spring.DampingRatioNoBouncy,
                                                    stiffness = 500f,
                                                ),
                                                initialVelocity = vx / travelPx,
                                            )
                                        } else {
                                            thumbFraction.snapTo(targetFraction)
                                        }
                                    }
                                } else {
                                    change.consume()
                                    val targetChecked = !currentChecked
                                    val targetFraction = if (targetChecked) 1f else 0f
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentOnCheckedChange?.invoke(targetChecked)
                                    coroutineScope.launch {
                                        if (animatorsOn) {
                                            thumbFraction.animateTo(
                                                targetValue = targetFraction,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = 500f,
                                                ),
                                            )
                                        } else {
                                            thumbFraction.snapTo(targetFraction)
                                        }
                                    }
                                }
                                break
                            }

                            if (change.isConsumed) {
                                val resetTarget = if (currentChecked) 1f else 0f
                                coroutineScope.launch {
                                    if (ValueAnimator.areAnimatorsEnabled()) {
                                        thumbFraction.animateTo(resetTarget)
                                    } else {
                                        thumbFraction.snapTo(resetTarget)
                                    }
                                }
                                break
                            }

                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            velocityTracker.addPosition(change.uptimeMillis, change.position)

                            if (!dragging) {
                                val slop = viewConfiguration.touchSlop
                                if (abs(totalDx) > slop && abs(totalDx) >= abs(totalDy)) {
                                    dragging = true
                                    isDragging = true
                                    change.consume()
                                    localFraction =
                                        (localFraction + (totalDx * rtlSign) / travelPx).coerceIn(0f, 1f)
                                    val snapTarget = localFraction
                                    coroutineScope.launch {
                                        thumbFraction.snapTo(snapTarget)
                                    }
                                } else if (abs(totalDy) > slop) {
                                    // Yield vertical gesture to parent scroll containers.
                                    break
                                }
                            } else {
                                change.consume()
                                localFraction =
                                    (localFraction + (delta.x * rtlSign) / travelPx).coerceIn(0f, 1f)
                                val snapTarget = localFraction
                                coroutineScope.launch {
                                    thumbFraction.snapTo(snapTarget)
                                }
                            }
                        }
                    } finally {
                        isPressed = false
                        isDragging = false
                    }
                }
            },
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
        ) {
            drawRect(color = trackColor)

            // Subtle top-edge inner depth matching the recessed pill track.
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = size.height * 0.35f,
                )
            )

            // Subtle outer rim so unchecked tracks stay crisp against matching surfaces.
            val borderColor = lerp(
                uncheckedRimColor.copy(alpha = 0.6f),
                Color.Black.copy(alpha = 0.08f),
                fraction,
            )
            drawRoundRect(
                color = borderColor,
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                style = Stroke(width = 1.dp.toPx()),
            )

            // ON indicator ("|") on the leading side of the track.
            val onAlpha = ((fraction - 0.35f) / 0.65f).coerceIn(0f, 1f)
            if (onAlpha > 0f) {
                val barWidth = 2.dp.toPx()
                val barHeight = 10.dp.toPx()
                val centerX = if (isRtl) size.width - 13.dp.toPx() else 13.dp.toPx()
                drawRoundRect(
                    color = onIndicatorColor.copy(alpha = onAlpha),
                    topLeft = Offset(centerX - barWidth / 2f, (size.height - barHeight) / 2f),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }

            // OFF indicator ("O") on the trailing side of the track.
            val offAlpha = ((0.65f - fraction) / 0.65f).coerceIn(0f, 1f)
            if (offAlpha > 0f) {
                val ringRadius = 4.dp.toPx()
                val centerX = if (isRtl) 13.dp.toPx() else size.width - 13.dp.toPx()
                drawCircle(
                    color = offIndicatorColor.copy(alpha = 0.55f * offAlpha),
                    radius = ringRadius,
                    center = Offset(centerX, size.height / 2f),
                    style = Stroke(width = 1.8.dp.toPx()),
                )
            }
        }

        // Circular white thumb with soft elevation shadow.
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = thumbOffsetX.roundToInt(),
                        y = thumbPaddingPx.roundToInt(),
                    )
                }
                .size(width = thumbWidthDp, height = ThumbDiameter)
                .shadow(
                    elevation = if (enabled) 3.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.28f),
                )
                .background(color = Color.White, shape = CircleShape)
                .border(
                    width = 0.5.dp,
                    color = Color.Black.copy(alpha = 0.06f),
                    shape = CircleShape,
                ),
        )
    }
}
