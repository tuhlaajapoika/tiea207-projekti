package tiea207.projekti.ui.navigation.screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tiea207.projekti.ui.theme.ProjektiTheme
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
    LazyColumn(
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // TODO: iterate trail items, see bikes example below
        item { DiceRow(modifier = Modifier, viewModel) }
    }
}

@Composable
fun DiceRow(
    modifier: Modifier = Modifier,
    viewModel: TrailsListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.padding(8.dp),
        onClick = { viewModel.rollDice() }
    ) {
        Column(modifier = modifier.padding(16.dp)) {
            Text(text = "First Dice: ${uiState.firstDieValue}")
            Text(text = "Second Dice: ${uiState.secondDieValue}")
            Text(text = "Rolls #: ${uiState.numberOfRolls}")
        }
    }
}

@Preview(name = "default")
@Preview(name = "dark theme", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewListScreen() {
    ProjektiTheme {
        ListScreen(modifier = Modifier)
    }
}

//@Composable
//fun BikeListScreen(viewModel: TrailsListViewModel = TrailsListViewModel()) {
//    val bikes by viewModel.bikes.collectAsState()
//    LazyColumn(modifier = Modifier.fillMaxSize()) {
//        items(bikes) { bike ->
//            BikeRow(bike)
//        }
//    }
//}
//@Composable
//fun BikeRow(bike: Bike) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(8.dp),
//        elevation = 4.dp
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Text(text = bike.name, style = MaterialTheme.typography.h6)
//            Text(text = "Battery: ${bike.batteryLevel}%")
//            Text(text = "Meters: ${bike.meters}")
//        }
//    }
//}
//@Preview(showBackground = true)
//@Composable
//fun PreviewBikeListScreen() {
//    BikeListScreen()
//}