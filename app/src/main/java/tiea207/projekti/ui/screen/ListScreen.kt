package tiea207.projekti.ui.screen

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.FilterBox
import tiea207.projekti.ui.components.SearchBox
import tiea207.projekti.ui.components.TrailItem
import tiea207.projekti.ui.components.navigation.TopLevelDestination
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory
import tiea207.projekti.utils.SortKeys

/**
 * Composable that displays the main UI content for List screen.
 */
@Composable
//@Preview(showBackground = true)
internal fun ListScreen(
    modifier: Modifier = Modifier,
    sharedViewModel: SharedViewModel,
    navigateToScreen: (TopLevelDestination) -> Unit,
    viewModel: TrailsListViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    // Collect trails in a @Composable context (can't collect inside LazyColumn scope)
    val trails by viewModel.lipasTrails.collectAsStateWithLifecycle(initialValue = emptyList())

    var query by remember { mutableStateOf("") }
    var sortKey by remember { mutableStateOf(SortKeys.NAME) }
    var sortIsAscending by remember { mutableStateOf(true) }

    var showFilterBox by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
    ) {

        SearchBox(query = query, onQueryChanged = {}, viewModel = viewModel)

        HorizontalDivider(modifier = Modifier.padding(5.dp), 2.dp)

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
                    addToFavourites = viewModel::setFavourite)
            }
        }
    }
}
