package tiea207.projekti.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import tiea207.projekti.ui.navigation.NavBar
import tiea207.projekti.ui.navigation.PolkuNavHost
import tiea207.projekti.ui.navigation.TopLevelDestination

/**
 * Base composable for the application's main UI components.
 */
@Composable
fun PolkuApp(
    appState: PolkuAppState,
    modifier: Modifier = Modifier,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
) {

    // Select main startup screen
    val startDestination = TopLevelDestination.RECORD.route

    Scaffold(
        modifier = modifier.semantics {
            // For UiAutomator test
            // @see https://developer.android.com/develop/ui/compose/testing/interoperability#uiautomator-interop
            testTagsAsResourceId = true
        },
        containerColor = MaterialTheme.colorScheme.background, // Initially: Color.Transparent
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavBar(appState = appState)
        }
    ) { contentPadding ->
        PolkuNavHost(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
                // More testing is required to determine if the following lines are necessary.
//                .consumeWindowInsets(contentPadding)
//                .windowInsetsPadding(
//                    // safeDrawing prevents drawing over System UI or device cutout etc.
//                    // Here only horizontal dimensions are taken in account.
//                    WindowInsets.safeDrawing.only(
//                        WindowInsetsSides.Horizontal
//                    ),
//                ),
            appState,
            startDestination = startDestination
        )
    }
}