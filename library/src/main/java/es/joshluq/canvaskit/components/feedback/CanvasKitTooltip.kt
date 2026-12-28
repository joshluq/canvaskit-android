package es.joshluq.canvaskit.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

/**
 * Atomic, high-contrast contextual tooltip bubble built for the Atelier Design System.
 *
 * Uses [CanvasKitTheme.colors.backgroundInverse] and [CanvasKitTheme.colors.textInverse] to
 * guarantee WCAG AA contrast (>= 4.5:1) in both Light and Dark modes, and renders a directional
 * 6dp caret aligned to the anchor element when placed inside [CanvasKitTooltipBox].
 *
 * @param text Brief explanatory text displayed inside the tooltip.
 * @param modifier [Modifier] applied to the root bubble container.
 * @param showArrow Whether to draw the 6dp directional caret pointing toward the anchor.
 */
@Composable
fun CanvasKitTooltip(
    text: String,
    modifier: Modifier = Modifier,
    showArrow: Boolean = true,
) {
    val colors = CanvasKitTheme.colors
    val typography = CanvasKitTheme.typography
    val spacing = CanvasKitTheme.spacing
    val placement = LocalTooltipPlacement.current
    val density = LocalDensity.current

    val caretHeight = if (showArrow) 6.dp else 0.dp
    val caretWidth = 12.dp
    val cornerRadiusPx = with(density) { 4.dp.toPx() }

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

    Box(
        modifier =
            modifier
                .widthIn(max = 280.dp)
                .wrapContentHeight()
                .background(
                    color = colors.backgroundInverse,
                    shape = bubbleShape,
                ).padding(
                    start = spacing.sm + extraStart,
                    end = spacing.sm + extraEnd,
                    top = spacing.xs + extraTop,
                    bottom = spacing.xs + extraBottom,
                ).semantics {
                    liveRegion = LiveRegionMode.Polite
                },
    ) {
        BasicText(
            text = text,
            style = typography.labelSmall.copy(color = colors.textInverse),
        )
    }
}

/**
 * Custom [Shape] that draws a rounded-rectangle tooltip bubble with an optional directional caret.
 */
internal class TooltipBubbleShape(
    private val resolvedPosition: CanvasKitTooltipPosition,
    private val caretOffsetPx: Float,
    private val cornerRadiusPx: Float,
    private val caretHeight: Dp,
    private val caretWidth: Dp,
    private val showArrow: Boolean,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val caretH = if (showArrow) with(density) { caretHeight.toPx() } else 0f
        val caretHalfW = with(density) { (caretWidth / 2).toPx() }
        val isRtl = layoutDirection == LayoutDirection.Rtl

        val bodyLeft =
            when {
                !showArrow -> 0f
                resolvedPosition == CanvasKitTooltipPosition.End && !isRtl -> caretH
                resolvedPosition == CanvasKitTooltipPosition.Start && isRtl -> caretH
                else -> 0f
            }
        val bodyRight =
            when {
                !showArrow -> size.width
                resolvedPosition == CanvasKitTooltipPosition.Start && !isRtl -> size.width - caretH
                resolvedPosition == CanvasKitTooltipPosition.End && isRtl -> size.width - caretH
                else -> size.width
            }
        val bodyTop = if (showArrow && resolvedPosition == CanvasKitTooltipPosition.Bottom) caretH else 0f
        val bodyBottom = if (showArrow && resolvedPosition == CanvasKitTooltipPosition.Top) size.height - caretH else size.height

        val path =
            Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(bodyLeft, bodyTop, bodyRight, bodyBottom),
                        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    ),
                )

                if (showArrow && caretH > 0f) {
                    val safeInset = cornerRadiusPx + caretHalfW
                    when (resolvedPosition) {
                        CanvasKitTooltipPosition.Top -> {
                            val cx =
                                if (caretOffsetPx > 0f) {
                                    caretOffsetPx.coerceIn(safeInset, (size.width - safeInset).coerceAtLeast(safeInset))
                                } else {
                                    size.width / 2f
                                }
                            moveTo(cx - caretHalfW, bodyBottom)
                            lineTo(cx, size.height)
                            lineTo(cx + caretHalfW, bodyBottom)
                            close()
                        }

                        CanvasKitTooltipPosition.Bottom -> {
                            val cx =
                                if (caretOffsetPx > 0f) {
                                    caretOffsetPx.coerceIn(safeInset, (size.width - safeInset).coerceAtLeast(safeInset))
                                } else {
                                    size.width / 2f
                                }
                            moveTo(cx - caretHalfW, bodyTop)
                            lineTo(cx, 0f)
                            lineTo(cx + caretHalfW, bodyTop)
                            close()
                        }

                        CanvasKitTooltipPosition.Start -> {
                            val cy =
                                if (caretOffsetPx > 0f) {
                                    caretOffsetPx.coerceIn(safeInset, (size.height - safeInset).coerceAtLeast(safeInset))
                                } else {
                                    size.height / 2f
                                }
                            if (isRtl) {
                                moveTo(bodyLeft, cy - caretHalfW)
                                lineTo(0f, cy)
                                lineTo(bodyLeft, cy + caretHalfW)
                            } else {
                                moveTo(bodyRight, cy - caretHalfW)
                                lineTo(size.width, cy)
                                lineTo(bodyRight, cy + caretHalfW)
                            }
                            close()
                        }

                        CanvasKitTooltipPosition.End, CanvasKitTooltipPosition.Auto -> {
                            val cy =
                                if (caretOffsetPx > 0f) {
                                    caretOffsetPx.coerceIn(safeInset, (size.height - safeInset).coerceAtLeast(safeInset))
                                } else {
                                    size.height / 2f
                                }
                            if (isRtl) {
                                moveTo(bodyRight, cy - caretHalfW)
                                lineTo(size.width, cy)
                                lineTo(bodyRight, cy + caretHalfW)
                            } else {
                                moveTo(bodyLeft, cy - caretHalfW)
                                lineTo(0f, cy)
                                lineTo(bodyLeft, cy + caretHalfW)
                            }
                            close()
                        }
                    }
                }
            }
        return Outline.Generic(path)
    }
}
