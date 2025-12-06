package tiea207.projekti.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tiea207.projekti.ui.PolkuAppState
import tiea207.projekti.ui.screen.ListScreen
import tiea207.projekti.ui.screen.RecordScreen
import tiea207.projekti.ui.viewmodel.RecordViewModel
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
    val listViewModel: TrailsListViewModel = viewModel(factory = ViewModelFactory)
    //val myListViewModel: ListViewModel = viewModel(factory = ViewModelFactory)

    NavHost(
        navController = appState.navController,
        startDestination = startDestination
    ) {
        TopLevelDestination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    //TopLevelDestination.SEARCH -> SearchScreen(modifier = modifier)
                    TopLevelDestination.RECORD -> RecordScreen(modifier = modifier, recordViewModel)
                    TopLevelDestination.TRAIL_LIST -> ListScreen(modifier = modifier, listViewModel)
                }
            }
        }
    }
}
