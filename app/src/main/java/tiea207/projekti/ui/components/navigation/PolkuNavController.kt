package tiea207.projekti.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tiea207.projekti.AppContainer
import tiea207.projekti.MainApplication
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
    val sharedViewModel: SharedViewModel = viewModel(factory = ViewModelFactory)

    // Check if RecordViewModel is ready and initialise SharedViewModel.
    val isRecordViewModelReady by recordViewModel.isReady.collectAsStateWithLifecycle()
//    var isSharedDataLoaded by remember { mutableStateOf(false) }
//
//    LaunchedEffect(isRecordViewModelReady, isSharedDataLoaded) {
//        if (isRecordViewModelReady && !isSharedDataLoaded) {
//            sharedViewModel.loadData() // Initialise SharedViewModel flows.
//            isSharedDataLoaded = true // Ignore linter, mark as loaded to prevent re-triggering.
//        }
//    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        // Route for the RECORD screen
        composable(TopLevelDestination.RECORD.route) {
            RecordScreen(
                sharedViewModel = sharedViewModel,
                viewModel = recordViewModel // Use the single instance from MainActivity
            )
        }

        // Route for the LOCAL_TRAILS screen
        composable(TopLevelDestination.LOCAL_TRAILS.route) {
            // Create a TrailsListViewModel scoped ONLY to this destination.
            val listViewModel: TrailsListViewModel = viewModel(
                factory = TrailsListViewModelFactory(
                    container = (LocalContext.current.applicationContext as MainApplication).container,
                    sharedViewModel = sharedViewModel,
                    trailSource = TrailSource.LOCAL
                )
            )
            LocalTrails(
                navigateToRecordScreen = { navController.navigate(TopLevelDestination.RECORD.route) },
                sharedViewModel = sharedViewModel, // Still needed for onSelectTrail
                viewModel = listViewModel
            )
        }

        // Route for the TRAIL_LIST (LIPAS) screen
        composable(TopLevelDestination.TRAIL_LIST.route) {
            // Create another, SEPARATE TrailsListViewModel scoped ONLY to this destination.
            val listViewModel: TrailsListViewModel = viewModel(
                factory = TrailsListViewModelFactory(
                    container = (LocalContext.current.applicationContext as MainApplication).container,
                    sharedViewModel = sharedViewModel,
                    trailSource = TrailSource.LIPAS
                )
            )
            ListScreen(
                navigateToRecordScreen = { navController.navigate(TopLevelDestination.RECORD.route) },
                sharedViewModel = sharedViewModel, // Still needed for onSelectTrail
                viewModel = listViewModel
            )
        }
    }
}

/**
 * Helper factory for class for creating instances of [TrailsListViewModel] that takes SharedViewModel as a dependency.
 * Otherwise SharedViewModel would need to be created in AppContainer, making it live through the entire app lifecycle.
 * @param container container used for database access
 * @param sharedViewModel shared ViewModel for the app
 * @param trailSource trail source type to process within the ViewModel
 */
private class TrailsListViewModelFactory(
    private val container: AppContainer,
    private val sharedViewModel: SharedViewModel,
    private val trailSource: TrailSource
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrailsListViewModel::class.java)) {
            return TrailsListViewModel(
                sharedViewModel = sharedViewModel,
                trailSource = trailSource,
                lipasTrailDao = container.lipasTrailDao,
                localTrailDao = container.localTrailDao
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
