package es.joshluq.canvaskit.showcase.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import es.joshluq.canvaskit.components.chips.CanvasKitChip
import es.joshluq.canvaskit.components.chips.CanvasKitChipVariant
import es.joshluq.canvaskit.components.layout.CanvasKitLoadingScaffold
import es.joshluq.canvaskit.core.tokens.palettes.CanvasPalette
import es.joshluq.canvaskit.foundations.theme.CanvasKitTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToButtons: () -> Unit,
    onNavigateToTextFields: () -> Unit,
    onNavigateToDialogs: () -> Unit,
    onNavigateToPopups: () -> Unit,
    onNavigateToTooltipsCoachmarks: () -> Unit,
    onNavigateToCards: () -> Unit,
    onNavigateToTopBar: () -> Unit,
    onNavigateToBottomBar: () -> Unit,
    onNavigateToToggles: () -> Unit,
    onNavigateToBanners: () -> Unit,
    onNavigateToChips: () -> Unit,
    onNavigateToSkeletons: () -> Unit,
    onNavigateToFeedbackStates: () -> Unit,
    onNavigateToLoadingScaffold: () -> Unit,
    onNavigateToAccordions: () -> Unit,
    onNavigateToLists: () -> Unit,
    onNavigateToSheets: () -> Unit,
    onNavigateToTextLinks: () -> Unit,
    onNavigateToTypography: () -> Unit,
    onNavigateToDatePicker: () -> Unit,
    onNavigateToNavigation: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToAdvancedInputs: () -> Unit,
    onNavigateToAvatarsBadges: () -> Unit,
    onNavigateToGestures: () -> Unit,
    onNavigateToHaptics: () -> Unit,
    selectedPalette: CanvasPalette = CanvasPalette.Navy,
    onPaletteSelected: (CanvasPalette) -> Unit = {},
) {

    val colors = CanvasKitTheme.colors
    val shapes = CanvasKitTheme.shapes
    val spacing = CanvasKitTheme.spacing

    CanvasKitLoadingScaffold(
        modifier = modifier
            .background(colors.backgroundSecondary)
            .padding(spacing.md),
        isLoading = false
    ) { paddingValues ->
        Column(
            modifier = modifier
                .background(colors.backgroundSecondary)
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.lg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.container)
                    .background(colors.backgroundPrimary)
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = "Active Palette",
                    style = CanvasKitTheme.typography.headingMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "Switch between curated brand palettes. Changes propagate dynamically through the entire design system.",
                    style = CanvasKitTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    CanvasPalette.values.forEach { palette ->
                        val isSelected = palette == selectedPalette
                        CanvasKitChip(
                            modifier = Modifier.defaultMinSize(minWidth = 60.dp),
                            onClick = { onPaletteSelected(palette) },
                            selected = isSelected,
                            variant = CanvasKitChipVariant.Primary,
                            label = {
                                Text(
                                    text = palette.name,
                                    color = if (isSelected) colors.onBrandAccent else colors.textSecondary,
                                    style = CanvasKitTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }

            val activeComponents = listOf(
                Triple(
                    "Buttons",
                    "Refined Primary, Secondary, and Ghost variants.",
                    onNavigateToButtons
                ),
                Triple(
                    "Text Fields",
                    "Precision inputs with semantic error states.",
                    onNavigateToTextFields
                ),
                Triple(
                    "Dialogs",
                    "Modal experiences with premium transitions.",
                    onNavigateToDialogs
                ),
                Triple(
                    "Popups & Menus",
                    "Floating modules for contextual actions.",
                    onNavigateToPopups
                ),
                Triple(
                    "Tooltips & Coachmarks",
                    "Contextual bubbles and guided onboarding.",
                    onNavigateToTooltipsCoachmarks
                ),
                Triple(
                    "Cards & Containers",
                    "The core of our modular ecosystem.",
                    onNavigateToCards
                ),
                Triple(
                    "Top App Bar",
                    "Clean navigation headers with inset support.",
                    onNavigateToTopBar
                ),
                Triple(
                    "Bottom Bar",
                    "Accessible and elegant app navigation.",
                    onNavigateToBottomBar
                ),
                Triple(
                    "Switches & Toggles",
                    "Tactile selection controls and range selectors.",
                    onNavigateToToggles
                ),
                Triple(
                    "Banners & Alerts",
                    "System-wide notifications and inline alerts.",
                    onNavigateToBanners
                ),
                Triple(
                    "Chips",
                    "Compact components for actions, filtering, or selection.",
                    onNavigateToChips
                ),
                Triple(
                    "Skeletons",
                    "Loading placeholders with premium shimmer effects.",
                    onNavigateToSkeletons
                ),
                Triple(
                    "Feedback States",
                    "Unified views for Empty, Error, and Success states.",
                    onNavigateToFeedbackStates
                ),
                Triple(
                    "Loading Scaffold",
                    "Advanced layout container for loading states.",
                    onNavigateToLoadingScaffold
                ),
                Triple(
                    "Accordions",
                    "Expressive collapsible content groups.",
                    onNavigateToAccordions
                ),
                Triple(
                    "List Items",
                    "High-density molecular rows for complex layouts.",
                    onNavigateToLists
                ),
                Triple(
                    "Bottom Sheets",
                    "Refined modal overlays for contextual flows.",
                    onNavigateToSheets
                ),
                Triple(
                    "Rich Text & Links",
                    "Programmatic and tag-based interactive paragraphs.",
                    onNavigateToTextLinks
                ),
                Triple(
                    "Typography",
                    "A technical and precise geometric scale.",
                    onNavigateToTypography
                ),
                Triple(
                    "Date Pickers",
                    "Premium and accessible temporal inputs.",
                    onNavigateToDatePicker
                ),
                Triple(
                    "Navigation & Pagination",
                    "Segmented controls, pager dots, and tabs.",
                    onNavigateToNavigation
                ),
                Triple(
                    "Progress & Steppers",
                    "Linear/circular progress and multi-step indicators.",
                    onNavigateToProgress
                ),
                Triple(
                    "OTP & Search Inputs",
                    "PIN code cells and search bar with micro-animations.",
                    onNavigateToAdvancedInputs
                ),
                Triple(
                    "Avatars & Badges",
                    "User profiles, overlapping groups, and counters.",
                    onNavigateToAvatarsBadges
                ),
                Triple(
                    "Gestures & Surfaces",
                    "Swipe to dismiss action rows and hairline dividers.",
                    onNavigateToGestures
                ),
                Triple(
                    "Haptics Lab",
                    "Semantic vibration engine testing and tactile feedback.",
                    onNavigateToHaptics
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.container)
                    .background(colors.backgroundPrimary)
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Text(
                    text = "Core Components",
                    style = CanvasKitTheme.typography.headingMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(bottom = spacing.xs)
                )

                activeComponents.forEach { (name, description, onClick) ->
                    ComponentCard(
                        name = name,
                        description = description,
                        iconVector = when (name) {
                            "Buttons" -> Icons.Default.PlayArrow
                            "Text Fields" -> Icons.Default.Edit
                            "Dialogs" -> Icons.Default.Warning
                            "Popups & Menus" -> Icons.Default.Menu
                            "Tooltips & Coachmarks" -> Icons.Default.Info
                            "Cards & Containers" -> Icons.Default.Info
                            "Top App Bar" -> Icons.Default.Home
                            "Bottom Bar" -> Icons.AutoMirrored.Filled.List
                            "Switches & Toggles" -> Icons.Default.Check
                            "Banners & Alerts" -> Icons.Default.Notifications
                            "Chips" -> Icons.Default.Add
                            "Skeletons" -> Icons.Default.Info
                            "Feedback States" -> Icons.Default.Warning
                            "Loading Scaffold" -> Icons.Default.Refresh
                            "Accordions" -> Icons.AutoMirrored.Filled.List
                            "List Items" -> Icons.AutoMirrored.Filled.List
                            "Bottom Sheets" -> Icons.Default.Menu
                            "Rich Text & Links" -> Icons.Default.Info
                            "Typography" -> Icons.Default.Edit
                            "Date Pickers" -> Icons.Default.PlayArrow
                            "Navigation & Pagination" -> Icons.Default.Menu
                            "Progress & Steppers" -> Icons.Default.Refresh
                            "OTP & Search Inputs" -> Icons.Default.Edit
                            "Avatars & Badges" -> Icons.Default.Person
                            "Gestures & Surfaces" -> Icons.AutoMirrored.Filled.ArrowForward
                            "Haptics Lab" -> Icons.Default.PlayArrow
                            else -> Icons.Default.Info
                        },
                        iconBg = colors.backgroundSecondary,
                        iconColor = colors.brandPrimary,
                        onClick = onClick
                    )
                }
            }

        }
    }
}

@Composable
private fun ComponentCard(
    name: String,
    description: String,
    iconVector: ImageVector,
    iconBg: androidx.compose.ui.graphics.Color,
    iconColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = CanvasKitTheme.colors
    val shapes = CanvasKitTheme.shapes
    val spacing = CanvasKitTheme.spacing

    val cardAlpha = if (enabled) 1.0f else 0.6f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.extraLarge)
            .background(colors.backgroundSecondary.copy(alpha = if (enabled) 1f else 0.5f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(spacing.md)
            .alpha(cardAlpha),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rounded Icon Box
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(shapes.medium)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        // Description block
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Text(
                    text = name,
                    style = CanvasKitTheme.typography.headingMedium,
                    color = colors.textPrimary
                )
                if (!enabled) {
                    Box(
                        modifier = Modifier
                            .clip(shapes.pill)
                            .background(colors.borderSubtle)
                            .padding(horizontal = spacing.xs, vertical = spacing.xxxs)
                    ) {
                        Text(
                            text = "Coming Soon",
                            style = CanvasKitTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.xxxs))
            Text(
                text = description,
                style = CanvasKitTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        if (enabled) {
            Icon(
                imageVector = Icons.AutoMirrored.Default.ArrowForward,
                contentDescription = null,
                tint = colors.brandPrimary.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
