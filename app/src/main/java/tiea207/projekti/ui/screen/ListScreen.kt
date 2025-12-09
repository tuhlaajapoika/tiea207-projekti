package tiea207.projekti.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.flowOf
import tiea207.projekti.ui.components.SearchBox
import tiea207.projekti.ui.components.TrailItem
import tiea207.projekti.ui.components.navigation.TopLevelDestination
import tiea207.projekti.ui.components.navigation.TrailSource
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

/**
 * Composable that displays the main UI content for List screen.
 */
@Composable
internal fun ListScreen(
    modifier: Modifier = Modifier,
    sharedViewModel: SharedViewModel,
    navigateToScreen: (TopLevelDestination) -> Unit,
    viewModel: TrailsListViewModel
) {

    // Collect trails in a @Composable context (can't collect inside LazyColumn scope)
    val filteredTrails by viewModel.filteredTrails.collectAsStateWithLifecycle(initialValue = emptyList())

    // Set LIPAS trails as source data for this screen
    LaunchedEffect(Unit) {
        viewModel.trailSource.value = TrailSource.LIPAS
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
    ) {
        SearchBox(
            viewModel = viewModel,
        )

        HorizontalDivider(modifier = Modifier.padding(5.dp), 2.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            items(filteredTrails, { trail -> trail.id }) { trail ->
                TrailItem(
                    trail = trail,
                    onSelectTrail = { selected ->
                        sharedViewModel.selectTrail(selected)
                        navigateToScreen(TopLevelDestination.RECORD)
                    },
                    addToFavourites = viewModel::setFavourite,
                    onSaveTrail = viewModel::saveTrail,
                    onDeleteTrail = viewModel::deleteTrail
                )
            }
        }
    }
}
