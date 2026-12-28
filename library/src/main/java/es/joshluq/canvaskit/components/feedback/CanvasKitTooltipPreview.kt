package es.joshluq.canvaskit.components.feedback

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

private data class TooltipPreviewState(
    val text: String,
    val position: CanvasKitTooltipPosition,
    val showArrow: Boolean,
)

private class TooltipPreviewProvider : PreviewParameterProvider<TooltipPreviewState> {
    override val values: Sequence<TooltipPreviewState> =
        sequenceOf(
            TooltipPreviewState(
                text = "Comparte este comprobante en PDF",
                position = CanvasKitTooltipPosition.Top,
                showArrow = true,
            ),
            TooltipPreviewState(
                text = "Pulsa para copiar tu clave interbancaria",
                position = CanvasKitTooltipPosition.Bottom,
                showArrow = true,
            ),
            TooltipPreviewState(
                text = "Tooltip sin flecha direccional",
                position = CanvasKitTooltipPosition.Top,
                showArrow = false,
            ),
        )
}

@Composable
private fun TooltipPreviewContent(
    state: TooltipPreviewState =
        TooltipPreviewState(
            text = "Comparte este comprobante en PDF",
            position = CanvasKitTooltipPosition.Top,
            showArrow = true,
        ),
) {
    Box(
        modifier =
            Modifier
                .background(CanvasKitTheme.colors.backgroundPrimary)
                .padding(16.dp),
    ) {
        CompositionLocalProvider(
            LocalTooltipPlacement provides
                TooltipPlacementResult(
                    resolvedPosition = state.position,
                    caretOffsetPx = 0f,
                ),
        ) {
            CanvasKitTooltip(
                text = state.text,
                showArrow = state.showArrow,
            )
        }
    }
}

@Preview(name = "Tooltip - Light Mode", showBackground = true)
@Composable
private fun CanvasKitTooltipPreviewLight(
    @PreviewParameter(TooltipPreviewProvider::class) state: TooltipPreviewState,
) {
    CanvasKitTheme(darkTheme = false) {
        TooltipPreviewContent(state = state)
    }
}

@Preview(name = "Tooltip - Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CanvasKitTooltipPreviewDark() {
    CanvasKitTheme(darkTheme = true) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TooltipPreviewContent(
                state =
                    TooltipPreviewState(
                        text = "Comparte este comprobante en PDF",
                        position = CanvasKitTooltipPosition.Top,
                        showArrow = true,
                    ),
            )
            TooltipPreviewContent(
                state =
                    TooltipPreviewState(
                        text = "Pulsa para copiar tu clave",
                        position = CanvasKitTooltipPosition.Bottom,
                        showArrow = true,
                    ),
            )
        }
    }
}

@Preview(name = "Tooltip - RTL", showBackground = true, locale = "ar")
@Composable
private fun CanvasKitTooltipPreviewRtl() {
    CanvasKitTheme(darkTheme = false) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            TooltipPreviewContent(
                state =
                    TooltipPreviewState(
                        text = "مشاركة الإيصال بصيغة PDF",
                        position = CanvasKitTooltipPosition.Start,
                        showArrow = true,
                    ),
            )
        }
    }
}

@Preview(name = "Tooltip - Font Scale 2.0x", showBackground = true, fontScale = 2.0f)
@Composable
private fun CanvasKitTooltipPreviewFontScale() {
    CanvasKitTheme(darkTheme = false) {
        TooltipPreviewContent(
            state =
                TooltipPreviewState(
                    text = "Texto escalado al 200% para verificar accesibilidad sin truncamiento.",
                    position = CanvasKitTooltipPosition.Top,
                    showArrow = true,
                ),
        )
    }
}
