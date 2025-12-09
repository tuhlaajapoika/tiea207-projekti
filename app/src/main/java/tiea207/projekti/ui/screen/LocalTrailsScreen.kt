package tiea207.projekti.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.SearchBox
import tiea207.projekti.ui.components.TrailItem
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

/**
 * Composable that displays the main UI content for Search screen.
 */
@Composable
internal fun LocalTrails(
    modifier: Modifier = Modifier,
    sharedViewModel: SharedViewModel,
    navigateToRecordScreen: () -> Unit,
    viewModel: TrailsListViewModel
) {
    val filteredTrails: LazyPagingItems<Trail> = viewModel.filteredTrails.collectAsLazyPagingItems()
    val cities by sharedViewModel.cities.collectAsStateWithLifecycle()

    val cityCodeToNameMap = remember(cities) {
        cities.associate { it.code to (it.name) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
    ) {
        SearchBox(viewModel = viewModel)

        HorizontalDivider(modifier = Modifier.padding(5.dp), 2.dp)

        if (filteredTrails.itemCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ei omia reittejä.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        count = filteredTrails.itemCount,
                        // Providing a key is crucial for performance and stability
                        key = { index -> filteredTrails.peek(index)?.id ?: index }
                    ) { index ->
                        val trail = filteredTrails[index] // Access item by index
                        if (trail != null) {
                            val cityName = trail.cityCode?.let { cityCode ->
                                cityCodeToNameMap[cityCode.toInt()] ?: ""
                            }
                            TrailItem(
                                trail = trail,
                                cityName = cityName,
                                onSelectTrail = { selected ->
                                    sharedViewModel.selectTrail(selected)
                                    navigateToRecordScreen()
                                },
                                addToFavourites = viewModel::setFavourite,
                                onSaveTrail = {},
                            )
                        }
                    }
                }
            }
        }
    }
}
