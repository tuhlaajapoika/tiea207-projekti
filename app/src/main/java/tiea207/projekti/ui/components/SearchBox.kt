package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tiea207.projekti.services.cities.City
import tiea207.projekti.ui.viewmodel.SharedViewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

@Composable
fun SearchBox(
    viewModel: TrailsListViewModel
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp)
    ) {
        SearchBarCompose(
            query = query,
            onQueryChanged = viewModel::onSearchQueryChanged,
            onTrailSelected = {},
            placeholder = "Hae reittiä...",
            enableDropdown = false,
            onSearch = {},
            onFocusChanged = {}
        )
    }

    FilterBox(viewModel = viewModel)

    // Sort controls section
    SortControls(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        onSortChanged = { sortBy, ascending ->
            // Update the view model's sort parameters so filtered results update automatically
            viewModel.sortKey.value = sortBy
            viewModel.sortIsAscending.value = ascending
        }
    )
}
