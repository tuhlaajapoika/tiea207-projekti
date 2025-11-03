package tiea207.projekti.ui.navigation.searchbar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.google.maps.android.ktx.model.cameraPosition
import kotlinx.coroutines.launch
import tiea207.projekti.services.LipasHttpClient
import tiea207.projekti.services.SportSite

@Composable
fun SearchBarCompose(modifier: Modifier = Modifier, onPlaceSelected: (SportSite) -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SportSite>>(emptyList()) }
    var isFocused by remember { mutableStateOf(false) }
    var showDropdown by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val lipasClient = remember { LipasHttpClient() }

    Column(modifier = modifier.padding(16.dp)) {
        TextField(
            value = query,
            onValueChange = { newValue ->
                query = newValue
                if (query.length >= 2) {
                    coroutineScope.launch {
                        try {
                            val response = lipasClient.getExample()
                            val filtered = response.items.filter { // Checks if query is in name or address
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
            modifier = Modifier.fillMaxWidth().onFocusChanged { focusState ->
                isFocused = focusState.isFocused
                if (!focusState.isFocused) {
                    showDropdown = false
                }
            },
            placeholder = { Text("Hae reittiä") },
            singleLine = true
        )

        // Opens dropdown menu with search results
        DropdownMenu(
            expanded = isFocused && showDropdown,
            onDismissRequest = { focusManager.clearFocus() },
            properties = PopupProperties(focusable = false),
            modifier = Modifier.fillMaxWidth()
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
