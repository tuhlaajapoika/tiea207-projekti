package tiea207.projekti.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tiea207.projekti.ui.viewmodel.TrailsListViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

/**
 * Composable that displays the main UI content for List screen.
 */
@Composable
internal fun ListScreen(
    modifier: Modifier = Modifier,
    viewModel: TrailsListViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    // Collect trails in a @Composable context (can't collect inside LazyColumn scope)
    val trails by viewModel.lipasTrails.collectAsStateWithLifecycle(initialValue = emptyList())

    LazyColumn(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        items(
            items = trails,
            key = { trail -> trail.id }
        ) { trail ->
            val name = remember(trail.name) {
                trail.name ?: "Unknown Trail"
            }
            Card(modifier = Modifier.padding(8.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = name)
                }
            }
        }
    }
}