package tiea207.projekti.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.LocationSearching
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tiea207.projekti.ui.state.LocationButtonState

/**
 * Composable that displays the My Location button.
 * @param modifier The modifier passed from the NavHost, containing necessary padding.
 * @param locationState The state of the location button.
 * @param onClick The callback to be invoked when the button is clicked.
 */
@Composable
fun MyLocationButton(
    modifier: Modifier = Modifier,
    locationState: LocationButtonState,
    onClick: () -> Unit
) {

    // Determine which icon to display based on the state.
    val icon = when {
        !locationState.isLocationAvailable -> Icons.Default.LocationDisabled
        locationState.isCenteredOnUser -> Icons.Default.MyLocation // Filled icon when centered
        else -> Icons.Outlined.LocationSearching // Outlined icon when not centered
    }

    val contentDescription = when {
        !locationState.isLocationAvailable -> "Sijaintia ei saatavilla"
        locationState.isCenteredOnUser -> "Keskitetty sijaintiin"
        else -> "Keskitä sijaintiin"
    }

    Button(
        onClick = onClick,
        // The button should be disabled if location is not available.
        enabled = !locationState.isPressed,
        modifier = modifier,
        content = {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription
            )
        }
    )
}