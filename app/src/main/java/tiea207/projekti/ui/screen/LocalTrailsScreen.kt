package tiea207.projekti.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.ui.components.FilterBox
import tiea207.projekti.ui.components.SearchBox
import tiea207.projekti.ui.components.TrailItem
import tiea207.projekti.ui.components.navigation.TopLevelDestination
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

/**
 * Composable that displays the main UI content for Search screen.
 */
@Composable
internal fun LocalTrails(
    modifier: Modifier = Modifier,
    sharedViewModel: SharedViewModel,
    navigateToScreen: (TopLevelDestination) -> Unit,
    viewModel: TrailsListViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    val trail = LocalTrail.createTrail(
        name = "Example of personal Trail",
        routeLength = 25.0,
        geometry = Geometry(),
        address = "Teststreet 7"
    )
    val trails by remember { mutableStateOf(listOf(trail)) }
    var showFilterBox by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
    ) {
        SearchBox(query = query, onQueryChanged = {})

        HorizontalDivider(modifier = Modifier.padding(5.dp), 2.dp)


        if (trails.isEmpty()) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No personal routes yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                // TODO: this should be togglable
                if (showFilterBox) {
                    FilterBox(
                        Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    items(trails, { trail -> trail.id }) { trail ->
                        TrailItem(
                            trail = trail,
                            onSelectTrail = { selected ->
                                sharedViewModel.selectTrail(selected)
                                navigateToScreen(TopLevelDestination.RECORD)
                            },
                        ) { lon: Long, bol: Boolean -> Unit }
                    }
                }
            }
        }
    }
}
