package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Checkbox
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun FilterBox(modifier: Modifier) {
    Column(
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter 1")
                    Checkbox(
                        checked = true,
                        onCheckedChange = {},
                    )
                }
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter 2")
                    Checkbox(
                        checked = false,
                        onCheckedChange = {},
                    )
                }
            }

            Column {
                Text("Distance (km)")
                DistanceSlider()
            }
        }
    }
}

@Composable
fun DistanceSlider() {
    var sliderPosition by remember { mutableFloatStateOf(5f) }
    Column {
        Slider(
            value = sliderPosition,
            onValueChange = { sliderPosition = it },
            steps = 5,
            valueRange = 5f..100f, // TODO: Needs a better solutin
        )
        Text(text = "$sliderPosition (km)")
    }
}