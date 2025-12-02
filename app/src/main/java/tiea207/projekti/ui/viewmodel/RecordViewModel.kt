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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import tiea207.projekti.PermissionManager
import tiea207.projekti.PermissionState
import tiea207.projekti.feature.markers.Coordinates
import tiea207.projekti.feature.markers.Marker
import tiea207.projekti.feature.markers.Route
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.location.LocationRepository
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.state.RecordingState
import tiea207.projekti.util.toFormattedTimeString
import kotlin.collections.plus

/**
 * A ViewModel that handles the state of RecordScreen.
 *
 * @param locationClient App's main location client provider
 * @param lipasTrailDao Database access object for LipasTrail entities
 */
class RecordViewModel(
    private val locationClient: FusedLocationProviderClient,
    val permissionManager: PermissionManager,
    cityDao: CityDao,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

    // Uses LocationUpdateService to get the current location even when app is out of focus
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    // Expose the PermissionState object directly from the manager.
    val permissionState: StateFlow<PermissionState> = permissionManager.permissionState

    val cities: StateFlow<List<City>> = cityDao.getAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // SearchBar - variables -----------------------------------------------------------------------

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTrail = MutableStateFlow<Trail?>(null)
    val selectedTrail: StateFlow<Trail?> = _selectedTrail.asStateFlow()

    // UI dropdown menu reacts to trail selection
    private val _trailIsSelected = MutableStateFlow(false)

    private val _hasMovedCameraToTrail = MutableStateFlow(false)
    val hasMovedCameraToTrail: StateFlow<Boolean> = _hasMovedCameraToTrail.asStateFlow()

    // In case SQL queries aren't preferred.
//    @OptIn(FlowPreview::class)
//    val searchedTrails: StateFlow<List<Trail>> = combine(
//        _searchQuery.debounce(200), // Debounce the search query
//        allTrails,
//        cities,
//        _trailIsSelected
//    ) { query, trails, cities, isSelected ->
//        // Don't show results if the query is too short or if a trail is selected
//        if (query.length < 2 || isSelected) {
//            emptyList()
//        } else {
//            filterTrails(cities, trails, query)
//        }
//    }.stateIn(
//        scope = viewModelScope,
//        started = SharingStarted.WhileSubscribed(5000),
//        initialValue = emptyList()
//    )

    // Using SQL queries enable better filtering and performance.
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val searchedTrails: StateFlow<List<Trail>> = _searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.length < 2 || _trailIsSelected.value) {
                flowOf(emptyList())
            } else {
                flow {
                    // Combine DAO results and emit as a single flow (do not run emit in parallel, see .emit docs)
                    val lipasResults = lipasTrailDao.getAllMatchingQuery(query)
                    val localResults = localTrailDao.getAllMatchingQuery(query)
                    emit(lipasResults + localResults)
                }.flowOn(Dispatchers.IO) // Run DAOs in IO dispatcher to avoid blocking the main thread
            }
        }
        .stateIn( // Used for expensive operations
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Markers - variables -------------------------------------------------------------------------

    private val _recordingState = MutableStateFlow(RecordingState())
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private var recordingJob: Job? = null
    private var timerJob: Job? = null

    private val _allRoutes = MutableStateFlow<List<Route>>(emptyList())
    val allRoutes = _allRoutes.asStateFlow()

    /* Replaced with [RecordingState]
    private val _routePoints = MutableStateFlow<List<Coordinates>>(emptyList())
    val routePoints = _routePoints.asStateFlow() // read only markkereille että saa composeen

    private val _allMarkers = MutableStateFlow<List<Marker>>(emptyList()) // suositeltu käyttää muuttumattomana listana
    val allMarkers = _allMarkers.asStateFlow() //read only markkereille että saa composeen
    private var _showAddingRoute = MutableStateFlow(false)
    val showAddingRoute: StateFlow<Boolean> = _showAddingRoute.asStateFlow()

    private val _totalDistance = MutableStateFlow(0.0)
    val totalDistance = _totalDistance.asStateFlow()
    private val _timeSpent = MutableStateFlow(0)
    val timeSpent = _timeSpent.asStateFlow()
     */

    // Google Maps - variables ---------------------------------------------------------------------

    // CameraPositionState is now tied to the ViewModel's lifecycle, not the composable's.
    val cameraPositionState = CameraPositionState()
    private val _latLngBeforeTrailSelection = MutableStateFlow<LatLng?>(null)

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

    init {
        // Test data for LocalTrail
        viewModelScope.launch {
            if (localTrailDao.count() == 0) {
                try {
                    val trail1 = LocalTrail.createTrail(
                        name = "00: Test Trail",
                        routeLength = 11.11,
                        cityCode = "179" // Jyväskylä
                    )
                    val trail2 = LocalTrail.createTrail(
                        name = "01: Test Trail",
                        routeLength = 22.22,
                        cityCode = "091" // Helsinki
                    )
                    // Use upsert instead of insert for safety if they might already exist
                    // Uncomment if you want to test global search
                    //localTrailDao.upsertAll(listOf(trail1, trail2))
                } catch (e: Exception) {
                    Log.e("RecordViewModel", "Error inserting test trails.", e)
                }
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

    fun onTrailSelected(trail: Trail) {
        _selectedTrail.value = trail
        // Also update the query to show the selected trail's name
        _searchQuery.value = trail.name ?: ""
        _trailIsSelected.value = true
        _hasMovedCameraToTrail.value = false
    }

    // Markers - functions -------------------------------------------------------------------------

    /**
     * Starts the process of collecting location points for a new route.
     * This should be called when the user starts recording.
     */
    fun startRouteRecording() {
        if (_recordingState.value.isRecording) return // Already running

        // Reset state for a new recording session
        _recordingState.value = RecordingState(isRecording = true, isPaused = false)

        // Start collecting location points
        recordingJob = viewModelScope.launch(Dispatchers.IO) {
            Log.d("RecordViewModel", "Starting route recording collection.")
            LocationRepository.locations.collectLatest { location ->
                // Only process the location if recording is active and not paused.
                if (location == null || !_recordingState.value.isRecording || _recordingState.value.isPaused) {
                    return@collectLatest
                }

                val newPoint = Coordinates(location.latitude, location.longitude)

                _recordingState.update { currentState ->
                    val currentPoints = currentState.routePoints
                    val distanceToAdd = if (currentPoints.isNotEmpty()) {
                        val previousPoint = currentPoints.last()
                        val distanceResults = FloatArray(1)
                        Location.distanceBetween(
                            previousPoint.latitude, previousPoint.longitude,
                            newPoint.latitude, newPoint.longitude,
                            distanceResults
                        )
                        distanceResults[0]
                    } else {
                        0f
                    }

                    // Update the state with the new point and distance
                    currentState.copy(
                        routePoints = currentPoints + newPoint,
                        totalDistance = currentState.totalDistance + distanceToAdd
                    )
                }
            }
        }

        // Start the timer
        // TODO: test if we need to move the logic to a service?
        timerJob = viewModelScope.launch {
            Log.d("RecordViewModel", "Starting timer.")
            while (isActive) {
                delay(1_000)
                if (_recordingState.value.isRecording && !_recordingState.value.isPaused) {
                    _recordingState.update { it.copy(time = it.time + 1) }
                    val formattedTime = _recordingState.value.time.toFormattedTimeString()
                    Log.d(
                        "RecordViewModel",
                        "Recording time: $formattedTime"
                    )
                }
            }
        }
    }

    /**
     * Stops the collection of location points and the timer, resets [RecordingState].
     */
    fun stopRouteRecording() {
        recordingJob?.cancel()
        timerJob?.cancel()
        recordingJob = null
        timerJob = null
        _recordingState.update { it.copy(isRecording = false) }
        Log.d("RecordViewModel", "Stopped route recording.")
    }

    /**
     * Pauses the collection of location points and the timer.
     */
    fun pauseRecording() {
        if (_recordingState.value.isRecording && !_recordingState.value.isPaused) {
            _recordingState.update { it.copy(isPaused = true) }
            Log.d("RecordViewModel", "Recording paused.")
        }
    }

    /**
     * Resumes the collection of location points and the timer.
     */
    fun resumeRecording() {
        if (_recordingState.value.isRecording && _recordingState.value.isPaused) {
            _recordingState.update { it.copy(isPaused = false) }
            Log.d("RecordViewModel", "Recording resumed.")
        }
    }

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
        //emptyMarkers() //tyhjentää heti lisäyksen jälkeen
    }


//    /**
//     * Toggles visibility of markers.
//     */
//    fun toggleShowAddMarkers() {
//        _showAddingRoute.value = !_showAddingRoute.value
//    }
//
//    /**
//     * Adds a point to the route.
//     */
//    fun addPoint(point: Coordinates) {
//        _routePoints.update { it + point } // it vetoaa tämänhetkiseen listaan
//    }

    /**
     * Adds a marker to the route.
     */
    fun addMarker(marker: Marker) {
        _recordingState.update { it.copy(markers = it.markers + marker) }
    }

    /**
     * Removes a marker from the route.
     */
    fun removeMarker(marker: Marker) {
        _recordingState.update { it.copy(markers = it.markers - marker) }
    }

//    /**
//     * Päivittää kuljetun reitin pituuden tuodulla uudella pituudella
//     */
//    fun updateDistance(distance: Float) {
//        _totalDistance.update { it + distance }
//    }
//
//    /**
//     * Lisää laskuriin yhden, vastaa sekunttia
//     */
//    fun updateTime() {
//        _timeSpent.update { it + 1 }
//    }

//    /**
//     * Empties old markers and points for a new route. Also empties the total time spent and distance
//     * traveled
//     * Function is called when `_showAddingRoute = false` which is when the user is done recording.
//     */
//    fun emptyMarkers() {
//        _routePoints.value = emptyList()
//        _allMarkers.value = emptyList()
//        _totalDistance.value = 0.0
//        _timeSpent.value = 0
//        println("Markers and points emptied in preparation")
//        Log.d("RecordViewModel","Markers and points emptied before starting")
//    }

    // Google Maps - functions ---------------------------------------------------------------------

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

    fun getLocationFlow(): StateFlow<Location?> {
        return currentLocation
    }

    // Permission handling -------------------------------------------------------------------------

    /**
     * TODO: documentation
     */
    fun onPermissionResult(result: Map<String, Boolean>) {
        // Delegate the result directly to the PermissionManager.
        permissionManager.onPermissionResult(result)
    }

    /**
     * TODO: documentation
     */
    fun getMissingPermissions(): Array<String> {
        return permissionManager.getMissingPermissions()
    }
}