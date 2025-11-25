package tiea207.projekti.ui.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.ui.components.FilterBox
import tiea207.projekti.ui.components.SearchBarCompose
import tiea207.projekti.ui.viewmodel.TrailsListViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

/**
 * Composable that displays the main UI content for List screen.
 */
@Composable
@Preview(showBackground = true)
internal fun ListScreen(
    modifier: Modifier = Modifier,
    viewModel: TrailsListViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    // Collect trails in a @Composable context (can't collect inside LazyColumn scope)
    val trails by viewModel.lipasTrails.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        SearchBarCompose(
            modifier = Modifier,
            query = "",
            hasMovedCamera = false,
            revertCamera = {},
            filteredResults = emptyList(),
            onQueryChanged = {},
            onTrailSelected = {},
            placeholder = "",
            enableDropdown = false
        )

        // Sort controls section
        SortControls(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            onSortChanged = { sortBy, ascending ->
                viewModel.sortTrails(sortBy, ascending)
            }
        )

        // TODO: this should be togglable
        FilterBox(
            Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            items(trails, { trail -> trail.id }) { trail ->
                TrailItem(trail = trail, addToFavourites = viewModel::setFavourite)
            }
        }
    }
}

@Composable
private fun TrailItem(trail: LipasTrail, addToFavourites: (Long, Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .animateContentSize(),
        onClick = { expanded = !expanded }
    ) {
        Row {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = trail.name ?: "Nimetön reitti",
                    style = MaterialTheme.typography.titleMedium
                )
                if (expanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Osoite: ${trail.location?.address ?: "Ei tiedossa"}")
                    Text(text = "Pituus: ${trail.properties?.routeLength ?: "-"} km")
                    Text(text = "Suosikki: ${(trail.favourite ?: false)}")
                    val isFavourite = trail.favourite ?: false
                    Button(
                        onClick = {
                            addToFavourites(
                                trail.id,
                                !isFavourite
                            )
                        }, // use setFavourite
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            if (isFavourite) "Remove favourite" else "Add to favourites",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = {
                        // TODO: route selection logic here
                    }
                ) {
                    Text(
                        "Select route", // TODO: Change this
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SortControls(
    modifier: Modifier = Modifier,
    onSortChanged: (TrailsListViewModel.SortBy, Boolean) -> Unit
) {
    var selectedSortBy by remember { mutableStateOf(TrailsListViewModel.SortBy.NAME) }
    var ascending by remember { mutableStateOf(true) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sort by:",
                style = MaterialTheme.typography.labelMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sort field selector
                Box {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true }
                    ) {
                        Text(
                            text = when (selectedSortBy) {
                                TrailsListViewModel.SortBy.NAME -> "Name"
                                TrailsListViewModel.SortBy.LENGTH -> "Length"
                            }
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Sort field dropdown"
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Name") },
                            onClick = {
                                selectedSortBy = TrailsListViewModel.SortBy.NAME
                                dropdownExpanded = false
                                onSortChanged(selectedSortBy, ascending)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Length") },
                            onClick = {
                                selectedSortBy = TrailsListViewModel.SortBy.LENGTH
                                dropdownExpanded = false
                                onSortChanged(selectedSortBy, ascending)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sort direction toggle
                IconButton(
                    onClick = {
                        ascending = !ascending
                        onSortChanged(selectedSortBy, ascending)
                    }
                ) {
                    Icon(
                        imageVector = if (ascending) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (ascending) "Sort ascending" else "Sort descending"
                    )
                }

                Text(
                    text = if (ascending) "A-Z" else "Z-A",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
