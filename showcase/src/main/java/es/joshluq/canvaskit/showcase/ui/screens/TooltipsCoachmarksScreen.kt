package es.joshluq.canvaskit.showcase.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.components.buttons.CanvasKitButton
import es.joshluq.canvaskit.components.buttons.CanvasKitButtonVariant
import es.joshluq.canvaskit.components.buttons.CanvasKitIconButton
import es.joshluq.canvaskit.components.feedback.CanvasKitCoachmark
import es.joshluq.canvaskit.components.feedback.CanvasKitCoachmarkSpotlight
import es.joshluq.canvaskit.components.feedback.CanvasKitTooltip
import es.joshluq.canvaskit.components.feedback.CanvasKitTooltipBox
import es.joshluq.canvaskit.components.feedback.CanvasKitTooltipPosition
import es.joshluq.canvaskit.components.navigation.CanvasKitTopBar
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

/**
 * Interactive showcase screen for [CanvasKitTooltipBox], [CanvasKitTooltip],
 * [CanvasKitCoachmark], and [CanvasKitCoachmarkSpotlight].
 */
@Composable
fun TooltipsCoachmarksScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CanvasKitTheme.colors
    val spacing = CanvasKitTheme.spacing
    val typography = CanvasKitTheme.typography

    var showTopTooltip by remember { mutableStateOf(false) }
    var showBottomTooltip by remember { mutableStateOf(false) }
    var coachmarkStep by remember { mutableIntStateOf(0) }
    var step1Bounds by remember { mutableStateOf<Rect?>(null) }
    var step2Bounds by remember { mutableStateOf<Rect?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(colors.backgroundSecondary),
        ) {
            CanvasKitTopBar(
                title = {
                    Column {
                        Text(
                            text = "Tooltips & Coachmarks",
                            style = typography.headingMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Contextual feedback with collision avoidance",
                            style = typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                },
                navigationIcon = {
                    CanvasKitIconButton(
                        onClick = onBack,
                        contentDescription = "Volver",
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = colors.textPrimary,
                        )
                    }
                },
            )

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                Text(
                    text = "Atomic Tooltips (Long Press / Hover / Tap)",
                    style = typography.labelLarge,
                    color = colors.textPrimary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CanvasKitTooltipBox(
                        position = CanvasKitTooltipPosition.Auto,
                        isVisible = showTopTooltip,
                        onDismissRequest = { showTopTooltip = false },
                        tooltip = {
                            CanvasKitTooltip(text = "Auto-positioned near screen edge")
                        },
                    ) {
                        CanvasKitButton(
                            onClick = { showTopTooltip = !showTopTooltip },
                            variant = CanvasKitButtonVariant.Secondary,
                        ) {
                            Text("Edge Auto")
                        }
                    }

                    CanvasKitTooltipBox(
                        position = CanvasKitTooltipPosition.Bottom,
                        isVisible = showBottomTooltip,
                        onDismissRequest = { showBottomTooltip = false },
                        tooltip = {
                            CanvasKitTooltip(text = "Comparte este comprobante en PDF")
                        },
                    ) {
                        CanvasKitIconButton(
                            onClick = { showBottomTooltip = !showBottomTooltip },
                            contentDescription = "Compartir comprobante",
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = colors.brandPrimary,
                            )
                        }
                    }
                }

                Text(
                    text = "Long-Press / Hover Unmanaged Trigger",
                    style = typography.labelLarge,
                    color = colors.textPrimary,
                )

                CanvasKitTooltipBox(
                    position = CanvasKitTooltipPosition.Top,
                    tooltip = {
                        CanvasKitTooltip(text = "Mantén pulsado o pasa el puntero para ver ayuda")
                    },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        modifier =
                            Modifier
                                .background(colors.backgroundPrimary, CanvasKitTheme.shapes.medium)
                                .padding(spacing.md),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = colors.brandAccent,
                        )
                        Text(
                            text = "Mantén pulsado aquí (Long Press)",
                            style = typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = "Guided Onboarding (CanvasKitCoachmark)",
                    style = typography.labelLarge,
                    color = colors.textPrimary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    CanvasKitTooltipBox(
                        position = CanvasKitTooltipPosition.Bottom,
                        isVisible = coachmarkStep == 1,
                        onDismissRequest = { coachmarkStep = 0 },
                        onAnchorBoundsChanged = { step1Bounds = it },
                        tooltip = {
                            CanvasKitCoachmark(
                                title = "¡Nuevo! Transferencias programadas",
                                description = "Automatiza tus envíos recurrentes cada semana o mes.",
                                stepIndicator = "1 de 2",
                                primaryAction = {
                                    Text(
                                        text = "Siguiente",
                                        style = typography.labelLarge,
                                        color = colors.brandAccent,
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                },
                                secondaryAction = {
                                    Text(
                                        text = "Omitir",
                                        style = typography.labelSmall,
                                        color = colors.textInverse.copy(alpha = 0.78f),
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                },
                                onDismiss = { coachmarkStep = 0 },
                            )
                        },
                    ) {
                        CanvasKitButton(
                            onClick = { coachmarkStep = 1 },
                            variant = CanvasKitButtonVariant.Primary,
                        ) {
                            Text("Iniciar Tour")
                        }
                    }

                    CanvasKitTooltipBox(
                        position = CanvasKitTooltipPosition.Top,
                        isVisible = coachmarkStep == 2,
                        onDismissRequest = { coachmarkStep = 0 },
                        onAnchorBoundsChanged = { step2Bounds = it },
                        tooltip = {
                            CanvasKitCoachmark(
                                title = "Paso final",
                                description = "Consulta tu historial en cualquier momento.",
                                stepIndicator = "2 de 2",
                                onDismiss = { coachmarkStep = 0 },
                            )
                        },
                    ) {
                        CanvasKitButton(
                            onClick = { coachmarkStep = 2 },
                            variant = CanvasKitButtonVariant.Secondary,
                        ) {
                            Text("Paso 2")
                        }
                    }
                }
            }
        }

        CanvasKitCoachmarkSpotlight(
            visible = coachmarkStep > 0,
            targetBounds = if (coachmarkStep == 1) step1Bounds else step2Bounds,
            onDismiss = { coachmarkStep = 0 },
        )
    }
}
