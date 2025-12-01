package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

@Composable
fun SearchBox(
    query: String,
    onQueryChanged: () -> Unit,
    showOnlyFavourites: Boolean = false,
    toggleFavourites: (value: Boolean) -> Unit = {},
    viewModel: TrailsListViewModel
) {
    // Search bar at the top (was previously in a separate Box that got overlapped)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp)
    ) {
        SearchBarCompose(
            query = query,
            hasMovedCamera = false,
            revertCamera = {},
            cities = emptyList(),
            filteredResults = emptyList(),
            onQueryChanged = { onQueryChanged() },
            onTrailSelected = {},
            placeholder = "Hae reittiä...",
            enableDropdown = false
        )
    }

    FilterBox(showOnlyFavourites = showOnlyFavourites, toggleFavourites = toggleFavourites)

    // Sort controls section
    SortControls(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        onSortChanged = { sortBy, ascending ->
//            viewModel.sortTrails(sortBy, ascending)
        }
    )
}
