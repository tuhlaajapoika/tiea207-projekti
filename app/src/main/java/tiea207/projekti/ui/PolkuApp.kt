package tiea207.projekti.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import tiea207.projekti.ui.components.navigation.NavBar
import tiea207.projekti.ui.components.navigation.PolkuNavHost
import tiea207.projekti.ui.components.navigation.TopLevelDestination
import tiea207.projekti.ui.viewmodel.RecordViewModel

/**
 * Base composable for the application's main UI components.
 */
@Composable
fun PolkuApp(
    appState: PolkuAppState,
    recordViewModel: RecordViewModel,
    modifier: Modifier = Modifier
) {
    // Select main startup screen
    val startDestination = TopLevelDestination.RECORD.route

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavBar(appState = appState)
        }
    ) { contentPadding ->
        PolkuNavHost(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding) // NavBar padding
                // Prevents screens inside PolkuNavHost from also adding padding for the NavBar if they use insets themselves.
                .consumeWindowInsets(contentPadding),
            appState,
            recordViewModel = recordViewModel,
            startDestination = startDestination
        )
    }
}