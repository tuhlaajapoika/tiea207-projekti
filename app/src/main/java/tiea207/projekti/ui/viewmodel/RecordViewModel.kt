package tiea207.projekti.ui.viewmodel

import android.app.Application
import android.location.Location
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import tiea207.projekti.PermissionManager
import tiea207.projekti.PermissionState
import tiea207.projekti.feature.markers.Coordinates
import tiea207.projekti.feature.markers.Marker
import tiea207.projekti.feature.markers.Route
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.location.LocationRepository
import tiea207.projekti.services.location.LocationUpdateService
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.state.LocationButtonState
import tiea207.projekti.ui.state.RecordingState
import tiea207.projekti.ui.state.SelectedTrailState
import tiea207.projekti.utils.toFormattedTimeString
import kotlin.coroutines.cancellation.CancellationException

private const val LOG_TAG = "RecordViewModel"
private const val DEFAULT_ZOOM_LEVEL = 17f

// SavedState specifics
private const val KEY_CAMERA_LAT = "cameraLat"
private const val KEY_CAMERA_LNG = "cameraLng"
private const val KEY_CAMERA_ZOOM = "cameraZoom"
private const val KEY_CAMERA_BEARING = "cameraBearing"
private const val KEY_CAMERA_TILT = "cameraTilt"

/**
 * A ViewModel that handles the state of RecordScreen.
 *
 * @param locationClient App's main location client provider
 * @param lipasTrailDao Database access object for LipasTrail entities
 */
class RecordViewModel(
    private val application: Application,
    private val savedStateHandle: SavedStateHandle,
    private val locationClient: FusedLocationProviderClient,
    val permissionManager: PermissionManager,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao,
) : ViewModel() {

    // If this ViewModel is ready
    private val _isReady = MutableStateFlow(false)
    val isReady = _isReady.asStateFlow()

    // Uses LocationUpdateService to get the current location even when app is out of focus
    private val _currentLocation = MutableStateFlow<Location?>(null)
    //val currentLocation = _currentLocation.asStateFlow()

    // Expose the PermissionState object directly from the manager.
    val permissionState: StateFlow<PermissionState> = permissionManager.permissionState

    private val _locationButtonState = MutableStateFlow(LocationButtonState())
    val locationButtonState: StateFlow<LocationButtonState> = _locationButtonState.asStateFlow()

    // Camera position
    private val _cameraPosition = MutableStateFlow<CameraPosition?>(null)
    val cameraPosition: StateFlow<CameraPosition?> = _cameraPosition.asStateFlow()

    // ViewModel init ------------------------------------------------------------------------------

    init {

//        // Read the saved state ONCE and initialize our camera position flow.
//        val savedLat = savedStateHandle.get<Double>(KEY_CAMERA_LAT)
//        val savedLng = savedStateHandle.get<Double>(KEY_CAMERA_LNG)
//        val savedZoom = savedStateHandle.get<Float>(KEY_CAMERA_ZOOM)
//        val savedBearing = savedStateHandle.get<Float>(KEY_CAMERA_BEARING)
//        val savedTilt = savedStateHandle.get<Float>(KEY_CAMERA_TILT)
//
//        if ((savedLat != null && savedLat != 0.0) && (savedLng != null && savedLng != 0.0)) {
//            _cameraPosition.value = CameraPosition(
//                LatLng(savedLat, savedLng),
//                savedZoom ?: DEFAULT_ZOOM_LEVEL,
//                savedTilt ?: 0f,
//                savedBearing ?: 0f
//            )
//        } else {
//            // If no saved state, default to Jyväskylä immediately.
//            _cameraPosition.value = CameraPosition.fromLatLngZoom(
//                LatLng(62.24, 25.75), // Jyväskylä
//                DEFAULT_ZOOM_LEVEL
//            )
//        }

        viewModelScope.launch {

            if (localTrailDao.count() == 0) {
                try {
                    val trail1 = LocalTrail.createTrail(
                        id = 1,
                        name = "#1 Esimerkki reitti",
                        routeLength = 11.11,
                        geometry = Geometry(),
                        address = "Testikatu 7",
                        cityCode = "179" // Jyväskylä
                    )
                    val trail2 = LocalTrail.createTrail(
                        id = 2,
                        name = "#2 Esimerkki reitti",
                        routeLength = 22.22,
                        geometry = Geometry(),
                        address = "Testikatu 10",
                        cityCode = "091" // Helsinki
                    )
                    // Use upsert instead of insert for safety if they might already exist
                    // Uncomment if you want to test global search
                    localTrailDao.upsertAll(listOf(trail1, trail2))
                } catch (e: Exception) {
                    Log.e(LOG_TAG, "Error inserting test trails.", e)
                }
            }

            // Collect latest location from the foreground service via LocationRepository
            launch {
                LocationRepository.locations.collectLatest { location ->
                    _currentLocation.value = location
                }
            }

            // Perform initial "work"
            try {
                withTimeout(666) { // delay
                    if (permissionState.value.hasLocationPermission) {
                        Log.d(
                            LOG_TAG,
                            "INIT: Location permission granted. Attempting to get location..."
                        )
                        locationClient.lastLocation.await()
                    }
                }
            } catch (_: TimeoutCancellationException) {
                // If no location arrives within the timeout, just continue.
                Log.w(LOG_TAG, "INIT: Timed out waiting for first location.")
            } catch (e: SecurityException) {
                // If permissions are not granted, just continue.
                Log.w(LOG_TAG, "INIT: Location permission denied.", e)
            }

            // After the work and delay, signal that the UI can be shown.
            _isReady.value = true
            Log.d(LOG_TAG, "INIT: ViewModel is ready.")
        }
    }

    /**
     * Called when the ViewModel is no longer used and will be destroyed.
     */
    override fun onCleared() {
        super.onCleared()
        LocationUpdateService.stopService(application)
        Log.d(LOG_TAG, "ViewModel cleared. All services stopped.")
    }


    // SearchBar section ---------------------------------------------------------------------------

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchFocused = MutableStateFlow(false)

//    private val _selectedTrail = MutableStateFlow<Trail?>(null)
//    val selectedTrail: StateFlow<Trail?> = _selectedTrail.asStateFlow()
//
//    // UI dropdown menu reacts to trail selection
//    private val _trailIsSelected = MutableStateFlow(false)
//
//    // Helps as a state when selecting the same trail again
//    private val _hasMovedTrailSelection = MutableStateFlow(false)
//    //val hasMovedTrailSelection: StateFlow<Boolean> = _hasMovedTrailSelection.asStateFlow()

    private val _selectedTrailState = MutableStateFlow(SelectedTrailState())
    val selectedTrailState: StateFlow<SelectedTrailState> = _selectedTrailState.asStateFlow()

    val selectedTrail: StateFlow<Trail?> = _selectedTrailState
        .map { it.trail }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Using SQL queries enable better filtering and performance.
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val searchedTrails: StateFlow<List<Trail>> =
        _searchQuery.combine(_isSearchFocused) { query, isFocused ->
            Pair(query, isFocused)
        }
            .debounce(200)
            .flatMapLatest { (query, isFocused) ->
                if (!isFocused || query.length < 2 || (_selectedTrailState.value.trail != null && _selectedTrailState.value.isConsumed)) {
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

    /**
     * Called by the UI when the search bar's focus state changes.
     * @param isFocused True if the search bar is now focused.
     */
    fun onSearchFocusChanged(isFocused: Boolean) {
        _isSearchFocused.value = isFocused
        // If the user focuses the search bar, we should allow a new search.
        if (isFocused) {
            //_trailIsSelected.value = false
            _selectedTrailState.update { it.copy(isConsumed = true) }
        }
    }

    /**
     * Called when the user triggers a search action (e.g. by pressing Enter).
     * If there is exactly one search result, it selects that trail automatically.
     * TODO: select all trails listed, draw all Polylines and Markers?
     *
     * @param query The current search query.
     */
    fun onSearch(query: String) {
        val currentResults = searchedTrails.value
        if (currentResults.size == 1) {
            // If there's only one result, select it automatically.
            onTrailSelected(currentResults.first())
        } else {
            _isSearchFocused.value = false
        }
        // If there are 0 or > 1 results, do nothing and let the user pick from the dropdown.
        Log.d(
            LOG_TAG,
            "Search triggered for query: '$query'. Found ${currentResults.size} results."
        )
    }

    /**
     * Called when the user changes the search query.
     * @param query The new search query.
     */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        // If the user clears the query, we should also clear the selection
        if (query.isBlank()) {
            resetTrailSelection()
        } else {
            // When user starts typing, allow a new selection
            _selectedTrailState.update { it.copy(isConsumed = true) }
        }
    }

    /**
     * Called when a trail is selected from the dropdown menu.
     * @param trail The trail that was selected.
     */
    fun onTrailSelected(trail: Trail) {
        // If the new selection is the same trail AND the camera has already moved, do nothing.
        if (_selectedTrailState.value.trail?.id == trail.id && _selectedTrailState.value.isConsumed) {
            Log.d(LOG_TAG, "Re-selection of the same trail, action already consumed. Ignoring.")
            // Hide dropdown by ensuring search is not focused
            _isSearchFocused.value = false
            return
        }

        // A new trail is selected and the event is NOT consumed yet.
        _selectedTrailState.value = SelectedTrailState(trail = trail, isConsumed = false)

        Log.d(LOG_TAG, "cameraPosition.value: ${cameraPosition.value}; cameraPositionState.position: ${cameraPositionState.position}") // TODO: Remove after debugging
        // Also update the query to show the selected trail's name
        _searchQuery.value = trail.name ?: ""
        _isSearchFocused.value = false // TODO: Check if valid here
    }


    /**
     * The function that performs the camera move. It should be called by the UI
     * after observing an un-consumed state.
     */
    fun consumeTrailSelection() {
        val currentState = _selectedTrailState.value
        val trail = currentState.trail

        // (safeguard) Should not happen if called correctly.
        if (currentState.isConsumed || trail == null) {
            Log.e(LOG_TAG, "consumeTrailSelection called with invalid trail state.")
            return
        }

        // Mark as consumed immediately to prevent re-execution
        _selectedTrailState.update { it.copy(isConsumed = true) }

        // User has selected a trail, skip the initial camera movement.
        if (!_cameraInitLocationDone.value) {
            Log.d(LOG_TAG, "onTrailSelected called, skip the initial camera movement.")
            _cameraInitLocationDone.value = true
        }

        val allCoordinates = trail.location?.geometries?.features
            ?.flatMap { it.geometry?.coordinates ?: emptyList() }
            ?.mapNotNull { coordinate ->
                val longitude = coordinate.getOrNull(0)
                val latitude = coordinate.getOrNull(1)
                if (latitude != null && longitude != null) LatLng(latitude, longitude) else null
            } ?: emptyList()

        if (allCoordinates.isEmpty()) {
            Log.w(LOG_TAG, "Selected trail has no coordinates.")
            return
        }

        val furthestDistance = calculateFurthestDistance(allCoordinates)
        val zoomLevel = getZoomLevelForDistance(furthestDistance)
        val centerPoint = allCoordinates.first() // Center on the start of the trail.

        Log.d(
            LOG_TAG,
            "Calculated furthest distance: $furthestDistance m, setting zoom to: $zoomLevel"
        )

        // Interrupt any other animations in progress.
        if (cameraAnimationJob.isActive) {
            cameraAnimationJob.cancel()
        }

        cameraAnimationJob = viewModelScope.launch {
            try {
                // Move the camera to the selected trail's location with scaled zoom level
                setCameraPosition(latLng = centerPoint, zoom = zoomLevel)
                // Update button state
                _locationButtonState.update { it.copy(isCenteredOnUser = false) }
            } catch (e: CancellationException) {
                Log.d(LOG_TAG, "onTrailSelected animation was cancelled.", e)
                // Prepare state for camera movement (re-selection)
//                _trailIsSelected.value = false
//                _hasMovedTrailSelection.value = false
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error in onTrailSelected animation.", e)
                // Prepare state for camera movement on error
//                _trailIsSelected.value = false
//                _hasMovedTrailSelection.value = false
            }
        }
    }

    /**
     * Calculates the greatest distance in meters from the first coordinate to any other coordinate in the list.
     *
     * @param coordinates A list of LatLng points for the trail.
     * @return The maximum distance in meters, or 0.0 if the list is empty/small.
     */
    private fun calculateFurthestDistance(coordinates: List<LatLng>): Float {
        if (coordinates.size < 2) return 0f

        val startPoint = coordinates.first()
        var maxDistance = 0f
        val distanceResult = FloatArray(1)

        // Iterate through all points other than the start point
        for (i in 1 until coordinates.size) {
            Location.distanceBetween(
                startPoint.latitude, startPoint.longitude,
                coordinates[i].latitude, coordinates[i].longitude,
                distanceResult
            )
            if (distanceResult[0] > maxDistance) {
                maxDistance = distanceResult[0]
            }
        }
        return maxDistance
    }

    /**
     * Converts a distance in meters to an appropriate Google Maps zoom level.
     * These values are approximate and can be adjusted for better framing.
     *
     * @param distanceInMeters The distance to frame.
     * @return A float representing the Google Maps zoom level.
     */
    private fun getZoomLevelForDistance(distanceInMeters: Float): Float {
        return when {
            distanceInMeters > 100000 -> 8f   // > 100 km
            distanceInMeters > 50000 -> 9f    // > 50 km
            distanceInMeters > 25000 -> 10f   // > 25 km
            distanceInMeters > 10000 -> 11f   // > 10 km
            distanceInMeters > 5000 -> 12.33f    // > 5 km
            distanceInMeters > 2500 -> 12.66f    // > 2.5 km
            distanceInMeters > 1000 -> 13f    // > 1 km
            distanceInMeters > 500 -> 15f     // > 500 m
            distanceInMeters > 250 -> 16f     // > 250 m
            else -> DEFAULT_ZOOM_LEVEL        // < 250 m, use the default close-up zoom
        }
    }

    /**
     * Resets trail selection state.
     */
    fun resetTrailSelection() {
        _selectedTrailState.value = SelectedTrailState()
    }

    // Google Maps section -------------------------------------------------------------------------

    private val _isMapReady = MutableStateFlow(false)
    val isMapReady = _isMapReady.asStateFlow()

    // cameraAnimationJob helps with animation interruptions, initial state as completed job.
    private var cameraAnimationJob: Job = Job().apply { complete() }

    // Initial camera position after startup
    private val _cameraInitLocationDone = MutableStateFlow(false)
    val cameraInitLocationDone: StateFlow<Boolean> =
        _cameraInitLocationDone.asStateFlow()

    val cameraPositionState: CameraPositionState = run {
        val lat = savedStateHandle.get<Double>(KEY_CAMERA_LAT)
        val lng = savedStateHandle.get<Double>(KEY_CAMERA_LNG)
        val zoom = savedStateHandle.get<Float>(KEY_CAMERA_ZOOM)
        val bearing = savedStateHandle.get<Float>(KEY_CAMERA_BEARING)
        val tilt = savedStateHandle.get<Float>(KEY_CAMERA_TILT)

        if (lat != null && lng != null && zoom != null && bearing != null && tilt != null) {
            Log.d(LOG_TAG, "Restoring camera position from SavedStateHandle.")
            val position = CameraPosition(LatLng(lat, lng), zoom, tilt, bearing)
            CameraPositionState(position = position)
        } else {
            Log.d(LOG_TAG, "No saved camera position found. Initializing new state.")
            CameraPositionState() // Default initial state
        }
    }

    // MapProperties for GoogleMap(), needed for enabling location overlay: blue location indicator etc.
    val mapProperties: StateFlow<MapProperties> = permissionManager.permissionState
        .map { permissionState ->
            // Create a new MapProperties object based on the latest permission state.
            INITIAL_MAP_PROPERTIES.copy(isMyLocationEnabled = permissionState.hasLocationPermission)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = INITIAL_MAP_PROPERTIES // Start with the default value
        )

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
            myLocationButtonEnabled = false, // Replaced by app's MyLocationButton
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
     * Saves the current camera position to the SavedStateHandle.
     * User can switch apps, click on our app's notification and the camera position stays as it was.
     * @param position The current camera position.
     */
    fun saveCameraPosition(position: CameraPosition) {
        savedStateHandle[KEY_CAMERA_LAT] = position.target.latitude
        savedStateHandle[KEY_CAMERA_LNG] = position.target.longitude
        savedStateHandle[KEY_CAMERA_ZOOM] = position.zoom
        savedStateHandle[KEY_CAMERA_BEARING] = position.bearing
        savedStateHandle[KEY_CAMERA_TILT] = position.tilt
        Log.d(LOG_TAG, "Camera position saved to state.")
    }

    /**
     * Called by the UI when the GoogleMap's onMapLoaded callback is invoked.
     */
    fun onMapLoaded() {
        if (_isMapReady.value) return
        _isMapReady.value = true
        Log.d(LOG_TAG, "Map is loaded.")
    }

    /**
     * Called by the UI to perform the one-time initial camera positioning.
     * Moves camera position when location is available, otherwise defaults to Jyväskylä.
     */
    fun setInitialLocation() {
        // If a trail selection has been consumed already, skip the initial camera movement.
        if (_selectedTrailState.value.trail != null && _selectedTrailState.value.isConsumed) {
            _cameraInitLocationDone.value = true
        }

        // (safeguard) If we have already done the initial camera movement.
        if (_cameraInitLocationDone.value) {
            return
        }

        Log.d(LOG_TAG, "setInitialLocation() processing...") // TODO: Remove after debugging

        // Start from Jyväskylä and adjust from there...
        val defaultLatLng = LatLng(62.24, 25.75) // Jyväskylä
        cameraPositionState.position =
            CameraPosition.fromLatLngZoom(defaultLatLng, DEFAULT_ZOOM_LEVEL)
//      _cameraPosition.value = CameraPosition.fromLatLngZoom(defaultLatLng, DEFAULT_ZOOM_LEVEL)

        viewModelScope.launch {

            val userLocation: Location? = try {
                withTimeout(7000) { // 7s timeout
                    _isMapReady.first { it } // Wait until the map is loaded
                    Log.d(LOG_TAG, "Map is ready. Attempting to get fresh location...")
                    //_currentLocation.first { it != null }
                    locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
                }
            } catch (_: TimeoutCancellationException) {
                Log.w(
                    LOG_TAG,
                    "Timed out getting fresh location. Falling back to last known location."
                )
                locationClient.lastLocation.await()
            } catch (e: SecurityException) {
                // Catch SecurityException if permissions are somehow revoked after the check.
                Log.e(
                    LOG_TAG,
                    "Failed to get location due to security exception, default location used.",
                    e
                )
                null // Permission denied, location is null
            }

            // If user makes a gesture, update states and return.
            if (_cameraInitLocationDone.value) {
                Log.d(
                    LOG_TAG,
                    "User gesture occurred during location fetch. Ignore initial camera position."
                )
                if (permissionManager.permissionState.value.hasLocationPermission) {
                    _locationButtonState.update { it.copy(isLocationAvailable = true) }
                }
                return@launch
            }

            if (userLocation != null) {
//                _cameraPosition.value = CameraPosition.fromLatLngZoom(
//                    LatLng(userLocation.latitude, userLocation.longitude),
//                    DEFAULT_ZOOM_LEVEL
//                )
                // Make location button active
                _locationButtonState.update {
                    it.copy(isLocationAvailable = true, isCenteredOnUser = true)
                }
                val targetLatLng = LatLng(userLocation.latitude, userLocation.longitude)
                setCameraPosition(targetLatLng, DEFAULT_ZOOM_LEVEL)
                _cameraInitLocationDone.value = true
                Log.i(LOG_TAG, "SUCCESS: Camera moved to initial user location.")
            } else {
                _cameraInitLocationDone.value = true
                Log.w(LOG_TAG, "FAILED: Initial location not found. Defaulting to Jyväskylä.")
            }
        }
    }

    /**
     * Called by the UI whenever the map's camera position changes.
     * It updates the state of the "My Location" button.
     *
     * @param cameraTarget The new target LatLng of the camera.
     */
    fun onCameraPositionChanged(cameraTarget: LatLng) {
        // Parameter [cameraTarget] was originally used for calculating the difference of distance to user location
        // which ended up being too buggy (commented out section).

        // A user gesture always breaks the "following" and "centered" state.
        if (cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE) {
            Log.d(LOG_TAG, "User gesture occurred. Resetting following state.")
            _locationButtonState.update {
                it.copy(isCenteredOnUser = false, isFollowing = false)
            }
            // User gesture, ignore skip the initial camera movement from now on.
            if (!_cameraInitLocationDone.value) {
                _cameraInitLocationDone.value = true
            }
        }

        // TODO: Add or move the camera tracking logic here if we want to track the user regardless of the recording state.

//        // Reason for commenting out: race condition after initial camera movement
//        val userLocation = _currentLocation.value
//        val isCentered = if (userLocation != null) {
//            val latDiff = abs(cameraTarget.latitude - userLocation.latitude)
//            val lonDiff = abs(cameraTarget.longitude - userLocation.longitude)
//            // A small tolerance for floating point comparisons
//            latDiff < 0.0001 && lonDiff < 0.0001
//        } else {
//            false
//        }
//        _locationButtonState.update { it.copy(isCenteredOnUser = isCentered) }
    }

    // TODO: Maps .animate(CameraUpdateFactory.zoomIn()) for zoom in/out buttons

    /**
     * Animates the camera to a new position and zoom level.
     *
     * @param latLng The target geographical coordinates.
     * @param zoom The zoom level to animate to, defaults to previous value.
     * @param durationMs The duration of the animation in milliseconds.
     */
    suspend fun setCameraPosition(
        latLng: LatLng,
        zoom: Float = cameraPositionState.position.zoom, // TODO: DEFAULT_ZOOM_LEVEL or previous value?
        durationMs: Int = 1000
    ) {
        // If the map isn't ready, do not attempt to create a CameraUpdate.
        if (!_isMapReady.value) {
            Log.w(LOG_TAG, "setCameraPosition called but map is not ready. Ignoring.")
            return
        }

        try {
            val newPosition = CameraPosition.builder()
                .bearing(0f) // North
                .target(latLng)
                .zoom(zoom)
                .build()
            val cameraUpdate = CameraUpdateFactory.newCameraPosition(newPosition)

            cameraPositionState.animate(cameraUpdate, durationMs)
        } catch (_: CancellationException) {
            Log.d(LOG_TAG, "Camera animation was cancelled by a new action.")
            // Current Github workaround for cancellation exception by catching and throwing an exception.
            // The app crashed if camera was moving and user gesture was done, or user pressed MyLocationButton repeatedly.
            throw CancellationException("Camera animation cancelled")
        } catch (e: Exception) {
            // Catch any other unexpected exceptions during animation.
            Log.e(LOG_TAG, "Caught unexpected exception during camera animation.", e)
        }
    }

    /**
     * An event called when the user clicks my location button.
     * It centers the camera on the user's current location.
     */
    fun onMyLocationButtonClick() {

        if (_locationButtonState.value.isPressed) {
            Log.d(LOG_TAG, "onMyLocationButtonClick ignored: Action already in progress.")
            return
        }

        // Interrupt any other animations in progress.
        if (cameraAnimationJob.isActive) {
            cameraAnimationJob.cancel()
        }

        cameraAnimationJob = viewModelScope.launch {
            try {
                // Set the button to pressed state
                //_locationButtonState.update { it.copy(isPressed = true) }
                _locationButtonState.update { it.copy(isPressed = true, isFollowing = true) }

                // Reset the state so we can move back to the same (selected) trail's location
                //_hasMovedTrailSelection.value = false
                _selectedTrailState.update { it.copy(isConsumed = false) }

                val location: Location? = locationClient.lastLocation.await()

                if (location != null) {
                    // Update the central location state
                    _currentLocation.value = location
                    // Update button state to show location is available
                    _locationButtonState.update { it.copy(isLocationAvailable = true) }
                    // Move the camera to the user's location with a default zoom level if user has zoomed out
                    val zoomLevel = maxOf(DEFAULT_ZOOM_LEVEL, cameraPositionState.position.zoom)
                    setCameraPosition(
                        latLng = LatLng(location.latitude, location.longitude),
                        zoom = zoomLevel,
                        durationMs = 800
                    )
                    _locationButtonState.update { it.copy(isCenteredOnUser = true) }
                } else {
                    Log.w(LOG_TAG, "onMyLocationButtonClick: Failed to get current location.")
                    // Optionally inform the user via a Toast or Snackbar
                }
            } catch (e: SecurityException) {
                Log.e(LOG_TAG, "Location permission denied in onMyLocationButtonClick.", e)
                _locationButtonState.update { it.copy(isLocationAvailable = false) }
            } catch (_: CancellationException) {
                // This will be caught if the user clicks the button again very quickly.
                Log.d(LOG_TAG, "MyLocationButtonClick job was cancelled.")
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error getting location in onMyLocationButtonClick.", e)
            } finally {
                // Always reset the pressed state, whether the job succeeded, failed, or was cancelled.
                _locationButtonState.update { it.copy(isPressed = false) }
            }
        }
    }

    // Recording section ---------------------------------------------------------------------------

    private val _recordingState = MutableStateFlow(RecordingState())
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private var recordingJob: Job? = null
    private var timerJob: Job? = null

    private val _allRoutes = MutableStateFlow<List<Route>>(emptyList())

    /**
     * Starts the process of collecting location points for a new route.
     * This should be called when the user starts recording.
     */
    fun startRouteRecording() {
        LocationUpdateService.startService(application) // Start background location service

        if (_recordingState.value.isRecording) return // Already running

        // Reset state for a new recording session
        _recordingState.value = RecordingState(isRecording = true, isPaused = false)

        // Ignore app startup initial location because user has started recording.
        if (!_cameraInitLocationDone.value) {
            _cameraInitLocationDone.value = true
        }

        // Update location button's states
        _locationButtonState.update {
            it.copy(
                isCenteredOnUser = true,
                isFollowing = true,
                isLocationAvailable = true
            )
        }

        // Start collecting location points
        recordingJob = viewModelScope.launch(Dispatchers.IO) {
            Log.d(LOG_TAG, "Starting route recording collection.")
            _currentLocation.collectLatest { location ->
                // Only process the location if recording is active and not paused.
                if (location == null || !_recordingState.value.isRecording || _recordingState.value.isPaused) {
                    return@collectLatest
                }

                // Launch a new coroutine in the main dispatcher to handle UI (camera).
                viewModelScope.launch {
                    // Only move the camera if "follow mode" is active.
                    if (_locationButtonState.value.isFollowing) {
                        if (!_locationButtonState.value.isCenteredOnUser) {
                            _locationButtonState.update { it.copy(isCenteredOnUser = true) }
                        }
                        setCameraPosition(
                            latLng = LatLng(location.latitude, location.longitude),
                            zoom = cameraPositionState.position.zoom, // Keep the current zoom level
                            durationMs = 666 // Animation duration in ms
                        )
                    }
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
        timerJob = viewModelScope.launch {
            Log.d(LOG_TAG, "Starting timer.")
            while (isActive) {
                delay(1_000)
                if (_recordingState.value.isRecording && !_recordingState.value.isPaused) {
                    _recordingState.update { it.copy(time = it.time + 1) }
                    val formattedTime = _recordingState.value.time.toFormattedTimeString()
                    // TODO: Remove logging when done testing
                    Log.d(LOG_TAG, "Recording time: $formattedTime")
                }
            }
        }
    }

    /**
     * Stops the collection of location points and the timer, resets [RecordingState].
     */
    fun stopRouteRecording() {
        LocationUpdateService.stopService(application) // Stop background location service
        recordingJob?.cancel()
        timerJob?.cancel()
        recordingJob = null
        timerJob = null
        _recordingState.update { it.copy(isRecording = false) }
        Log.d(LOG_TAG, "Stopped route recording.")
    }

    /**
     * Resets the [RecordingState] to its initial state.
     * This should be called when the user stops recording and discards the route without saving.
     */
    fun resetRecordingState() {
        _recordingState.update { RecordingState() }
    }

    /**
     * Pauses the timer and the collection of location points.
     */
    fun pauseRecording() {
        if (_recordingState.value.isRecording && !_recordingState.value.isPaused) {
            _recordingState.update { it.copy(isPaused = true) }
            Log.d(LOG_TAG, "Recording paused.")
        }
    }

    /**
     * Resumes the timer and the collection of location points.
     */
    fun resumeRecording() {
        if (_recordingState.value.isRecording && _recordingState.value.isPaused) {
            _recordingState.update { it.copy(isPaused = false) }
            Log.d(LOG_TAG, "Recording resumed.")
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
        Log.d(LOG_TAG, "Route added: ${route.name}")
        //emptyMarkers() //tyhjentää heti lisäyksen jälkeen
    }

    /**
     * Adds a marker to the route.
     * @param marker The marker to be added.
     */
    fun addMarker(marker: Marker) {
        _recordingState.update { it.copy(markers = it.markers + marker) }
    }

    /**
     * Removes a marker from the route.
     * @param marker The marker to be removed.
     */
    fun removeMarker(marker: Marker) {
        _recordingState.update { it.copy(markers = it.markers - marker) }
    }

    // Permissions section -------------------------------------------------------------------------

    /**
     * Called by the UI when the user grants or denies permissions.
     * @param result A map of permission names to their granted status.
     * @see PermissionManager.onPermissionResult
     */
    fun onPermissionResult(result: Map<String, Boolean>) {
        // Delegate the result directly to the PermissionManager.
        permissionManager.onPermissionResult(result)
    }

    /**
     * Returns a list of missing permissions.
     * @see PermissionManager.getMissingPermissions
     */
    fun getMissingPermissions(): Array<String> {
        return permissionManager.getMissingPermissions()
    }
}