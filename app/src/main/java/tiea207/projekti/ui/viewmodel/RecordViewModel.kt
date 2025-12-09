package tiea207.projekti.ui.viewmodel

import android.app.Application
import android.location.Location
import android.util.Log
import androidx.compose.runtime.remember
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdate
import com.google.android.gms.maps.CameraUpdateFactory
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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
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
import tiea207.projekti.services.MyClusterItem
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.location.LocationRepository
import tiea207.projekti.services.location.LocationUpdateService
import tiea207.projekti.services.trails.LipasTrail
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

    // These are now the "source of truth" flows from the database
    val databaseLipasTrailsFlow: Flow<List<LipasTrail>> = lipasTrailDao.getAll()
//    private val databaseLocalTrailsFlow: Flow<List<LocalTrail>> = localTrailDao.getAll()
    val allTrails: StateFlow<List<Trail>> = databaseLipasTrailsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    private val databaseCitiesFlow: Flow<List<City>> = cityDao.getAll()

    // Expose the PermissionState object directly from the manager.
    val permissionState: StateFlow<PermissionState> = permissionManager.permissionState

    private val _locationButtonState = MutableStateFlow(LocationButtonState())
    val locationButtonState: StateFlow<LocationButtonState> = _locationButtonState.asStateFlow()

    // ViewModel init ------------------------------------------------------------------------------

    init {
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

            // Perform initial check for location.
            try {
                if (permissionState.value.hasLocationPermission) {
                    Log.d(
                        LOG_TAG,
                        "INIT: Location permission granted. Attempting to get location..."
                    )
                    locationClient.lastLocation.await()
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

    private val _selectedTrailState = MutableStateFlow(SelectedTrailState())
    val selectedTrailState: StateFlow<SelectedTrailState> = _selectedTrailState.asStateFlow()

    // Provided for simplicity and ease of use for the UI.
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
                if (!isFocused || query.length < 2 || (_selectedTrailState.value.trail != null && !_selectedTrailState.value.isConsumed)) {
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

        // If there's only one result, select it automatically.
        if (currentResults.size == 1) {
            // If ID's match, reset state for re-selection.
            // Setting `isConsumed = false` here would trigger movement during recomposition (LaunchedEffect).
            if (_selectedTrailState.value.trail?.id == currentResults.first().id) {
                resetTrailState()
            }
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
            resetTrailState()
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

        // Also update the query to show the selected trail's name
        _searchQuery.value = trail.name ?: ""
        _isSearchFocused.value = false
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

        // Mark as consumed immediately to prevent execution on recomposition.
        _selectedTrailState.update { it.copy(isConsumed = true) }

        // Update button state if we're recording
        if (_recordingState.value.isRecording) {
            _locationButtonState.update { it.copy(isFollowing = false) }
        }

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
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error in onTrailSelected animation.", e)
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
    fun resetTrailState() {
        _selectedTrailState.value = SelectedTrailState()
    }

    // Google Maps section -------------------------------------------------------------------------

    // Callback state for when the map is ready.
    private val _isMapReady = MutableStateFlow(false)

    // cameraAnimationJob helps with animation interruptions and it is started explicitly by us (onMyLocationButtonClick).
    private var cameraAnimationJob: Job = Job().apply { complete() }

    // Initial camera position after startup
    private val _cameraInitLocationDone = MutableStateFlow(false)
    val cameraInitLocationDone: StateFlow<Boolean> =
        _cameraInitLocationDone.asStateFlow()

    // Restores the camera position from the SavedStateHandle.
    val cameraPositionState: CameraPositionState = run { loadCameraPositionState() }

    // MapProperties for GoogleMap, needed for enabling location overlay: blue location indicator etc.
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
    fun saveCameraPositionState(position: CameraPosition) {
        savedStateHandle[KEY_CAMERA_LAT] = position.target.latitude
        savedStateHandle[KEY_CAMERA_LNG] = position.target.longitude
        savedStateHandle[KEY_CAMERA_ZOOM] = position.zoom
        savedStateHandle[KEY_CAMERA_BEARING] = position.bearing
        savedStateHandle[KEY_CAMERA_TILT] = position.tilt
        Log.d(LOG_TAG, "Camera position saved to state.")
    }

    /**
     * Restores the camera position from the SavedStateHandle.
     * @return The camera position state.
     */
    fun loadCameraPositionState(): CameraPositionState {
        val lat = savedStateHandle.get<Double>(KEY_CAMERA_LAT)
        val lng = savedStateHandle.get<Double>(KEY_CAMERA_LNG)
        val zoom = savedStateHandle.get<Float>(KEY_CAMERA_ZOOM)
        val bearing = savedStateHandle.get<Float>(KEY_CAMERA_BEARING)
        val tilt = savedStateHandle.get<Float>(KEY_CAMERA_TILT)

        if (lat != null && lng != null && zoom != null) {
            Log.d(LOG_TAG, "Restoring camera position from SavedStateHandle.")
            val position = CameraPosition(LatLng(lat, lng), zoom, tilt ?: 0f, bearing ?: 0f)
            return CameraPositionState(position = position)
        } else {
            Log.d(LOG_TAG, "No saved camera position found. Initializing new state.")
            return CameraPositionState() // Default initial state
        }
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

        // Start from Jyväskylä and adjust from there...
        val defaultLatLng = LatLng(62.24, 25.75) // Jyväskylä
        cameraPositionState.position =
            CameraPosition.fromLatLngZoom(defaultLatLng, DEFAULT_ZOOM_LEVEL)

        viewModelScope.launch {
            _isMapReady.first { it } // Wait until the map composable confirms it is ready.

            val userLocation: Location? = try {
                withTimeout(7000) { // 7s timeout
                    Log.d(LOG_TAG, "Map is ready. Attempting to get fresh location...")
                    locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
                }
            } catch (_: TimeoutCancellationException) {
                Log.w(
                    LOG_TAG,
                    "Timed out getting fresh location. Using last known location as a fallback."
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

    // TODO: Maps .animate(CameraUpdateFactory.zoomIn()) for zoom in/out buttons

    /**
     * Handles MyLocationButton state if a user gesture is detected by the UI.
     * Resets the "isCenteredOnUser" and "isFollowing" state.
     */
    fun onUserGesture() {
        // A user gesture always resets the state.
        _locationButtonState.update {
            it.copy(isCenteredOnUser = false, isFollowing = false)
        }
        // If this is the first user gesture, it also marks the initial camera setup as "done".
        if (!_cameraInitLocationDone.value) {
            _cameraInitLocationDone.value = true
        }
    }

    /**
     * Moves the camera to a new position and zoom level.
     *
     * @param latLng The target geographical coordinates.
     * @param zoom The zoom level to animate to, defaults to previous value.
     * @param duration The duration of the animation in milliseconds, defaults to 2000 ms.
     * @param animate True if the animation should be performed, false otherwise.
     */
    suspend fun setCameraPosition(
        latLng: LatLng,
        zoom: Float = cameraPositionState.position.zoom,
        duration: Int = 2000,
        animate: Boolean = true
    ) {
        // If the map isn't ready, do not attempt to create a CameraUpdate.
        if (!_isMapReady.value) {
            Log.w(LOG_TAG, "setCameraPosition called but map was not ready. Function call ignored.")
            return
        }

        val newPosition = CameraPosition.builder()
            .bearing(0f) // North
            .target(latLng)
            .zoom(zoom)
            .build()
        val cameraUpdate = CameraUpdateFactory.newCameraPosition(newPosition)

        if (animate) {
            animateCameraPosition(cameraUpdate, duration)
        } else {
            cameraPositionState.position = newPosition
        }
    }

    /**
     * Animates the camera to a new position and zoom level.
     *
     * @param cameraUpdate The new camera update.
     * @param duration The duration of the animation in milliseconds.
     */
    suspend fun animateCameraPosition(cameraUpdate: CameraUpdate, duration: Int) {
        try {
            cameraPositionState.animate(cameraUpdate, duration)
        } catch (_: CancellationException) {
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

        // Reset selected trail when we're recording and button is pressed.
        if (recordingState.value.isRecording) {
            resetTrailState()
        }

        cameraAnimationJob = viewModelScope.launch {
            try {

                // Set the button to pressed state
                _locationButtonState.update { it.copy(isPressed = true, isFollowing = true) }

                val location: Location? = locationClient.lastLocation.await()

                if (location != null) {
                    // Update the central location state
                    _currentLocation.value = location

                    // Update button state.
                    _locationButtonState.update {
                        it.copy(
                            isCenteredOnUser = true,
                            isLocationAvailable = true
                        )
                    }

                    // Move the camera to the user's location with a default zoom level if user has zoomed out
                    val zoomLevel = maxOf(DEFAULT_ZOOM_LEVEL, cameraPositionState.position.zoom)
                    setCameraPosition(
                        latLng = LatLng(location.latitude, location.longitude),
                        zoom = zoomLevel
                    )
                } else {
                    Log.w(LOG_TAG, "onMyLocationButtonClick: Failed to get current location.")
                    // TODO: Optionally inform the user via a Toast or Snackbar
                }
            } catch (e: SecurityException) {
                Log.e(LOG_TAG, "Location permission denied in onMyLocationButtonClick.", e)
                _locationButtonState.update { it.copy(isLocationAvailable = false) }
            } catch (_: CancellationException) {
                // This will be caught if the user clicks the button again very quickly.
                Log.d(LOG_TAG, "MyLocationButtonClick animation was cancelled.")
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
                    // cameraAnimationJob.isActive is true when user has pressed the MyLocationButton and
                    // we shouldn't move the camera until the animation is done.
                    if (_locationButtonState.value.isFollowing && !cameraAnimationJob.isActive) {
                        if (!_locationButtonState.value.isCenteredOnUser) {
                            _locationButtonState.update { it.copy(isCenteredOnUser = true) }
                        }
                        setCameraPosition(
                            latLng = LatLng(location.latitude, location.longitude),
                            zoom = cameraPositionState.position.zoom, // Keep the current zoom level
                            duration = 833 // Faster animation when following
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
                    // TODO: Remove logging when done testing the recording feature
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

    // Cluster section -----------------------------------------------------------------------------

    private val _trailMarkers = MutableStateFlow<List<MyClusterItem>>(emptyList())
    val trailMarkers: StateFlow<List<MyClusterItem>> = _trailMarkers.asStateFlow()

    private val _clusterItems = MutableStateFlow<List<MyClusterItem>>(emptyList())
    val clusterItems: StateFlow<List<MyClusterItem>> = _clusterItems.asStateFlow()

    init {
        loadTrails()
    }

    private fun loadTrails() {
        viewModelScope.launch {
            _trailMarkers.value = getAllMarkers(allTrails.value)
        }
    }

    private fun getAllMarkers(trails: List<Trail>): List<MyClusterItem> {
        return trails.mapNotNull { trail ->
            val startCoordinate = trail.location?.geometries?.features?.firstOrNull()
                ?.geometry?.coordinates?.firstOrNull()

            val longitude = startCoordinate?.getOrNull(0)
            val latitude = startCoordinate?.getOrNull(1)

            if (latitude != null && longitude != null) {
                MyClusterItem(
                    itemtrail = trail,
                    itemposition = LatLng(latitude, longitude),
                    itemtitle = trail.name ?: "Ei nimeä",
                    itemsnippet = trail.location?.address ?: "Ei osoitetta"
                )
            } else {
                null
            }
        }
    }

}