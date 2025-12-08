package tiea207.projekti.ui.components.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.currentBackStackEntryAsState
import tiea207.projekti.ui.PolkuAppState
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme


/**
 * Composable that renders the bottom navigation bar, automatically highlighting the item that
 * corresponds to the current screen.
 *
 * @param modifier Modifier for this navigation bar.
 * @param appState The application state holder which provides access to the NavController.
 */
@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    appState: PolkuAppState,
) {
    // This state object automatically updates when the back stack changes.
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    // Get the route of the currently visible screen.
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier.consumeWindowInsets(
            WindowInsets.safeContent.only(
                WindowInsetsSides.Horizontal
            )
        ), windowInsets = NavigationBarDefaults.windowInsets
    ) {
        // Iterate through the defined destinations.
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                // The item is selected if its route matches the current route.
                selected = (currentRoute == destination.route),
                onClick = { appState.navigateToTopLevelDestination(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.contentDescription
                    )
                },
                label = { Text(destination.label) }
            )
        }
    }
}


@Preview("default")
@Preview("dark theme", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun NavBarPreview() {
    ProjektiTheme {
        NavBar(appState = rememberPolkuAppState())
    }
}

