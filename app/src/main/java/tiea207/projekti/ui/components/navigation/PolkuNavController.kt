package tiea207.projekti.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tiea207.projekti.ui.PolkuAppState
import tiea207.projekti.ui.screen.ListScreen
import tiea207.projekti.ui.screen.LocalTrails
import tiea207.projekti.ui.screen.RecordScreen
import tiea207.projekti.ui.viewmodel.RecordViewModel
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

/**
 * Provides the navigation graph for the main application screens.
 *
 * This NavHost is responsible for mapping routes from [TopLevelDestination] to their
 * corresponding screen composables.
 *
 * @param modifier The modifier to be applied to the NavHost.
 * @param appState The application state holder, which includes the NavController.
 * @param startDestination The route string for the initial screen to display, defaults to [TopLevelDestination.RECORD]
 */
@Composable
fun PolkuNavHost(
    modifier: Modifier = Modifier,
    appState: PolkuAppState,
    recordViewModel: RecordViewModel,
    startDestination: String = TopLevelDestination.RECORD.route // RECORD as a default destination
) {
    val navController = appState.navController

    // Create the shared ViewModel, scoped to the entire NavHost graph.
    // Shares state between all screens in this graph.
    val sharedViewModel: SharedViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // --- Route for the RECORD screen ---
        composable(TopLevelDestination.RECORD.route) {
            RecordScreen(
                sharedViewModel = sharedViewModel,
                viewModel = recordViewModel // Use the single instance from MainActivity
            )
        }

        // --- Route for the LOCAL_TRAILS screen ---
        composable(TopLevelDestination.LOCAL_TRAILS.route) {
            // Create a TrailsListViewModel scoped ONLY to this destination.
            val localTrailsViewModel: TrailsListViewModel = viewModel(factory = ViewModelFactory)
            LocalTrails(
                navigateToScreen = appState::navigateToTopLevelDestination,
                sharedViewModel = sharedViewModel,
                viewModel = localTrailsViewModel
            )
        }

        // --- Route for the TRAIL_LIST (LIPAS) screen ---
        composable(TopLevelDestination.TRAIL_LIST.route) {
            // Create another, SEPARATE TrailsListViewModel scoped ONLY to this destination.
            val listViewModel: TrailsListViewModel = viewModel(factory = ViewModelFactory)
            ListScreen(
                navigateToScreen = appState::navigateToTopLevelDestination,
                sharedViewModel = sharedViewModel,
                viewModel = listViewModel
            )
        }
//        TopLevelDestination.entries.forEach { destination ->
//            composable(destination.route) { backStackEntry ->
//
//                // Find the NavBackStackEntry for the entire graph
//                val navGraphEntry = remember(backStackEntry) {
//                    navController.getBackStackEntry(navController.graph.id)
//                }
//
//                val sharedViewModel: SharedViewModel =
//                    viewModel(viewModelStoreOwner = navGraphEntry)
//                val localTrailViewModel: TrailsListViewModel =
//                    viewModel(factory = ViewModelFactory, viewModelStoreOwner = navGraphEntry)
//                val lipasTrailViewModel: TrailsListViewModel =
//                    viewModel(factory = ViewModelFactory, viewModelStoreOwner = navGraphEntry)
//
//                when (destination) {
//                    TopLevelDestination.LOCAL_TRAILS -> LocalTrails(
//                        modifier = modifier,
//                        navigateToScreen = appState::navigateToTopLevelDestination,
//                        sharedViewModel = sharedViewModel,
//                        viewModel = localTrailViewModel
//                    )
//
//                    TopLevelDestination.RECORD -> RecordScreen(
//                        modifier = modifier,
//                        sharedViewModel = sharedViewModel,
//                        viewModel = recordViewModel
//                    )
//
//                    TopLevelDestination.TRAIL_LIST -> ListScreen(
//                        modifier = modifier,
//                        navigateToScreen = appState::navigateToTopLevelDestination,
//                        sharedViewModel = sharedViewModel,
//                        viewModel = lipasTrailViewModel
//                    )
//                }
//            }
//        }
    }
}
