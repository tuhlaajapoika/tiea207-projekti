package tiea207.projekti.ui.navigation.searchbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.launch
import tiea207.projekti.services.LipasHttpClient
import tiea207.projekti.services.SportSite

@Composable
fun SearchBarCompose(modifier: Modifier = Modifier, onPlaceSelected: (SportSite) -> Unit) {
    var query by remember { mutableStateOf("") } // TODO: Mikäli halutaan, että query teksti säilyy navigoidessa, siirretään ViewModeliin?
    var results by remember { mutableStateOf<List<SportSite>>(emptyList()) } // TODO: Jos query, niin myös results ViewModeliin?
    //var isFocused by remember { mutableStateOf(false) } // TODO: muuttujaa ei käytetä
    var textFieldWidth by remember { mutableFloatStateOf(Size.Zero.width) }
    var showDropdown by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val lipasClient = remember { LipasHttpClient() }

    Box(
        modifier = modifier
            .padding(
                horizontal = 24.dp,
                vertical = WindowInsets.safeDrawing.asPaddingValues()
                    .calculateTopPadding() + 24.dp // Calculates 24.dp from device's status bar
            )
    ) {
        TextField(
            value = query,
            onValueChange = { newValue -> // TODO: Siirrä onValueChange sisältö ViewModeliin ja tee tässä pelkkä funktiokutsu?
                query = newValue
                if (query.length >= 2) {
                    coroutineScope.launch {
                        try {
                            val response = lipasClient.getExample()
                            // Checks if query is in name or address
                            val filtered = response.items.filter {
                                it.name.contains(query, ignoreCase = true) ||
                                        it.location.address.contains(query, ignoreCase = true)
                            }
                            results = filtered
                            showDropdown = filtered.isNotEmpty()
                        } catch (e: Exception) {
                            e.printStackTrace()
                            results = emptyList()
                            showDropdown = false
                        }
                    }
                } else {
                    results = emptyList()
                    showDropdown = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    // Store the size of the TextField in a state variable.
                    textFieldWidth = coordinates.size.toSize().width
                }
                .onFocusChanged { focusState ->
                    //isFocused = focusState.isFocused
                    if (!focusState.isFocused) {
                        showDropdown = false
                    }
                },
            placeholder = { Text("Hae reittiä") },
            singleLine = true
        )

        // Opens dropdown menu with search results
        // TODO: Draws over SearchBar on landscape mode with many search results
        DropdownMenu(
            expanded = showDropdown,
            onDismissRequest = { focusManager.clearFocus() },
            properties = PopupProperties(focusable = false),
            offset = DpOffset(
                x = 0.dp,
                y = 8.dp // 8.dp padding between the search bar and dropdown
            ),
            modifier = Modifier
                // Same width as TextField above
                .width(with(LocalDensity.current) { textFieldWidth.toDp() })
        ) {
            results.forEach { site ->
                DropdownMenuItem(
                    text = { Text("${site.name} — ${site.location.address}") },
                    onClick = {
                        query = site.name
                        results = emptyList()
                        focusManager.clearFocus()
                        showDropdown = false
                        onPlaceSelected(site)
                    }
                )
            }
        }
    }
}
