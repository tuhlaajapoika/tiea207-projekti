package tiea207.projekti.ui.navigation.screen

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.data.position
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import tiea207.projekti.locationClient
import tiea207.projekti.services.SportSite
import tiea207.projekti.ui.navigation.searchbar.SearchBarCompose
import kotlin.math.round

/**
 * Composable that displays the main UI content for Record screen.
 * It is responsible for holding the map and related recording controls.
 *
 * @param modifier The modifier passed from the NavHost, containing necessary padding.
 */
@Composable
internal fun RecordScreen(modifier: Modifier = Modifier) {
    var selectedSite: SportSite? by remember { mutableStateOf(null) }
    val cameraPositionState = rememberCameraPositionState()
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        //Text("Map Screen")
        // TODO: move Google Maps to a separate file or function?
        // TODO: move Google Maps to a separate file
        GoogleMapView(
            modifier = Modifier,
            selectedSite = selectedSite
        )
        SearchBarCompose(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            onPlaceSelected = { site ->
                selectedSite = site
                site.location.geometries.features.firstOrNull()?.geometry?.coordinates?.let { coords ->
                    if (coords.size >= 2) {
                        val longitude = (coords[0][0] as? Number)?.toDouble()
                        val latitude = (coords[0][1] as? Number)?.toDouble()

                        if (latitude != null && longitude != null) {
                            val siteLatLng = LatLng(latitude, longitude)
                            cameraPositionState.position =
                                CameraPosition.fromLatLngZoom(siteLatLng, 15f)
                        }
                    }
                }
            }
        )
    }
}

/**
 * Composable that displays Google Maps in UI
 */
@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
@Composable
fun GoogleMapView(
    modifier: Modifier = Modifier,
    selectedSite: SportSite?
) {
    // If uiSettings are changed use 'val uiSettings by remember { mutableStateOf(...) }', otherwise
    // a simple 'remember' is sufficient.
    val uiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = true,
            rotationGesturesEnabled = true,
            compassEnabled = true,
            myLocationButtonEnabled = true
        )
    }

    // Replace with ViewModel's state.
    val cameraPositionState = rememberCameraPositionState()

    /*
     * LaunchedEffect implementation done partly with help of Google Gemini.
     *
     * This block will run only ONCE when GoogleMapView enters the screen.
     * If the location client changes, it will re-run.
     *
     * Use Unit if you only want it to run once: LaunchedEffect(Unit) { ... }
     */
    LaunchedEffect(locationClient) {
        locationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                val targetLatLng = if (location != null) {
                    // Use the actual user location
                    LatLng(location.latitude, location.longitude)
                } else {
                    // Provide a sensible default if location is not available
                    LatLng(62.24, 25.75) // Jyväskylä
                }
                cameraPositionState.position = CameraPosition.fromLatLngZoom(targetLatLng, 15f)
            }
            .addOnFailureListener {
                // Handle the case where location could not be fetched. Sets the default position for now.
                val defaultLatLng = LatLng(62.24, 25.75) // Jyväskylä
                cameraPositionState.position = CameraPosition.fromLatLngZoom(defaultLatLng, 15f)
            }
    }
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        uiSettings = uiSettings,
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
        // Move compass button away from status bar
        contentPadding = PaddingValues(
            //start = WindowInsets.safeContent.asPaddingValues().calculateStartPadding(), //  { layoutDirection = ... }
            top = WindowInsets.safeContent.asPaddingValues().calculateTopPadding(),
            //end = WindowInsets.safeContent.asPaddingValues().calculateEndPadding(), // { layoutDirection = ... }
            bottom = WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
        )
    )
    {
        selectedSite?.location?.geometries?.features?.firstOrNull()?.geometry?.coordinates?.let { coords ->
            if (coords.size >= 2) {
                val longitude = (coords[0][0] as? Number)?.toDouble()
                val latitude = (coords[0][1] as? Number)?.toDouble()

                if (latitude != null && longitude != null) {
                    val siteLatLng = LatLng(latitude, longitude)
                    Marker(
                        state = MarkerState(position = siteLatLng),
                        title = selectedSite.name,
                        snippet = selectedSite.location.address
                    )
                }
            }
        }
    }
}

