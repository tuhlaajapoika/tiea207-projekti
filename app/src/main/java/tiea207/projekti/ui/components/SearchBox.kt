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
import io.ktor.util.collections.setValue

@Composable
fun SearchBox(
    query: String,
    onQueryChanged: (value: String) -> Unit,
    showOnlyFavourites: Boolean = false,
    toggleFavourites: (value: Boolean) -> Unit = {}
) {
    // Search bar at the top (was previously in a separate Box that got overlapped)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp)
    ) {
        SearchBarCompose(
            query = query,
            cities = emptyList(),
            filteredResults = emptyList(),
            onQueryChanged = onQueryChanged,
            onTrailSelected = {},
            placeholder = "Hae reittiä...",
            enableDropdown = false,
            onSearch = {},
            onFocusChanged = {}
        )
    }

    FilterBox(showOnlyFavourites = showOnlyFavourites, toggleFavourites = toggleFavourites)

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
