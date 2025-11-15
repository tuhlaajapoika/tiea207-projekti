package tiea207.projekti.ui.navigation.searchbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.unit.dp
import tiea207.projekti.services.trails.LipasTrail

@Composable
fun SearchBarCompose(
    modifier: Modifier = Modifier,
    query: String,
    hasMovedCamera: Boolean,
    revertCamera: () -> Unit,
    filteredResults: List<LipasTrail>,
    onQueryChanged: (String) -> Unit,
    onTrailSelected: (LipasTrail) -> Unit,
    placeholder: String = "Search..."
) {

    val focusManager = LocalFocusManager.current
    var showDropdown by remember(filteredResults) {
        mutableStateOf(filteredResults.isNotEmpty())
    }

    Box(
        modifier = modifier // Sizes itself to fit the content
    ) {
        Column(
            modifier = Modifier.fillMaxSize().widthIn(max = 400.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                        .plus(24.dp),
                    bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = query,
                onValueChange = onQueryChanged, // Function passed from ViewModel
                placeholder = { Text(placeholder) }, // TODO: Tekstin sävyä enemmän taustalle projektia viimeistellessä
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (!focusState.isFocused) {
                            showDropdown = false
                        }
                    },
            )

            // Opens dropdown menu with search results
            if (showDropdown) {
                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    items(filteredResults) { trail ->
                        DropdownMenuItem(
                            text = { Text("${trail.name} — ${trail.location!!.address}") },
                            onClick = {
                                onTrailSelected(trail) // Notify the ViewModel
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
            }

            // TODO: Moves back to the position where user has moved and not the GPS location
            if (!showDropdown && hasMovedCamera) {
                Button(
                    onClick = { revertCamera() }, modifier = Modifier.padding(vertical = 8.dp),
                    content = { Text("Palaa") }
                )
            }
        }
    }
}
