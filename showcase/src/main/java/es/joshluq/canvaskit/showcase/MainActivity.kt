package es.joshluq.canvaskit.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import es.joshluq.canvaskit.core.tokens.palettes.CanvasPalette
import es.joshluq.canvaskit.showcase.ui.screens.ButtonsScreen
import es.joshluq.canvaskit.showcase.ui.screens.CardsScreen
import es.joshluq.canvaskit.showcase.ui.screens.DialogsScreen
import es.joshluq.canvaskit.showcase.ui.screens.HomeScreen
import es.joshluq.canvaskit.showcase.ui.screens.PopupsScreen
import es.joshluq.canvaskit.showcase.ui.screens.TooltipsCoachmarksScreen
import es.joshluq.canvaskit.showcase.ui.screens.TextFieldsScreen
import es.joshluq.canvaskit.showcase.ui.screens.BottomBarScreen
import es.joshluq.canvaskit.showcase.ui.screens.TopBarScreen
import es.joshluq.canvaskit.showcase.ui.screens.TogglesScreen
import es.joshluq.canvaskit.showcase.ui.screens.BannersScreen
import es.joshluq.canvaskit.showcase.ui.screens.ChipsScreen
import es.joshluq.canvaskit.showcase.ui.screens.SkeletonsScreen
import es.joshluq.canvaskit.showcase.ui.screens.AccordionsScreen
import es.joshluq.canvaskit.showcase.ui.screens.FeedbackStatesScreen
import es.joshluq.canvaskit.showcase.ui.screens.LoadingScaffoldScreen
import es.joshluq.canvaskit.showcase.ui.screens.ListsScreen
import es.joshluq.canvaskit.showcase.ui.screens.SheetsScreen
import es.joshluq.canvaskit.showcase.ui.screens.TextLinksScreen
import es.joshluq.canvaskit.showcase.ui.screens.TypographyScreen
import es.joshluq.canvaskit.showcase.ui.screens.DatePickerScreen
import es.joshluq.canvaskit.showcase.ui.screens.NavigationScreen
import es.joshluq.canvaskit.showcase.ui.screens.ProgressScreen
import es.joshluq.canvaskit.showcase.ui.screens.AdvancedInputsScreen
import es.joshluq.canvaskit.showcase.ui.screens.AvatarsBadgesScreen
import es.joshluq.canvaskit.showcase.ui.screens.GesturesScreen
import es.joshluq.canvaskit.showcase.ui.screens.HapticsScreen
import es.joshluq.canvaskit.showcase.ui.theme.ShowcaseTheme
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute : NavKey

@Serializable
object ButtonsRoute : NavKey

@Serializable
object TextFieldsRoute : NavKey

@Serializable
object DialogsRoute : NavKey

@Serializable
object PopupsRoute : NavKey

@Serializable
object TooltipsCoachmarksRoute : NavKey

@Serializable
object CardsRoute : NavKey

@Serializable
object TopBarRoute : NavKey

@Serializable
object BottomBarRoute : NavKey

@Serializable
object TogglesRoute : NavKey

@Serializable
object BannersRoute : NavKey

@Serializable
object ChipsRoute : NavKey

@Serializable
object SkeletonsRoute : NavKey

@Serializable
object AccordionsRoute : NavKey

@Serializable
object FeedbackStatesRoute : NavKey

@Serializable
object LoadingScaffoldRoute : NavKey

@Serializable
object ListsRoute : NavKey

@Serializable
object SheetsRoute : NavKey

@Serializable
object TextLinksRoute : NavKey

@Serializable
object TypographyRoute : NavKey

@Serializable
object DatePickerRoute : NavKey

@Serializable
object NavigationRoute : NavKey

@Serializable
object ProgressRoute : NavKey

@Serializable
object AdvancedInputsRoute : NavKey

@Serializable
object AvatarsBadgesRoute : NavKey

@Serializable
object GesturesRoute : NavKey

@Serializable
object HapticsRoute : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentPaletteName by rememberSaveable { mutableStateOf(CanvasPalette.Navy.name) }
            val currentPalette = CanvasPalette.values.firstOrNull { it.name == currentPaletteName } ?: CanvasPalette.Navy
            ShowcaseTheme(palette = currentPalette) {
                ShowcaseAppNavigation(
                    currentPalette = currentPalette,
                    onPaletteSelected = { currentPaletteName = it.name }
                )
            }
        }
    }
}

@Composable
fun ShowcaseAppNavigation(
    currentPalette: CanvasPalette = CanvasPalette.Navy,
    onPaletteSelected: (CanvasPalette) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(
                    onNavigateToButtons = { backStack.add(ButtonsRoute) },
                    onNavigateToTextFields = { backStack.add(TextFieldsRoute) },
                    onNavigateToDialogs = { backStack.add(DialogsRoute) },
                    onNavigateToPopups = { backStack.add(PopupsRoute) },
                    onNavigateToTooltipsCoachmarks = { backStack.add(TooltipsCoachmarksRoute) },
                    onNavigateToCards = { backStack.add(CardsRoute) },
                    selectedPalette = currentPalette,
                    onPaletteSelected = onPaletteSelected,
                    onNavigateToTopBar = { backStack.add(TopBarRoute) },
                    onNavigateToBottomBar = { backStack.add(BottomBarRoute) },
                    onNavigateToToggles = { backStack.add(TogglesRoute) },
                    onNavigateToBanners = { backStack.add(BannersRoute) },
                    onNavigateToChips = { backStack.add(ChipsRoute) },
                    onNavigateToSkeletons = { backStack.add(SkeletonsRoute) },
                    onNavigateToFeedbackStates = { backStack.add(FeedbackStatesRoute) },
                    onNavigateToLoadingScaffold = { backStack.add(LoadingScaffoldRoute) },
                    onNavigateToAccordions = { backStack.add(AccordionsRoute) },
                    onNavigateToLists = { backStack.add(ListsRoute) },
                    onNavigateToSheets = { backStack.add(SheetsRoute) },
                    onNavigateToTextLinks = { backStack.add(TextLinksRoute) },
                    onNavigateToTypography = { backStack.add(TypographyRoute) },
                    onNavigateToDatePicker = { backStack.add(DatePickerRoute) },
                    onNavigateToNavigation = { backStack.add(NavigationRoute) },
                    onNavigateToProgress = { backStack.add(ProgressRoute) },
                    onNavigateToAdvancedInputs = { backStack.add(AdvancedInputsRoute) },
                    onNavigateToAvatarsBadges = { backStack.add(AvatarsBadgesRoute) },
                    onNavigateToGestures = { backStack.add(GesturesRoute) },
                    onNavigateToHaptics = { backStack.add(HapticsRoute) },
                )
            }
            entry<ButtonsRoute> {
                ButtonsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TextFieldsRoute> {
                TextFieldsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<DialogsRoute> {
                DialogsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<PopupsRoute> {
                PopupsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TooltipsCoachmarksRoute> {
                TooltipsCoachmarksScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<CardsRoute> {
                CardsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TopBarRoute> {
                TopBarScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<BottomBarRoute> {
                BottomBarScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TogglesRoute> {
                TogglesScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<BannersRoute> {
                BannersScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<ChipsRoute> {
                ChipsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<SkeletonsRoute> {
                SkeletonsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<LoadingScaffoldRoute> {
                LoadingScaffoldScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<AccordionsRoute> {
                AccordionsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<FeedbackStatesRoute> {
                FeedbackStatesScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<ListsRoute> {
                ListsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<SheetsRoute> {
                SheetsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TextLinksRoute> {
                TextLinksScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<TypographyRoute> {
                TypographyScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<DatePickerRoute> {
                DatePickerScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<NavigationRoute> {
                NavigationScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<ProgressRoute> {
                ProgressScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<AdvancedInputsRoute> {
                AdvancedInputsScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<AvatarsBadgesRoute> {
                AvatarsBadgesScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<GesturesRoute> {
                GesturesScreen(onBack = { backStack.removeLastOrNull() })
            }
            entry<HapticsRoute> {
                HapticsScreen(onBack = { backStack.removeLastOrNull() })
            }
        }
    )
}
