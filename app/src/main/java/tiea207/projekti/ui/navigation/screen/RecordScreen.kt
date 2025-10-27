package tiea207.projekti.ui.navigation.screen

import android.Manifest
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import tiea207.projekti.locationClient

/**
 * Composable that displays the main UI content for Record screen.
 */
@Composable
internal fun RecordScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        //Text("Map Screen")
        // TODO: move Google Maps to a separate file or function?
        GoogleMapView(modifier)
    }
}

/**
 * Composable that displays Google Maps in UI
 */
@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
@Composable
fun GoogleMapView(
    modifier: Modifier
) {
    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = true,
                rotationGesturesEnabled = true,
                compassEnabled = true,
                myLocationButtonEnabled = true
            )
        )
    }
    val cameraPositionState = rememberCameraPositionState()

    locationClient.lastLocation
        .addOnSuccessListener { location: Location? ->
            if (location != null) {
                cameraPositionState.position =
                    CameraPosition.fromLatLngZoom(LatLng(62.24, 25.75), 15f)
            }
        }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = uiSettings,
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM
    ) {}
}