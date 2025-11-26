package tiea207.projekti.ui.viewmodel

import android.location.Location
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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.feature.markers.Coordinates
import tiea207.projekti.feature.markers.Marker
import tiea207.projekti.feature.markers.Route
import tiea207.projekti.services.location.LocationRepository
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao

/**
 * A ViewModel that handles the state of RecordScreen.
 *
 * @param locationClient App's main location client provider
 * @param lipasTrailDao Database access object for LipasTrail entities
 */
class RecordViewModel(
    private val locationClient: FusedLocationProviderClient,
    cityDao: CityDao,
    lipasTrailDao: LipasTrailDao
) : ViewModel() {

    // Uses LocationUpdateService to get the current location even when app is out of focus
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    // This is now the "source of truth" flow from the database
    private val databaseTrailsFlow: Flow<List<LipasTrail>> = lipasTrailDao.getAll()

    private val databaseCitiesFlow: Flow<List<City>> = cityDao.getAll()

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    private val _lipasTrails = MutableStateFlow<List<LipasTrail>>(emptyList())

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    private val _cities = MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities.asStateFlow()

    // SearchBar - variables -----------------------------------------------------------------------

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTrail = MutableStateFlow<LipasTrail?>(null)
    val selectedTrail: StateFlow<LipasTrail?> = _selectedTrail.asStateFlow()

    // UI dropdown menu reacts to trail selection
    private val _trailIsSelected = MutableStateFlow(false)

    private val _hasMovedCameraToTrail = MutableStateFlow(false)
    val hasMovedCameraToTrail: StateFlow<Boolean> = _hasMovedCameraToTrail.asStateFlow()

    @OptIn(FlowPreview::class)
    val searchedTrails: StateFlow<List<LipasTrail>> = combine(
        _searchQuery.debounce(200), // Debounce the search query
        _lipasTrails,
        _cities,
        _trailIsSelected
    ) { query, trails, cities, isSelected ->
        // Don't show results if the query is too short or if a trail is selected
        if (query.length < 2 || isSelected) {
            emptyList()
        } else {
            val lowerCaseQuery = query.lowercase()
            trails.filter { trail ->
                val nameMatches = trail.name?.contains(lowerCaseQuery, ignoreCase = true) == true
                val addressMatches =
                    trail.location?.address?.contains(lowerCaseQuery, ignoreCase = true) == true

                // Check if the trail is in a city that matches the query
                val cityMatches = trail.cityCode?.let { code ->
                    cities.any { city ->
                        city.code == code.toInt() && city.name?.contains(
                            lowerCaseQuery,
                            ignoreCase = true
                        ) == true
                    }
                } == true

                nameMatches || cityMatches || addressMatches
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Markers - variables -------------------------------------------------------------------------

    private val _allRoutes = MutableStateFlow<List<Route>>(emptyList())
    val allRoutes = _allRoutes.asStateFlow()

    private val _routePoints = MutableStateFlow<List<Coordinates>>(emptyList())
    val routePoints = _routePoints.asStateFlow() // read only markkereille että saa composeen

    private val _allMarkers = MutableStateFlow<List<Marker>>(emptyList()) // suositeltu käyttää muuttumattomana listana
    val allMarkers = _allMarkers.asStateFlow() //read only markkereille että saa composeen
    private var _showAddingRoute = MutableStateFlow(false)
    val showAddingRoute: StateFlow<Boolean> = _showAddingRoute.asStateFlow()

    // Google Maps - variables ---------------------------------------------------------------------

    // CameraPositionState is now tied to the ViewModel's lifecycle, not the composable's.
    val cameraPositionState = CameraPositionState()
    private val _latLngBeforeTrailSelection = MutableStateFlow<LatLng?>(null)
    val latLngBeforeTrailSelect = _latLngBeforeTrailSelection.asStateFlow()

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

    // ViewModel init ------------------------------------------------------------------------------

    // Load trails and cities from DAOs when the ViewModel is created
    init {
        // When the database is updated (prepopulation),
        // this flow will emit the new list, and _lipasTrails will be updated.
        viewModelScope.launch {
            try {
                databaseTrailsFlow.collect { trails ->
                    _lipasTrails.value = trails
                    Log.d("RecordViewModel", "Database updated. Got ${trails.size} trails.")
                }
            } catch (e: Exception) {
                Log.e("RecordViewModel", "Error loading trails from database.", e)
            }
        }

        // Load all cities
        viewModelScope.launch {
            try {
                databaseCitiesFlow.collect { cities ->
                    _cities.value = cities
                    Log.d("RecordViewModel", "Database updated. Got ${cities.size} cities.")
                }
            } catch (e: Exception) {
                Log.e("RecordViewModel", "Error loading cities from database.", e)
            }
        }
        // Collect latest location from the foreground service via LocationRepository
        viewModelScope.launch {
            LocationRepository.locations.collectLatest { location ->
                _currentLocation.value = location
            }
        }
    }

    // SearchBar - functions -----------------------------------------------------------------------

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        // If the user clears the query, we should also clear the selection
        if (query.isBlank()) {
            _selectedTrail.value = null
        }
        // Query changed, set to false here so that dropdown menu is visible again
        _trailIsSelected.value = false
    }

    fun onTrailSelected(trail: LipasTrail) {
        _selectedTrail.value = trail
        // Also update the query to show the selected trail's name
        _searchQuery.value = trail.name ?: ""
        _trailIsSelected.value = true
        _hasMovedCameraToTrail.value = false
    }

    // Markers - functions -------------------------------------------------------------------------

    /**
     * Adds a route to the route list.
     *
     * A temporary function for testing routes.
     *
     * @param route The route to be added.
     */
    fun addRoute(route: Route) {
        _allRoutes.update { it + route }
        Log.d("RecordViewModel", "Route added: ${route.name}")
    }

    /**
     * Toggles visibility of markers.
     */
    fun toggleShowAddMarkers() {
        _showAddingRoute.value = !_showAddingRoute.value
    }

    /**
     * Adds a point to the route.
     */
    fun addPoint(point: Coordinates) {
        _routePoints.update { it + point } // it vetoaa tämänhetkiseen listaan
    }

    /**
     * Adds a marker to the route.
     */
    fun addMarker(marker: Marker) {
        _allMarkers.update { it + marker }
    }

    /**
     * Removes a marker from the route.
     */
    fun removeMarker(marker: Marker) {
        _allMarkers.update { it - marker }
    }

    /**
     * Empties old markers and points for a new route.
     *
     * Function is called when `_showAddingRoute = false` which is when the user is done recording.
     */
    fun emptyMarkers() {
        _routePoints.value = emptyList()
        _allMarkers.value = emptyList()
        println("Markers and points emptied before booting")
    }

    // Google Maps - functions ---------------------------------------------------------------------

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

    /**
     * Fetches the initial location and sets the camera position.
     *
     * Runs on startup or after user has granted location permissions.
     */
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
        _latLngBeforeTrailSelection.value = cameraPositionState.position.target
        val cameraPosition = CameraPosition.builder()
            .bearing(0f) // North
            .target(latLng)
            .zoom(zoom)
            .build()

        cameraPositionState.position = cameraPosition
        _hasMovedCameraToTrail.value = true
    }

    /**
     * Reverts to previous GoogleMap camera position before a trail was selected.
     */
    fun revertCameraPosition() {
        _latLngBeforeTrailSelection.value?.let { previousLatLng ->
            val cameraPosition = CameraPosition.builder()
                .target(previousLatLng) // Use the non-null `previousLatLng`
                .bearing(0f)            // North
                .tilt(0f)               // Optional: Reset tilt to a flat view
                .zoom(15f)              // Or a previous zoom level if you stored it
                .build()

            cameraPositionState.position = cameraPosition
            resetTrailSelection()
        } ?: run {
            // Executes if `_latLngBeforeTrailSelect.value` was null.
            Log.e(
                "RecordViewModel",
                "revertCameraPosition called but no previous position was saved."
            )
        }
    }

    /**
     * Resets trail selection and states related to trail selection.
     */
    private fun resetTrailSelection() {
        _selectedTrail.value = null
        _trailIsSelected.value = false
        _hasMovedCameraToTrail.value = false
    }

    /**
     * Returns the FusedLocationProviderClient for location updates.
     *
     * @return FusedLocationProviderClient
     */
    fun getLocationClient(): FusedLocationProviderClient {
        return locationClient
    }

    fun getLocationFlow(): StateFlow<Location?> {
        return currentLocation
    }
}