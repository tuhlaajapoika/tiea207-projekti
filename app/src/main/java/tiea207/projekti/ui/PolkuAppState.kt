package tiea207.projekti.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.util.trace
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import tiea207.projekti.ui.navigation.TopLevelDestination

@Composable
fun rememberPolkuAppState(
    navController: NavHostController = rememberNavController(),
//    coroutineScope: CoroutineScope = rememberCoroutineScope(),
//    networkMonitor: NetworkMonitor,
): PolkuAppState {
    //NavigationTrackingSideEffect(navController)
    return remember(
        navController,
//        coroutineScope,
//        networkMonitor,
    ) {
        PolkuAppState(
            navController = navController,
//            coroutineScope = coroutineScope,
//            networkMonitor = networkMonitor,
        )
    }
}


@Stable
class PolkuAppState(
    val navController: NavHostController,
//    coroutineScope: CoroutineScope,
//    networkMonitor: NetworkMonitor,
//    userNewsResourceRepository: UserNewsResourceRepository,
//    timeZoneMonitor: TimeZoneMonitor,
) {
    /**
     * Map of top level destinations to be used in the TopBar, BottomBar and NavRail. The key is the
     * route.
     */
    val topLevelDestinations: List<TopLevelDestination> = TopLevelDestination.entries

    /**
     * UI logic for navigating to a top level destination in the app. Top level destinations have
     * only one copy of the destination of the back stack, and save and restore state whenever you
     * navigate to and from it.
     *
     * @param topLevelDestination: The destination the app needs to navigate to.
     */
    fun navigateToTopLevelDestination(topLevelDestination: TopLevelDestination) {
        // trace is a wrapper around Android's native Trace API, it sends signals to the Android
        // system trace buffer for performance measurements (Android Studio Profiler).
        trace("Navigation: ${topLevelDestination.name}") {
            val topLevelNavOptions = navOptions {
                // Pop up to the start destination of the graph to avoid building up
                // a large stack of destinations on the back stack as users select items
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                // Avoid multiple copies of the same destination when re-selecting the same item
                launchSingleTop = true
                // Restore state when re-selecting a previously selected item
                restoreState = true
            }

            // Iterate through destinations and navigate to the correct one.
            // Passes the correct route and navOptions (set above) as parameters to navController.
            for (tld in topLevelDestinations) {
                if (tld.ordinal == topLevelDestination.ordinal) {
                    navController.navigate(route = topLevelDestination.route, topLevelNavOptions)
                }
            }
        }
    }
}

// Not in use currently.
private val NavGraph.startDestination: NavDestination?
    get() = findNode(startDestinationId)

// Not in use currently.
private tailrec fun findStartDestination(graph: NavDestination): NavDestination {
    return if (graph is NavGraph) findStartDestination(graph.startDestination!!) else graph
}
