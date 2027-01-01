package com.example.a206715_zhangkaiyuan_rimaniza_project1.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.AddEntryScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.EntryDetailScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.HistoryScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.HomeScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.InsightsScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.screens.ProfileScreen
import com.example.a206715_zhangkaiyuan_rimaniza_project1.viewmodel.HydrationViewModel

/**
 * All navigation routes of HydraCare in one place.
 *
 * The detail route contains an argument placeholder ({entryId}) so a specific
 * drink can be opened from either the Home preview or the History list.
 */
sealed class HydraDestination(val route: String) {
    data object Home : HydraDestination("home")
    data object AddEntry : HydraDestination("add_entry")
    data object Insights : HydraDestination("insights")
    data object History : HydraDestination("history")
    data object Profile : HydraDestination("profile")

    data object EntryDetail : HydraDestination("entry_detail/{entryId}") {
        const val ARG_ENTRY_ID = "entryId"
        fun createRoute(entryId: Long): String = "entry_detail/$entryId"
    }
}

/**
 * Root composable: it creates the ViewModel once, creates the NavController and
 * wires every destination. The same ViewModel instance is passed down to every
 * screen, which is what makes the state shared (no Room, no Firebase).
 */
@Composable
fun HydraCareApp(
    viewModel: HydrationViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()

    val openDetail: (Long) -> Unit = { entryId ->
        navController.navigate(HydraDestination.EntryDetail.createRoute(entryId))
    }

    NavHost(
        navController = navController,
        startDestination = HydraDestination.Home.route,
        modifier = Modifier,
        enterTransition = {
            slideInHorizontally(animationSpec = tween(260)) { width -> width / 6 } + fadeIn(tween(260))
        },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = {
            slideOutHorizontally(animationSpec = tween(220)) { width -> width / 6 } + fadeOut(tween(200))
        }
    ) {
        // 1. Home / dashboard
        composable(HydraDestination.Home.route) {
            HomeScreen(
                uiState = uiState,
                onAddDrink = { navController.navigate(HydraDestination.AddEntry.route) },
                onQuickAdd = viewModel::quickAdd,
                onOpenInsights = { navController.navigate(HydraDestination.Insights.route) },
                onOpenHistory = { navController.navigate(HydraDestination.History.route) },
                onOpenProfile = { navController.navigate(HydraDestination.Profile.route) },
                onEntryClick = openDetail
            )
        }

        // 2. Form input
        composable(HydraDestination.AddEntry.route) {
            AddEntryScreen(
                onBack = { navController.popBackStack() },
                onSave = { amountMl, drink, note ->
                    viewModel.addEntry(amountMl, drink, note)
                    navController.popBackStack()
                }
            )
        }

        // 3. Calculation / processing
        composable(HydraDestination.Insights.route) {
            InsightsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(HydraDestination.History.route) }
            )
        }

        // 4. Summary list
        composable(HydraDestination.History.route) {
            HistoryScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onEntryClick = openDetail,
                onDeleteEntry = viewModel::deleteEntry
            )
        }

        // 5. Item detail (receives the id as a navigation argument)
        composable(
            route = HydraDestination.EntryDetail.route,
            arguments = listOf(
                navArgument(HydraDestination.EntryDetail.ARG_ENTRY_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments
                ?.getLong(HydraDestination.EntryDetail.ARG_ENTRY_ID)
                ?: -1L
            EntryDetailScreen(
                uiState = uiState,
                entryId = entryId,
                onBack = { navController.popBackStack() },
                onDelete = { id ->
                    viewModel.deleteEntry(id)
                    navController.popBackStack()
                }
            )
        }

        // 6. Profile / settings
        composable(HydraDestination.Profile.route) {
            ProfileScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onSaveProfile = { name, weight, activity ->
                    viewModel.updateProfile(name, weight, activity)
                },
                onResetToday = viewModel::resetToday
            )
        }
    }
}
