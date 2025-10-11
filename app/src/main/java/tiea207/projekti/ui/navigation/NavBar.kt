package tiea207.projekti.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import tiea207.projekti.ui.PolkuAppState
import tiea207.projekti.ui.rememberPolkuAppState
import tiea207.projekti.ui.theme.ProjektiTheme

@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    appState: PolkuAppState,
    destination: TopLevelDestination
) {
    //val navController = appState.navController
    val startDestination = destination
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(
        modifier = modifier.consumeWindowInsets(
            WindowInsets.safeContent.only(
                WindowInsetsSides.Horizontal
            )
        ),
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                TopLevelDestination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = {
                            appState.navigateToTopLevelDestination(destination)
                            selectedDestination = index
                        },
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.contentDescription
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { contentPadding ->
        PolkuNavHost(modifier = Modifier.padding(contentPadding), appState, destination)
    }
}

@Preview()
@Composable
fun NavBarPreview() {
    ProjektiTheme {
        val appState = rememberPolkuAppState()
        NavBar(modifier = Modifier, appState, TopLevelDestination.RECORD)
    }
}

