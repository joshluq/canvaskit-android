package es.joshluq.canvaskit.components.feedback

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import kotlin.math.roundToInt

/**
 * Preferred placement of a contextual tooltip or coachmark relative to its anchor element.
 */
@Immutable
enum class CanvasKitTooltipPosition {
    /** Place above the anchor element, flipping to [Bottom] if vertical space is insufficient. */
    Top,

    /** Place below the anchor element, flipping to [Top] if vertical space is insufficient. */
    Bottom,

    /** Place at the start edge (left in LTR, right in RTL), flipping to [End] if needed. */
    Start,

    /** Place at the end edge (right in LTR, left in RTL), flipping to [Start] if needed. */
    End,

    /** Automatically choose the best placement based on available screen space. */
    Auto,
}

/**
 * Resolved placement geometry emitted by [CanvasKitTooltipPositionProvider] so that
 * tooltip/coachmark bubbles can align their caret and spring [TransformOrigin] accurately.
 */
@Immutable
internal data class TooltipPlacementResult(
    val offset: IntOffset = IntOffset.Zero,
    val resolvedPosition: CanvasKitTooltipPosition = CanvasKitTooltipPosition.Top,
    val caretOffsetPx: Float = 0f,
    val transformOrigin: TransformOrigin = TransformOrigin.Center,
)

/**
 * Internal [CompositionLocal] propagating resolved placement geometry from
 * [CanvasKitTooltipBox] to [CanvasKitTooltip] and [CanvasKitCoachmark].
 */
internal val LocalTooltipPlacement =
    compositionLocalOf {
        TooltipPlacementResult()
    }

/**
 * Geometric [PopupPositionProvider] for CanvasKit tooltips and coachmarks.
 *
 * Resolves the optimal side around [anchorBounds] within [windowSize], flips across axes
 * on screen-edge collision, clamps coordinates inside a safe viewport margin, and computes
 * the exact [TooltipPlacementResult.caretOffsetPx] and [TooltipPlacementResult.transformOrigin]
 * pointing toward the anchor center.
 *
 * @param preferredPosition Requested placement or [CanvasKitTooltipPosition.Auto].
 * @param anchorGapPx Spacing in pixels between the anchor bounds and the popup bubble.
 * @param screenEdgePaddingPx Minimum safe margin in pixels from the window edges.
 * @param cornerRadiusPx Bubble corner radius in pixels used to clamp the caret inside flat edges.
 * @param caretHalfWidthPx Half of the caret base width in pixels.
 * @param onPlacementResolved Callback invoked with the resolved [TooltipPlacementResult].
 */
internal class CanvasKitTooltipPositionProvider(
    private val preferredPosition: CanvasKitTooltipPosition,
    private val anchorGapPx: Int,
    private val screenEdgePaddingPx: Int,
    private val cornerRadiusPx: Float,
    private val caretHalfWidthPx: Float,
    private val onPlacementResolved: (TooltipPlacementResult) -> Unit = {},
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val result =
            computePlacement(
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupContentSize = popupContentSize,
            )
        onPlacementResolved(result)
        return result.offset
    }

    internal fun computePlacement(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): TooltipPlacementResult {
        val resolvedSide =
            resolveSide(
                preferred = preferredPosition,
                anchorBounds = anchorBounds,
                windowSize = windowSize,
                layoutDirection = layoutDirection,
                popupSize = popupContentSize,
            )

        val minX = screenEdgePaddingPx
        val maxX = (windowSize.width - popupContentSize.width - screenEdgePaddingPx).coerceAtLeast(minX)
        val minY = screenEdgePaddingPx
        val maxY = (windowSize.height - popupContentSize.height - screenEdgePaddingPx).coerceAtLeast(minY)

        val isRtl = layoutDirection == LayoutDirection.Rtl
        val anchorCenterX = anchorBounds.left + anchorBounds.width / 2f
        val anchorCenterY = anchorBounds.top + anchorBounds.height / 2f

        val rawOffset =
            when (resolvedSide) {
                CanvasKitTooltipPosition.Top -> {
                    IntOffset(
                        x = (anchorCenterX - popupContentSize.width / 2f).roundToInt(),
                        y = anchorBounds.top - popupContentSize.height - anchorGapPx,
                    )
                }

                CanvasKitTooltipPosition.Bottom -> {
                    IntOffset(
                        x = (anchorCenterX - popupContentSize.width / 2f).roundToInt(),
                        y = anchorBounds.bottom + anchorGapPx,
                    )
                }

                CanvasKitTooltipPosition.Start -> {
                    val x =
                        if (isRtl) {
                            anchorBounds.right + anchorGapPx
                        } else {
                            anchorBounds.left - popupContentSize.width - anchorGapPx
                        }
                    IntOffset(
                        x = x,
                        y = (anchorCenterY - popupContentSize.height / 2f).roundToInt(),
                    )
                }

                CanvasKitTooltipPosition.End, CanvasKitTooltipPosition.Auto -> {
                    val x =
                        if (isRtl) {
                            anchorBounds.left - popupContentSize.width - anchorGapPx
                        } else {
                            anchorBounds.right + anchorGapPx
                        }
                    IntOffset(
                        x = x,
                        y = (anchorCenterY - popupContentSize.height / 2f).roundToInt(),
                    )
                }
            }

        val clampedX = rawOffset.x.coerceIn(minX, maxX)
        val clampedY = rawOffset.y.coerceIn(minY, maxY)
        val clampedOffset = IntOffset(clampedX, clampedY)

        val safeInset = cornerRadiusPx + caretHalfWidthPx
        val caretOffsetPx =
            when (resolvedSide) {
                CanvasKitTooltipPosition.Top, CanvasKitTooltipPosition.Bottom -> {
                    val maxCaret = (popupContentSize.width - safeInset).coerceAtLeast(safeInset)
                    (anchorCenterX - clampedX).coerceIn(safeInset, maxCaret)
                }

                CanvasKitTooltipPosition.Start, CanvasKitTooltipPosition.End, CanvasKitTooltipPosition.Auto -> {
                    val maxCaret = (popupContentSize.height - safeInset).coerceAtLeast(safeInset)
                    (anchorCenterY - clampedY).coerceIn(safeInset, maxCaret)
                }
            }

        val pivotX =
            when (resolvedSide) {
                CanvasKitTooltipPosition.Top, CanvasKitTooltipPosition.Bottom -> {
                    if (popupContentSize.width > 0) (caretOffsetPx / popupContentSize.width).coerceIn(0f, 1f) else 0.5f
                }

                CanvasKitTooltipPosition.Start -> {
                    if (isRtl) 0f else 1f
                }

                CanvasKitTooltipPosition.End, CanvasKitTooltipPosition.Auto -> {
                    if (isRtl) 1f else 0f
                }
            }

        val pivotY =
            when (resolvedSide) {
                CanvasKitTooltipPosition.Top -> {
                    1f
                }

                CanvasKitTooltipPosition.Bottom -> {
                    0f
                }

                CanvasKitTooltipPosition.Start, CanvasKitTooltipPosition.End, CanvasKitTooltipPosition.Auto -> {
                    if (popupContentSize.height > 0) (caretOffsetPx / popupContentSize.height).coerceIn(0f, 1f) else 0.5f
                }
            }

        return TooltipPlacementResult(
            offset = clampedOffset,
            resolvedPosition = resolvedSide,
            caretOffsetPx = caretOffsetPx,
            transformOrigin = TransformOrigin(pivotX, pivotY),
        )
    }

    private fun resolveSide(
        preferred: CanvasKitTooltipPosition,
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupSize: IntSize,
    ): CanvasKitTooltipPosition {
        val spaceAbove = anchorBounds.top - screenEdgePaddingPx
        val spaceBelow = windowSize.height - anchorBounds.bottom - screenEdgePaddingPx
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val spaceStart =
            if (isRtl) {
                windowSize.width - anchorBounds.right - screenEdgePaddingPx
            } else {
                anchorBounds.left - screenEdgePaddingPx
            }
        val spaceEnd =
            if (isRtl) {
                anchorBounds.left - screenEdgePaddingPx
            } else {
                windowSize.width - anchorBounds.right - screenEdgePaddingPx
            }

        val neededHeight = popupSize.height + anchorGapPx
        val neededWidth = popupSize.width + anchorGapPx

        return when (preferred) {
            CanvasKitTooltipPosition.Top -> {
                if (spaceAbove >= neededHeight || spaceAbove >= spaceBelow) {
                    CanvasKitTooltipPosition.Top
                } else {
                    CanvasKitTooltipPosition.Bottom
                }
            }

            CanvasKitTooltipPosition.Bottom -> {
                if (spaceBelow >= neededHeight || spaceBelow >= spaceAbove) {
                    CanvasKitTooltipPosition.Bottom
                } else {
                    CanvasKitTooltipPosition.Top
                }
            }

            CanvasKitTooltipPosition.Start -> {
                if (spaceStart >= neededWidth || spaceStart >= spaceEnd) {
                    CanvasKitTooltipPosition.Start
                } else {
                    CanvasKitTooltipPosition.End
                }
            }

            CanvasKitTooltipPosition.End -> {
                if (spaceEnd >= neededWidth || spaceEnd >= spaceStart) {
                    CanvasKitTooltipPosition.End
                } else {
                    CanvasKitTooltipPosition.Start
                }
            }

            CanvasKitTooltipPosition.Auto -> {
                when {
                    spaceAbove >= neededHeight -> CanvasKitTooltipPosition.Top
                    spaceBelow >= neededHeight -> CanvasKitTooltipPosition.Bottom
                    spaceEnd >= neededWidth -> CanvasKitTooltipPosition.End
                    spaceStart >= neededWidth -> CanvasKitTooltipPosition.Start
                    spaceBelow >= spaceAbove -> CanvasKitTooltipPosition.Bottom
                    else -> CanvasKitTooltipPosition.Top
                }
            }
        }
    }
}
