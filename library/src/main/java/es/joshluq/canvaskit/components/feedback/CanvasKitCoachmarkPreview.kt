package es.joshluq.canvaskit.components.feedback

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.core.tokens.palettes.CanvasPalette
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

private data class CoachmarkPreviewState(
    val title: String,
    val description: String,
    val stepIndicator: String?,
    val position: CanvasKitTooltipPosition,
    val showActions: Boolean,
)

private class CoachmarkPreviewProvider : PreviewParameterProvider<CoachmarkPreviewState> {
    override val values: Sequence<CoachmarkPreviewState> =
        sequenceOf(
            CoachmarkPreviewState(
                title = "¡Nuevo! Transferencias programadas",
                description = "Ahora puedes automatizar tus envíos recurrentes cada semana o mes.",
                stepIndicator = "1 de 3",
                position = CanvasKitTooltipPosition.Bottom,
                showActions = true,
            ),
            CoachmarkPreviewState(
                title = "Acceso rápido biométrico",
                description = "Activa Face ID o huella desde tu perfil para aprobar operaciones.",
                stepIndicator = null,
                position = CanvasKitTooltipPosition.Top,
                showActions = false,
            ),
        )
}

@Composable
private fun CoachmarkPreviewContent(
    state: CoachmarkPreviewState =
        CoachmarkPreviewState(
            title = "¡Nuevo! Transferencias programadas",
            description = "Ahora puedes automatizar tus envíos recurrentes cada semana o mes.",
            stepIndicator = "1 de 3",
            position = CanvasKitTooltipPosition.Bottom,
            showActions = true,
        ),
) {
    val colors = CanvasKitTheme.colors
    val typography = CanvasKitTheme.typography

    Box(
        modifier =
            Modifier
                .background(colors.backgroundPrimary)
                .padding(16.dp),
    ) {
        CompositionLocalProvider(
            LocalTooltipPlacement provides
                TooltipPlacementResult(
                    resolvedPosition = state.position,
                    caretOffsetPx = 0f,
                ),
        ) {
            CanvasKitCoachmark(
                title = state.title,
                description = state.description,
                stepIndicator = state.stepIndicator,
                primaryAction =
                    if (state.showActions) {
                        {
                            BasicText(
                                text = "Siguiente",
                                style = typography.labelLarge.copy(color = colors.brandAccent),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        null
                    },
                secondaryAction =
                    if (state.showActions) {
                        {
                            BasicText(
                                text = "Omitir",
                                style =
                                    typography.labelLarge.copy(
                                        color = colors.textInverse.copy(alpha = 0.78f),
                                    ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        null
                    },
                onDismiss = {},
            )
        }
    }
}

@Preview(name = "Coachmark - Light Mode", showBackground = true)
@Composable
private fun CanvasKitCoachmarkPreviewLight(
    @PreviewParameter(CoachmarkPreviewProvider::class) state: CoachmarkPreviewState,
) {
    CanvasKitTheme(darkTheme = false, palette = CanvasPalette.Amber) {
        CoachmarkPreviewContent(state = state)
    }
}

@Preview(name = "Coachmark - Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CanvasKitCoachmarkPreviewDark() {
    CanvasKitTheme(darkTheme = true) {
        CoachmarkPreviewContent()
    }
}

@Preview(name = "Coachmark - RTL", showBackground = true, locale = "ar")
@Composable
private fun CanvasKitCoachmarkPreviewRtl() {
    CanvasKitTheme(darkTheme = false) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            CoachmarkPreviewContent(
                state =
                    CoachmarkPreviewState(
                        title = "جديد! التحويلات المجدولة",
                        description = "يمكنك الآن جدولة تحويلاتك المتكررة أسبوعياً أو شهرياً.",
                        stepIndicator = "1 من 3",
                        position = CanvasKitTooltipPosition.Bottom,
                        showActions = true,
                    ),
            )
        }
    }
}

@Preview(name = "Coachmark - Font Scale 2.0x", showBackground = true, fontScale = 2.0f)
@Composable
private fun CanvasKitCoachmarkPreviewFontScale() {
    CanvasKitTheme(darkTheme = false) {
        CoachmarkPreviewContent()
    }
}
