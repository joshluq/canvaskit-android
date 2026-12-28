package es.joshluq.canvaskit.components.feedback

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import es.joshluq.canvaskit.core.tokens.palettes.CanvasPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class CanvasKitTooltipTokensTest {
    @Test
    fun `tooltip position enum exposes all five placement modes`() {
        val positions = CanvasKitTooltipPosition.entries
        assertEquals(5, positions.size)
    }

    @Test
    fun `inverse tooltip colors satisfy WCAG AA 4_5 contrast across light and dark palettes`() {
        for (palette in CanvasPalette.values) {
            for (dark in listOf(false, true)) {
                val colors = palette.colors(darkTheme = dark)
                val ratio = contrastRatio(colors.backgroundInverse, colors.textInverse)
                assertTrue(
                    "Contrast ratio for ${palette.name} (dark=$dark) was $ratio, expected >= 4.5",
                    ratio >= 4.5f,
                )
            }
        }
    }

    private fun contrastRatio(
        first: Color,
        second: Color,
    ): Float {
        val l1 = first.luminance() + 0.05f
        val l2 = second.luminance() + 0.05f
        return max(l1, l2) / min(l1, l2)
    }
}
