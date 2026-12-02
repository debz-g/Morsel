package dev.redfox.morsel.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.chrisbanes.haze.rememberHazeState
import dev.redfox.bedrock.components.BrToastHost
import dev.redfox.bedrock.components.BrToastState
import dev.redfox.bedrock.effects.LocalHazeState
import dev.redfox.bedrock.motion.BrDurations
import dev.redfox.bedrock.motion.BrMotion
import dev.redfox.bedrock.navigation.BrNavBar
import dev.redfox.bedrock.navigation.BrNavItem
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.navigation.rememberCompactNavState
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.morsel.R
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.presentation.calendar.CalendarScreen
import dev.redfox.morsel.presentation.exercise.ExerciseScreen
import dev.redfox.morsel.presentation.search.SearchScreen
import dev.redfox.morsel.presentation.settings.SettingsScreen
import dev.redfox.morsel.presentation.today.TodayScreen
import kotlinx.coroutines.launch

private enum class MorselTab(
    val route: String,
    val label: String,
    @param:DrawableRes val icon: Int,
) {
    TODAY("today", "Today", R.drawable.ic_nav_today),
    SEARCH("search", "Find food", R.drawable.ic_nav_search),
    EXERCISE("exercise", "Exercise", R.drawable.ic_nav_exercise),
    CALENDAR("calendar", "Calendar", R.drawable.ic_nav_calendar),
    YOU("you", "You", R.drawable.ic_nav_you),
}

@Composable
fun MorselApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MorselTab.TODAY.route
    val compactNav = rememberCompactNavState(resetKey = currentRoute)
    val hazeState = rememberHazeState()
    val toastState = remember { BrToastState() }
    val scope = rememberCoroutineScope()
    var pendingMeal by rememberSaveable { mutableStateOf<String?>(null) }
    val showToast: (String) -> Unit = { message ->
        scope.launch { toastState.show(message) }
    }

    fun openTab(tab: MorselTab) {
        navController.navigate(tab.route) {
            popUpTo(MorselTab.TODAY.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(
            Modifier
                .fillMaxSize()
                .background(BedrockTheme.colors.background)
                .nestedScroll(compactNav.connection)
        ) {
            NavHost(
                navController = navController,
                startDestination = MorselTab.TODAY.route,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(tween(BrDurations.Enter, easing = BrMotion.Calm)) +
                        slideInHorizontally(BrMotion.glide(IntOffset.VisibilityThreshold)) { it / 24 }
                },
                exitTransition = { fadeOut(tween(BrDurations.Fade)) },
                popEnterTransition = {
                    fadeIn(tween(BrDurations.Enter, easing = BrMotion.Calm)) +
                        slideInHorizontally(BrMotion.glide(IntOffset.VisibilityThreshold)) { -it / 24 }
                },
                popExitTransition = { fadeOut(tween(BrDurations.Fade)) },
            ) {
                composable(MorselTab.TODAY.route) {
                    TodayScreen(
                        onAddFood = { meal ->
                            pendingMeal = meal.name
                            openTab(MorselTab.SEARCH)
                        },
                        onToast = showToast,
                    )
                }
                composable(MorselTab.SEARCH.route) {
                    SearchScreen(
                        pendingMeal = pendingMeal?.let(MealType::fromKey),
                        onMealConsumed = { pendingMeal = null },
                        onToast = showToast,
                    )
                }
                composable(MorselTab.EXERCISE.route) {
                    ExerciseScreen()
                }
                composable(MorselTab.CALENDAR.route) {
                    CalendarScreen()
                }
                composable(MorselTab.YOU.route) {
                    SettingsScreen(onToast = showToast)
                }
            }

            BrNavBar(
                items = MorselTab.entries.map { BrNavItem(icon = it.icon, label = it.label) },
                selectedIndex = MorselTab.entries.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0),
                onSelect = { index -> openTab(MorselTab.entries[index]) },
                modifier = Modifier.align(Alignment.BottomCenter),
                compact = compactNav.compact,
            )

            BrToastHost(
                state = toastState,
                modifier = Modifier.align(Alignment.BottomCenter),
                bottomPadding = brNavClearance() + 4.dp,
            )
        }
    }
}
