package tiea207.projekti.ui.navigation

import android.Manifest
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import tiea207.projekti.ui.PolkuAppState
import tiea207.projekti.ui.navigation.screen.ListScreen
import tiea207.projekti.ui.navigation.screen.RecordScreen
import tiea207.projekti.ui.navigation.screen.SearchScreen


/**
 * Main navigation stack provider.
 *
 * Creates NavGraph for main screens
 */
@Composable
fun PolkuNavHost(
    modifier: Modifier,
    appState: PolkuAppState,
    startTopLevelDestination: TopLevelDestination,
) {
    val topLevelDestinations: List<TopLevelDestination> = TopLevelDestination.entries
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = startTopLevelDestination.route
    ) {
        topLevelDestinations.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    TopLevelDestination.SEARCH -> SearchScreen()
                    TopLevelDestination.RECORD -> RecordScreen()
                    TopLevelDestination.TRAIL_LIST -> ListScreen()
                }
            }
        }
    }
}
