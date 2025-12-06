package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

@Composable
fun SearchBox(
    viewModel: TrailsListViewModel,
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp)
    ) {
        SearchBarCompose(
            query = query,
            cities = emptyList(),
            filteredResults = emptyList(),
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
            {}
        }
    )
}
