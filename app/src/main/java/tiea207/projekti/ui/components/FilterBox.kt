package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tiea207.projekti.ui.viewmodel.TrailsListViewModel

@Composable
fun FilterBox(
    modifier: Modifier = Modifier,
    viewModel: TrailsListViewModel,
) {
    val showOnlyFavourites by viewModel.onlyFavourites.collectAsStateWithLifecycle()
    val currentRange by viewModel.distanceRange.collectAsStateWithLifecycle()

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Vain suosikit",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Checkbox(
                        checked = showOnlyFavourites,
                        onCheckedChange = {
                            viewModel.favouritesToggle(!showOnlyFavourites)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            Column {
                Text(
                    "Etäisyys ${"%.1f".format(currentRange.start)} - ${"%.1f".format(currentRange.endInclusive)} km",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                DistanceRangeSlider(
                    range = currentRange,
                    onValueChange = { viewModel.updateDistanceRange(it) }
                )
            }
        }
    }
}

@Composable
fun DistanceRangeSlider(
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    Column {
        androidx.compose.material3.RangeSlider(
            value = range,
            onValueChange = onValueChange,
            valueRange = 0f..50f,
            steps = 30,
            colors = SliderDefaults.colors(
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                thumbColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}