package tiea207.projekti.ui.navigation.searchbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.trails.Trail

/**
 * Composable function for the search bar.
 *
 * @param modifier Modifier to be applied to the layout.
 * @param queryFieldModifier Modifier to be applied to the query field.
 * @param query The current search query.
 * @param filteredResults The list of filtered trails.
 * @param onQueryChanged Function to handle query changes.
 * @param onTrailSelected Function to handle trail selection.
 * @param onSearch Function to trigger on user action (e.g. by pressing Enter).
 * @param cities The list of cities.
 * @param placeholder Placeholder text for the search field.
 */
@Composable
fun SearchBarCompose(
    modifier: Modifier = Modifier,
    queryFieldModifier: Modifier = Modifier, // Calculate size for dynamic padding
    query: String,
    filteredResults: List<Trail>,
    onQueryChanged: (String) -> Unit,
    onTrailSelected: (Trail) -> Unit,
    onSearch: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    cities: List<City>,
    placeholder: String = "Hae reittiä..."
) {

    val focusManager = LocalFocusManager.current
    var showDropdown by remember(filteredResults) {
        mutableStateOf(filteredResults.isNotEmpty())
    }
    Box(
        modifier = modifier // Sizes itself to fit the content
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 400.dp)
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                        .plus(12.dp),
                    bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = query,
                shape = RoundedCornerShape(20.dp),
                onValueChange = onQueryChanged, // Function passed from ViewModel
                placeholder = { Text(placeholder) }, // TODO: Tekstin sävyä enemmän taustalle projektia viimeistellessä
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(queryFieldModifier)
                    .onFocusChanged { focusState ->
                        onFocusChanged(focusState.isFocused)
                        if (!focusState.isFocused) {
                            showDropdown = false
                        }
                    },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onQueryChanged("")
                                focusManager.clearFocus()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Tyhjennä haku"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search // Changes the Enter key to a Search icon
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { // Defines what happens when the Search key is pressed
                        onSearch(query)
                        focusManager.clearFocus()
                    }
                )
            )

            // Opens dropdown menu with search results
            if (showDropdown) {
                SearchResultsDropdown(
                    modifier = Modifier,
                    cities = cities,
                    results = filteredResults,
                    onTrailSelected = { trail: Trail ->
                        onTrailSelected(trail)
                        focusManager.clearFocus()
                    }
                )
            }
        }
    }
}

/**
 * Displays a dropdown list of trail search results.
 *
 * TODO: Adjust to search user recorded trails.
 *
 * @param modifier Modifier to be applied to the layout.
 * @param cities The list of cities.
 * @param results The list of trails to display.
 * @param onTrailSelected The callback invoked when a trail is selected.
 */
@Composable
fun SearchResultsDropdown(
    modifier: Modifier = Modifier, // Allow passing a modifier from the call site
    cities: List<City>,
    results: List<Trail>,
    onTrailSelected: (Trail) -> Unit
) {
    val cityCodeToNameMap = remember(cities) {
        cities.associate { it.code to (it.name) }
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp), // Add space between the TextField and the dropdown
        shape = MaterialTheme.shapes.large,
        //elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .heightIn(max = 400.dp)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Add a stable key for performance.
            items(
                items = results,
                key = { trail -> trail.id }
            ) { trail ->
                val cityName = trail.cityCode?.let { cityCode ->
                    cityCodeToNameMap[cityCode.toInt()] ?: "Tuntematon kaupunki"
                }
                SearchResultItem(
                    modifier = Modifier.padding(horizontal = 8.dp), // Padding within the list item's content.
                    cityName = cityName,
                    trail = trail,
                    onClick = { onTrailSelected(trail) }
                )
            }
        }
    }
}

/**
 * A single item in the search result list, displayed in a Card.
 * @param modifier Modifier to be applied to the layout.
 * @param cityName Name of the city where trail is located.
 * @param trail The trail to display.
 * @param onClick The callback invoked when the item is clicked.
 */
@Composable
private fun SearchResultItem(
    modifier: Modifier = Modifier,
    cityName: String?,
    trail: Trail,
    onClick: () -> Unit
) {
    val name = remember(trail.name) {
        trail.name ?: "Tuntematon reitti"
    }
    val lengthKm = remember(trail.properties?.routeLength) {
        trail.properties?.routeLength?.let { km ->
            "$km km"
        } ?: ""
    }
    // Build a string containing "address, city" if available.
    val locationString = remember(cityName, trail.location?.address) {
        buildString {
            val address = trail.location?.address
            if (!address.isNullOrBlank()) {
                append(address)
            }
            if (!cityName.isNullOrBlank()) {
                // If there was already an address, add a separator.
                if (isNotEmpty()) {
                    append(", ")
                }
                append(cityName)
            }

            if (isEmpty()) {
                append("Tuntematon sijainti")
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(12.dp) // Standard padding for list items
        ) {
            Column {
                // Trail's name with bigger font
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                // Trail's length with smaller font
                if (lengthKm.isNotEmpty()) {
                    Text(
                        text = lengthKm,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp // Explicitly set smaller
                    )
                }
                // Trail's location with smaller font
                Text(
                    text = locationString,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp // Explicitly set smaller
                )
            }
        }
    }
}