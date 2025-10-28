package tiea207.projekti.ui.components

import android.content.res.Resources
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalResources

// NOTE: Just for reference, not in use currently

@Composable
fun PolkuScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable (() -> Unit) = {},
    bottomBar: @Composable (() -> Unit) = {},
    floatingActionButton: @Composable (() -> Unit) = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
//    backgroundColor: Color = ProjektiTheme.colors.uiBackground,   // For custom colours
//    contentColor: Color = ProjektiTheme.colors.textSecondary,     // For custom colours
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
//        containerColor = backgroundColor,
//        contentColor = contentColor,
        content = content
    )
}

/**
 * Remember and creates an instance of [PolkuScaffoldState]
 */
@Composable
fun rememberPolkuScaffoldState(
    resources: Resources = resources(),
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): PolkuScaffoldState = remember(resources, coroutineScope) {
    PolkuScaffoldState(resources, coroutineScope)
}


/**
 * Responsible for holding [androidx.compose.material.ScaffoldState]
 */
@Stable
class PolkuScaffoldState(
    private val resources: Resources,
    coroutineScope: CoroutineScope,
) {
    // Process content
    init {
        coroutineScope.launch { }
    }
}

/**
 * A composable function that returns the [Resources]. It will be recomposed when `Configuration`
 * gets updated.
 */
@Composable
@ReadOnlyComposable
private fun resources(): Resources {
    LocalConfiguration.current
    return LocalResources.current
}