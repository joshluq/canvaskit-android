package es.joshluq.canvaskit.components.feedback

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

/**
 * Anchor container that displays a contextual [tooltip] (such as [CanvasKitTooltip] or
 * [CanvasKitCoachmark]) around [content] with intelligent screen-edge collision avoidance.
 *
 * Activation is multimodal when [enabled] is `true` and [isVisible] is unmanaged (`null`):
 * - Long press on touch devices (without system ripple)
 * - Pointer hover on mouse/trackpad devices
 * - Physical keyboard focus traversal
 *
 * @param tooltip Composable content rendered inside the floating popup bubble.
 * @param modifier [Modifier] applied to the root anchor container.
 * @param position Preferred placement around the anchor, or [CanvasKitTooltipPosition.Auto].
 * @param enabled Whether user gestures and focus can trigger the tooltip. Setting this to `false`
 *   immediately hides any currently visible unmanaged tooltip.
 * @param isVisible Optional hoisted visibility state. When `null`, visibility is managed internally.
 * @param onDismissRequest Callback invoked when the user taps outside, presses Back/Escape, or
 *   when hover exits.
 * @param onAnchorBoundsChanged Optional callback reporting the anchor's window-space [Rect],
 *   useful for pairing with [CanvasKitCoachmarkSpotlight].
 * @param content The anchor composable that triggers or hosts the tooltip.
 */
@Composable
fun CanvasKitTooltipBox(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    position: CanvasKitTooltipPosition = CanvasKitTooltipPosition.Auto,
    enabled: Boolean = true,
    isVisible: Boolean? = null,
    onDismissRequest: (() -> Unit)? = null,
    onAnchorBoundsChanged: ((Rect) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var internalVisible by remember { mutableStateOf(false) }
    val effectiveVisible = enabled && (isVisible ?: internalVisible)

    LaunchedEffect(enabled) {
        if (!enabled) {
            internalVisible = false
        }
    }

    val visibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(effectiveVisible) {
        visibleState.targetState = effectiveVisible
    }

    val density = LocalDensity.current
    val spacing = CanvasKitTheme.spacing
    val motion = CanvasKitTheme.motion

    val anchorGapPx = with(density) { spacing.xxs.roundToPx() }
    val screenEdgePaddingPx = with(density) { spacing.md.roundToPx() }
    val cornerRadiusPx = with(density) { 4.dp.toPx() }
    val caretHalfWidthPx = with(density) { 6.dp.toPx() }

    var placement by remember { mutableStateOf(TooltipPlacementResult()) }

    val positionProvider =
        remember(position, anchorGapPx, screenEdgePaddingPx, cornerRadiusPx, caretHalfWidthPx) {
            CanvasKitTooltipPositionProvider(
                preferredPosition = position,
                anchorGapPx = anchorGapPx,
                screenEdgePaddingPx = screenEdgePaddingPx,
                cornerRadiusPx = cornerRadiusPx,
                caretHalfWidthPx = caretHalfWidthPx,
                onPlacementResolved = { resolved -> placement = resolved },
            )
        }

    val dismissAction: () -> Unit = {
        internalVisible = false
        onDismissRequest?.invoke()
    }

    Box(
        modifier =
            modifier
                .onGloballyPositioned { coordinates ->
                    onAnchorBoundsChanged?.invoke(coordinates.boundsInWindow())
                }.semantics {
                    // Preserve semantic grouping on anchor while allowing children to expose actions
                }.pointerInput(enabled, isVisible) {
                    if (!enabled || isVisible != null) return@pointerInput
                    detectTapGestures(
                        onLongPress = {
                            internalVisible = true
                        },
                    )
                }.pointerInput(enabled, isVisible) {
                    if (!enabled || isVisible != null) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Enter -> internalVisible = true
                                PointerEventType.Exit -> internalVisible = false
                            }
                        }
                    }
                }.onFocusChanged { focusState ->
                    if (!enabled || isVisible != null) return@onFocusChanged
                    if (!focusState.isFocused && internalVisible) {
                        internalVisible = false
                    }
                },
    ) {
        content()

        if (visibleState.currentState || visibleState.targetState) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = dismissAction,
                properties =
                    PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true,
                    ),
            ) {
                CompositionLocalProvider(LocalTooltipPlacement provides placement) {
                    AnimatedVisibility(
                        visibleState = visibleState,
                        enter =
                            scaleIn(
                                animationSpec =
                                    spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                transformOrigin = placement.transformOrigin,
                            ) +
                                fadeIn(
                                    animationSpec = tween(durationMillis = motion.short1),
                                ),
                        exit =
                            fadeOut(
                                animationSpec = tween(durationMillis = motion.short1),
                            ),
                    ) {
                        tooltip()
                    }
                }
            }
        }
    }
}
