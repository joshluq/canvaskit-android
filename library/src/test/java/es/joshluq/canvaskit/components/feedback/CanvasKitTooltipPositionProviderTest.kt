package es.joshluq.canvaskit.components.feedback

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CanvasKitTooltipPositionProviderTest {
    private val windowSize = IntSize(width = 1080, height = 1920)
    private val popupSize = IntSize(width = 300, height = 100)
    private val edgePadding = 16
    private val anchorGap = 8

    private fun createProvider(position: CanvasKitTooltipPosition): CanvasKitTooltipPositionProvider =
        CanvasKitTooltipPositionProvider(
            preferredPosition = position,
            anchorGapPx = anchorGap,
            screenEdgePaddingPx = edgePadding,
            cornerRadiusPx = 12f,
            caretHalfWidthPx = 16f,
        )

    @Test
    fun `auto position places tooltip above centered anchor when space is available`() {
        val anchor = IntRect(left = 440, top = 800, right = 640, bottom = 880)
        val result =
            createProvider(CanvasKitTooltipPosition.Auto).computePlacement(
                anchorBounds = anchor,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Ltr,
                popupContentSize = popupSize,
            )

        assertEquals(CanvasKitTooltipPosition.Top, result.resolvedPosition)
        assertEquals(anchor.top - popupSize.height - anchorGap, result.offset.y)
        assertEquals(1f, result.transformOrigin.pivotFractionY)
    }

    @Test
    fun `top position flips to bottom when anchor is near top screen edge`() {
        val anchor = IntRect(left = 440, top = 20, right = 640, bottom = 80)
        val result =
            createProvider(CanvasKitTooltipPosition.Top).computePlacement(
                anchorBounds = anchor,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Ltr,
                popupContentSize = popupSize,
            )

        assertEquals(CanvasKitTooltipPosition.Bottom, result.resolvedPosition)
        assertEquals(anchor.bottom + anchorGap, result.offset.y)
        assertEquals(0f, result.transformOrigin.pivotFractionY)
    }

    @Test
    fun `bottom position flips to top when anchor is near bottom screen edge`() {
        val anchor = IntRect(left = 440, top = 1840, right = 640, bottom = 1900)
        val result =
            createProvider(CanvasKitTooltipPosition.Bottom).computePlacement(
                anchorBounds = anchor,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Ltr,
                popupContentSize = popupSize,
            )

        assertEquals(CanvasKitTooltipPosition.Top, result.resolvedPosition)
        assertEquals(anchor.top - popupSize.height - anchorGap, result.offset.y)
    }

    @Test
    fun `horizontal clamping keeps popup inside screen bounds and updates caret offset`() {
        // Anchor near the left edge of the screen
        val anchor = IntRect(left = 10, top = 800, right = 70, bottom = 860)
        val result =
            createProvider(CanvasKitTooltipPosition.Top).computePlacement(
                anchorBounds = anchor,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Ltr,
                popupContentSize = popupSize,
            )

        assertTrue("Popup x must respect left edge padding", result.offset.x >= edgePadding)
        assertTrue(
            "Popup right edge must stay inside windowSize",
            result.offset.x + popupSize.width <= windowSize.width - edgePadding,
        )
        // Caret must stay inside rounded corner inset [28f .. 272f]
        assertTrue(result.caretOffsetPx >= 28f)
        assertTrue(result.caretOffsetPx <= popupSize.width - 28f)
    }

    @Test
    fun `start position flips to end in LTR when anchor is at left edge and respects RTL`() {
        val anchorLeft = IntRect(left = 20, top = 800, right = 120, bottom = 880)
        val ltrResult =
            createProvider(CanvasKitTooltipPosition.Start).computePlacement(
                anchorBounds = anchorLeft,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Ltr,
                popupContentSize = popupSize,
            )

        assertEquals(CanvasKitTooltipPosition.End, ltrResult.resolvedPosition)
        assertEquals(anchorLeft.right + anchorGap, ltrResult.offset.x)

        val rtlResult =
            createProvider(CanvasKitTooltipPosition.Start).computePlacement(
                anchorBounds = anchorLeft,
                windowSize = windowSize,
                layoutDirection = LayoutDirection.Rtl,
                popupContentSize = popupSize,
            )

        // In RTL, Start is on the right side of the anchor, where plenty of space exists
        assertEquals(CanvasKitTooltipPosition.Start, rtlResult.resolvedPosition)
        assertEquals(anchorLeft.right + anchorGap, rtlResult.offset.x)
    }
}
