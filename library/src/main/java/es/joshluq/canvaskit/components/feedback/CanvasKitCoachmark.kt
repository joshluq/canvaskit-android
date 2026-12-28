package es.joshluq.canvaskit.components.feedback

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

/**
 * Rich contextual onboarding bubble (coachmark) built for the Atelier Design System.
 *
 * Designed for step-by-step product tours and feature discovery. Features a Slot API for
 * primary/secondary actions, an optional [stepIndicator] (e.g., `"1 de 3"`), pure-motion
 * dismiss control with a minimum 48dp touch target, and subtle haptic feedback on appearance.
 *
 * @param title Bold headline summarizing the highlighted feature.
 * @param description Explanatory body copy providing contextual guidance.
 * @param modifier [Modifier] applied to the root coachmark bubble.
 * @param stepIndicator Optional step counter label (e.g., `"1 de 3"`).
 * @param primaryAction Optional primary action slot (e.g., "Entendido" or "Siguiente").
 * @param secondaryAction Optional secondary action slot (e.g., "Omitir").
 * @param showArrow Whether to draw the 6dp directional caret pointing toward the anchor.
 * @param dismissContentDescription Accessible description for the close icon button.
 * @param onDismiss Callback invoked when the user dismisses the coachmark.
 */
@Composable
fun CanvasKitCoachmark(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    stepIndicator: String? = null,
    primaryAction: (@Composable () -> Unit)? = null,
    secondaryAction: (@Composable () -> Unit)? = null,
    showArrow: Boolean = true,
    dismissContentDescription: String = "Cerrar",
    onDismiss: () -> Unit,
) {
    val colors = CanvasKitTheme.colors
    val typography = CanvasKitTheme.typography
    val spacing = CanvasKitTheme.spacing
    val haptics = CanvasKitTheme.haptics
    val placement = LocalTooltipPlacement.current
    val density = LocalDensity.current

    LaunchedEffect(Unit) {
        haptics.tick()
    }

    val caretHeight = if (showArrow) 6.dp else 0.dp
    val caretWidth = 12.dp
    val cornerRadiusPx = with(density) { 8.dp.toPx() }

    val bubbleShape =
        TooltipBubbleShape(
            resolvedPosition = placement.resolvedPosition,
            caretOffsetPx = placement.caretOffsetPx,
            cornerRadiusPx = cornerRadiusPx,
            caretHeight = caretHeight,
            caretWidth = caretWidth,
            showArrow = showArrow,
        )

    val extraTop = if (showArrow && placement.resolvedPosition == CanvasKitTooltipPosition.Bottom) caretHeight else 0.dp
    val extraBottom = if (showArrow && placement.resolvedPosition == CanvasKitTooltipPosition.Top) caretHeight else 0.dp
    val extraStart = if (showArrow && placement.resolvedPosition == CanvasKitTooltipPosition.End) caretHeight else 0.dp
    val extraEnd = if (showArrow && placement.resolvedPosition == CanvasKitTooltipPosition.Start) caretHeight else 0.dp

    Column(
        modifier =
            modifier
                .widthIn(min = 220.dp, max = 320.dp)
                .wrapContentHeight()
                .background(
                    color = colors.backgroundInverse,
                    shape = bubbleShape,
                ).padding(
                    start = spacing.md + extraStart,
                    end = spacing.md + extraEnd,
                    top = spacing.sm + extraTop,
                    bottom = spacing.md + extraBottom,
                ).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (stepIndicator != null) {
                BasicText(
                    text = stepIndicator,
                    style =
                        typography.labelSmall.copy(
                            color = colors.textInverse.copy(alpha = 0.78f),
                        ),
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            CoachmarkDismissButton(
                tint = colors.textInverse,
                contentDescription = dismissContentDescription,
                onClick = onDismiss,
            )
        }

        BasicText(
            text = title,
            style = typography.labelLarge.copy(color = colors.textInverse),
        )

        Spacer(modifier = Modifier.height(spacing.xxs))

        BasicText(
            text = description,
            style =
                typography.bodyMedium.copy(
                    color = colors.textInverse.copy(alpha = 0.9f),
                ),
        )

        if (primaryAction != null || secondaryAction != null) {
            Spacer(modifier = Modifier.height(spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                secondaryAction?.invoke()
                primaryAction?.invoke()
            }
        }
    }
}

/**
 * Full-screen scrim overlay with an optional illuminated spotlight cutout around [targetBounds].
 *
 * Uses [CompositingStrategy.Offscreen] and [BlendMode.Clear] so the anchored element remains
 * visually highlighted while the rest of the screen is dimmed. Tapping anywhere on the scrim
 * invokes [onDismiss].
 *
 * @param visible Whether the spotlight scrim is displayed.
 * @param targetBounds Window-space [Rect] of the anchor element to illuminate, or `null` for a
 *   uniform scrim without a cutout.
 * @param onDismiss Callback invoked when the user taps on the scrim.
 * @param modifier [Modifier] applied to the overlay container.
 * @param spotlightPadding Extra padding around [targetBounds] for the illuminated halo.
 * @param spotlightCornerRadius Corner radius of the spotlight cutout.
 */
@Composable
fun CanvasKitCoachmarkSpotlight(
    visible: Boolean,
    targetBounds: Rect?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    spotlightPadding: Dp = 8.dp,
    spotlightCornerRadius: Dp = 12.dp,
) {
    val scrimColor = CanvasKitTheme.colors.scrim
    val motion = CanvasKitTheme.motion

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = motion.short2)),
        exit = fadeOut(animationSpec = tween(durationMillis = motion.short1)),
        modifier = modifier,
    ) {
        val density = LocalDensity.current
        val paddingPx = with(density) { spotlightPadding.toPx() }
        val radiusPx = with(density) { spotlightCornerRadius.toPx() }

        Canvas(
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .pointerInput(onDismiss) {
                        detectTapGestures(onTap = { onDismiss() })
                    },
        ) {
            drawRect(color = scrimColor)

            if (targetBounds != null && !targetBounds.isEmpty) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(targetBounds.left - paddingPx, targetBounds.top - paddingPx),
                    size =
                        Size(
                            width = targetBounds.width + paddingPx * 2f,
                            height = targetBounds.height + paddingPx * 2f,
                        ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    blendMode = BlendMode.Clear,
                )
            }
        }
    }
}

@Composable
private fun CoachmarkDismissButton(
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motion = CanvasKitTheme.motion
    val scale by animateFloatAsState(
        targetValue = if (isPressed) motion.pressedScale else 1f,
        animationSpec = spring(),
        label = "coachmark_dismiss_scale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ).semantics {
                    role = Role.Button
                    this.contentDescription = contentDescription
                },
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val stroke = 2.dp.toPx()
            drawLine(
                color = tint,
                start = Offset.Zero,
                end = Offset(size.width, size.height),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(size.width, 0f),
                end = Offset(0f, size.height),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
