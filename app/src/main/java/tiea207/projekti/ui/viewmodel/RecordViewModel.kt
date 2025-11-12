package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import tiea207.projekti.services.trails.LipasTrailDao

/**
 * A ViewModel that handles the state of RecordScreen.
 *
 * @param locationClient App's main location client provider
 */
class RecordViewModel(
    private val locationClient: FusedLocationProviderClient,
    private val lipasTrailDao: LipasTrailDao
) : ViewModel() {

    // CameraPositionState is now tied to the ViewModel's lifecycle, not the composable's.
    val cameraPositionState = CameraPositionState()

    // MapProperties for GoogleMap()
    // It's needed for enabling location overlay: myLocationButton, blue location indicator etc.
    private val _mapProperties = MutableStateFlow(INITIAL_MAP_PROPERTIES) // default props
    val mapProperties = _mapProperties.asStateFlow()

    private val _mapUiSettings = MutableStateFlow(INITIAL_MAP_UI_SETTINGS)
    val mapUiSettings = _mapUiSettings.asStateFlow()

    // Companion object to define initial states for GoogleMap.
    // Provides smoother app launch in certain situations, similar to `initialValue = emptyList()`
    companion object {
        val INITIAL_MAP_UI_SETTINGS = MapUiSettings(
            // MapUiSettings defaults to all true
            compassEnabled = true,
            indoorLevelPickerEnabled = true,
            mapToolbarEnabled = true,
            myLocationButtonEnabled = true,
            rotationGesturesEnabled = true,
            scrollGesturesEnabled = true,
            scrollGesturesEnabledDuringRotateOrZoom = true,
            tiltGesturesEnabled = true,
            zoomControlsEnabled = true,
            zoomGesturesEnabled = true,
        )
        val INITIAL_MAP_PROPERTIES = MapProperties(
            isBuildingEnabled = false,
            isIndoorEnabled = false,
            isMyLocationEnabled = true,
            isTrafficEnabled = false,
            //latLngBoundsForCameraTarget = null,
            mapType = MapType.NORMAL,
            //maxZoomPreference = 21.0f,
            //minZoomPreference = 3.0f,
        )
    }

    /**
     * Enables the location layer and fetches the initial position.
     *
     * This function will be called by the UI once permissions are granted.
     */
    fun onPermissionsGranted() {
        _mapProperties.value = _mapProperties.value.copy(
            isMyLocationEnabled = true
        )
        getInitialLocation()
    }

    // Left as reference if something is needed during ViewModel init.
    init {
        // This init block runs ONCE when the ViewModel is created.
        //testDb()
        // Do not call getInitialLocation() here as it resets the camera position.
    }

    fun testDb() {
        viewModelScope.launch {
            try {
                val trail_iterator = lipasTrailDao.getAll().listIterator()
                val entry = trail_iterator.next()
                Log.i("TrailsListViewModel", "First db entry: $entry")
            } catch (e: Exception) {
                // Handle other potential exceptions.
                // For now, just set the default position
                Log.e("TrailsListViewModel", "Failed: db error", e)
            }
        }
    }

    internal fun getInitialLocation() {
        // Check if the position is (0,0) which means it was restored/reset by recompose etc.
        if (cameraPositionState.position.target.latitude == 0.0 && cameraPositionState.position.target.longitude == 0.0) {
            // Use coroutines in a ViewModel to prevent blocking.
            viewModelScope.launch {
                try {
                    // await() is a suspending extension function for Task<T>
                    val location = locationClient.lastLocation.await()
                    val targetLatLng = if (location != null) {
                        LatLng(location.latitude, location.longitude)
                    } else {
                        LatLng(62.24, 25.75) // Jyväskylä
                    }
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(targetLatLng, 15f)
                } catch (e: SecurityException) {
                    // Catch SecurityException if permissions are somehow revoked after the check.
                    // For now, just set the default position
                    Log.e(
                        "RecordViewModel",
                        "Failed to get location due to security exception, default location used.",
                        e
                    )
                    // Disable the location layer for GoogleMap().
                    _mapProperties.value = _mapProperties.value.copy(
                        isMyLocationEnabled = false
                    )
                    val defaultLatLng = LatLng(62.24, 25.75) // Jyväskylä
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(defaultLatLng, 15f)
                } catch (e: Exception) {
                    // Handle other potential exceptions.
                    // For now, just set the default position
                    Log.e("RecordViewModel", "Failed, default location used.", e)
                    val defaultLatLng = LatLng(62.24, 25.75) // Jyväskylä
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(defaultLatLng, 15f)
                }
            }
        }
    }

    /**
     * Sets GoogleMap camera position to the specified location.
     *
     * @param latLng LatLng coordinates
     * @param zoom camera view's zoom level
     */
    fun setCameraPosition(latLng: LatLng, zoom: Float) {
        cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, zoom)
    }
}