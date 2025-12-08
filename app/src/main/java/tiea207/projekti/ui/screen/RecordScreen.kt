package tiea207.projekti.ui.screen

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapColorScheme
import com.google.maps.android.clustering.ClusterItem
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.clustering.Clustering
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import tiea207.projekti.feature.markers.MarkerControl
import tiea207.projekti.feature.markers.RecordingControl
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.MyLocationButton
import tiea207.projekti.ui.components.SearchBarCompose
import tiea207.projekti.ui.components.SwipeMenuHandleHeight
import tiea207.projekti.ui.components.SwipeUpMenu
import tiea207.projekti.ui.state.RecordingState
import tiea207.projekti.ui.viewmodel.RecordViewModel
import tiea207.projekti.ui.viewmodel.SharedViewModel
import kotlin.math.roundToInt
import tiea207.projekti.ui.viewmodel.ViewModelFactory
import kotlin.collections.forEach

private const val LOG_TAG = "RecordScreen"

/**
 * Composable that displays the main UI content for Record screen.
 * It is responsible for holding the map and related recording controls.
 *
 * @param modifier The modifier passed from the NavHost, containing necessary padding.
 * @param viewModel ViewModel that has saved state and container variables
 */
@Composable
internal fun RecordScreen(
    modifier: Modifier = Modifier,
    sharedViewModel: SharedViewModel,
    viewModel: RecordViewModel
) {
    val focusManager = LocalFocusManager.current

    // SharedViewModel's StateFlows
    val cities by sharedViewModel.cities.collectAsStateWithLifecycle()

    // MyLocationButton
    val locationButtonState by viewModel.locationButtonState.collectAsStateWithLifecycle()

    // Initial camera movement
    val isCameraInitDone by viewModel.cameraInitLocationDone.collectAsStateWithLifecycle()

    // TODO: Siirrä SharedViewModeliin, jos on tarve estää haut, reittisiirtymät tms. tallennuksen aikana
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()

    // Search and trail selection
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredTrails by viewModel.searchedTrails.collectAsStateWithLifecycle()
    val selectedTrailState by viewModel.selectedTrailState.collectAsStateWithLifecycle()
    val selectedTrail by viewModel.selectedTrail.collectAsStateWithLifecycle()

    // Padding related
    val safeBottomPadding =
        WindowInsets.systemBars.only(WindowInsetsSides.Bottom).asPaddingValues()
    var swipeMenuOffset by remember { mutableFloatStateOf(0f) } // SwipeUpMenu specifics
    var searchBarHeight by remember { mutableIntStateOf(0) } // Search bar specifics

    // Permissions
    val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = viewModel::onPermissionResult
    )

    // One-time LaunchedEffect block for event listeners etc.
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    LaunchedEffect(Unit) {
        // This block runs only ONCE when RecordScreen enters the composition.
        // At this point, the map is ready to be initialized.

        // SharedViewModel event listener
        launch {
            sharedViewModel.trailSelectEvents.collect { trail ->
                Log.d(LOG_TAG, "New trail selection event received from SharedViewModel.")
                // Pass the trail to the RecordViewModel
                viewModel.onTrailSelected(trail)
            }
        }

        launch {
            // Logic to save camera position on change, used for SavedState.
            snapshotFlow { viewModel.cameraPositionState.position }
                .debounce(500)
                .collect { position ->
                    // This block will only execute after the camera has settled.

                    // Call your existing onCameraPositionChanged function
                    //viewModel.onCameraPositionChanged(position.target)

                    // Update SavedStateHandle
                    viewModel.saveCameraPositionState(position)
                }
        }
    }

    // React to the trail selection event
    LaunchedEffect(selectedTrailState) {
        // If there's a trail and its event has not been consumed yet...
        if (selectedTrailState.trail != null && !selectedTrailState.isConsumed) {
            // Move camera to the selected trail
            viewModel.consumeTrailSelection()
        }
    }

    // Trigger MyLocationButton's normal behaviour after system's permissions dialog (async call)
    var triggerMyLocationClick by remember { mutableStateOf(false) }

    LaunchedEffect(permissionState.hasLocationPermission, triggerMyLocationClick) {
        // This block runs whenever permissionState or triggerMyLocationClick changes.

        if (permissionState.hasLocationPermission && triggerMyLocationClick) {
            // If we have permission AND the button click triggered this, run the action.
            Log.d(
                LOG_TAG,
                "Permission granted after click, executing onMyLocationButtonClick."
            )
            viewModel.onMyLocationButtonClick()

            // Reset the trigger so this doesn't run again unintentionally.
            triggerMyLocationClick = false // Ignore linter
        }
    }

    // Move camera to the initial position once.
    LaunchedEffect(isCameraInitDone) {
        Log.d(LOG_TAG, "isCameraInitDone: $isCameraInitDone, setting initial location...")
        viewModel.setInitialLocation()
    }

    // Padding calculations for top: from search bar or status bar
    val dynTopPadding = with(LocalDensity.current) {
        val searchBarHeightDp = searchBarHeight.toDp().plus(12.dp)
        val safePadding = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

        remember(searchBarHeightDp, !recordingState.isRecording) {
            if (!recordingState.isRecording) {
                safePadding + searchBarHeightDp + 12.dp // 12.dp margin
            } else {
                safePadding + 12.dp
            }
        }
    }

    // Padding calculations for bottom
    val dynBottomPadding = with(LocalDensity.current) {
        remember(swipeMenuOffset, recordingState.isRecording) {
            if (recordingState.isRecording) {
                SwipeMenuHandleHeight + swipeMenuOffset.toDp() // convert pixels to dp
            } else {
                0.dp
            }
        }
    }

    // Padding calculations move buttons dynamically depending which UI elements are visible.
    val dynamicPadding = remember(dynBottomPadding, dynTopPadding) {
        PaddingValues(
            top = dynTopPadding,
            bottom = dynBottomPadding
        )
    }

    // Build UI based on the `hasPermissions` state
    Box(modifier = modifier) {
        GoogleMapView(
            modifier = Modifier.fillMaxSize(),
            viewModel = viewModel,
            recordingState = recordingState,
            cities = cities,
            selectedTrail = selectedTrail,
            focusManager = focusManager,
            dynamicPadding = dynamicPadding
        )

        MyLocationButton(
            modifier = Modifier
                .padding(
                    top = dynTopPadding,
                    end = 12.dp
                )
                .align(Alignment.TopEnd), // Position it at the top-right
            locationState = locationButtonState,
            onClick = {
                if (permissionState.hasLocationPermission) {
                    // If permission is already granted, just call the ViewModel function.
                    viewModel.onMyLocationButtonClick()
                } else {
                    triggerMyLocationClick = true  // Ignore linter
                    // If permission is missing, launch the system dialog.
                    val missingPermissions = viewModel.getMissingPermissions()
                    permissionLauncher.launch(missingPermissions)
                }
            }
        )

        if (!recordingState.isRecording) {
            // If not recording, show the simple "Start" button control.
            RecordingControl(
                modifier = Modifier.padding(
                    start = 12.dp,
                    bottom = safeBottomPadding.calculateBottomPadding()
                ),
                viewModel
            )
        } else {
            MarkerControl(
                modifier = Modifier
                    .padding(
                        start = 12.dp,
                        bottom = safeBottomPadding.calculateBottomPadding()
                    )
                    //.windowInsetsPadding(WindowInsets.safeDrawing)
                    .align(Alignment.BottomStart)
                    // Moves the buttons together with SwipeUpMenu element calculating the offset
                    // The negative sign is because offset moves down for positive Y.
                    .offset {
                        val staticOffset = SwipeMenuHandleHeight
                        val dynamicOffset = swipeMenuOffset.toDp()
                        val yOffset = -(staticOffset + dynamicOffset)
                        IntOffset(x = 0, y = yOffset.toPx().roundToInt())
                    },
                viewModel = viewModel,
                recordingState = recordingState
            )
            SwipeUpMenu(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                    ),
                time = recordingState.time,
                distance = recordingState.totalDistance,
                onOffsetChanged = { newOffset ->
                    swipeMenuOffset = newOffset // Update the offset state here
                }
            )
        }

        // Show search bar only when not recording
        if (!recordingState.isRecording) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                ) {
                    SearchBarCompose(
                        modifier = Modifier,
                        queryFieldModifier = Modifier.onSizeChanged { newSize ->
                            // Ignore linter, this is used for dynamic padding,
                            searchBarHeight = newSize.height
                        },
                        query = searchQuery,
                        cities = cities,
                        filteredResults = filteredTrails,
                        onQueryChanged = viewModel::onSearchQueryChanged, // Pass the ViewModel's function directly
                        onTrailSelected = viewModel::onTrailSelected,
                        onSearch = viewModel::onSearch,
                        onFocusChanged = viewModel::onSearchFocusChanged,
                        placeholder = "Hae reittiä..."
                    )
                }
            }
        }
    }
}

/**
 * Composable that displays Google Maps in UI
 */
@OptIn(
    MapsComposeExperimentalApi::class)
@Composable
private fun GoogleMapView(
    modifier: Modifier = Modifier,
    viewModel: RecordViewModel,
    recordingState: RecordingState,
    dynamicPadding: PaddingValues,
    focusManager: FocusManager,
    cities: List<City>,
    selectedTrail: Trail?
) {
    val cameraPositionState = viewModel.cameraPositionState

    val mapUiSettings by viewModel.mapUiSettings.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_UI_SETTINGS)
    val mapProperties by viewModel.mapProperties.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_PROPERTIES)
    val selectedTrailFeatures = selectedTrail?.location?.geometries?.features
    val lipasTrails by viewModel.allTrails.collectAsStateWithLifecycle()

    val isRecording = recordingState.isRecording
    val allMarkers = recordingState.markers
    val allRoutePoints = recordingState.routePoints

    val cityCodeToNameMap = remember(cities) {
        cities.associate { it.code to (it.name) }
    }

    val cityName = remember(selectedTrail?.id) {
        selectedTrail?.cityCode?.let { cityCode ->
            cityCodeToNameMap[cityCode.toInt()] ?: ""
        } ?: ""
    }

    // For each trail's feature, create a list of LatLng objects for Polylines.
    val featuresLatLng: List<List<LatLng>> =
        remember(selectedTrail) {
            selectedTrailFeatures?.mapNotNull { feature ->
                feature.geometry?.coordinates?.mapNotNull { coordinate ->
                    val longitude = coordinate.getOrNull(0)
                    val latitude = coordinate.getOrNull(1)
                    if (latitude != null && longitude != null) {
                        LatLng(latitude, longitude)
                    } else {
                        null
                    }
                }
            } ?: emptyList()
        }

    // Create list of LatLng objects of the current recording for Polylines.
    val routeLatLng: List<LatLng> = remember(allRoutePoints, isRecording) {
        if (isRecording) {
            // If we are actively recording, map the points to LatLng objects.
            allRoutePoints.map {
                LatLng(it.latitude, it.longitude)
            }
        } else {
            // If we are NOT recording, the list of points for the polyline
            // should be empty, ensuring it is cleared from the map.
            emptyList()
        }
    }

    // GoogleMap specific --------------------------------------------------------------------------

    LaunchedEffect(cameraPositionState.isMoving) {
        // This block will run whenever the 'isMoving' state changes.
        if (cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE) {
            // Tell the ViewModel that the user has manually moved the map.
            viewModel.onUserGesture()
        }
    }
    val lipasTrails by viewModel.allTrails.collectAsStateWithLifecycle()

    /*
     * Custom Cloud Map Styles - https://console.cloud.google.com/google/maps-apis/studio/styles
     * `cloudMapId` is for custom map styles.
     *
     * Using a map ID on Maps SDK for Android or Maps SDK for iOS triggers a map load that is charged against the Dynamic Maps SKU.
     * See Google Maps billing for more information: https://developers.google.com/maps/billing/gmp-billing
     */

    //val cloudMapId = stringResource(id = R.string.map_id_recreation)

    // Set background colour to prevent flashing on dark theme when rotating the device.
    val themeBackground = MaterialTheme.colorScheme.background
    val backgroundColorArgb = themeBackground.toArgb()
    val mapOptionsFactory = remember(backgroundColorArgb) {
        {
            GoogleMapOptions().apply {
                camera(cameraPositionState.position) // Fixes animations when navigating from another screen
                //backgroundColor(backgroundColorArgb)
                mapColorScheme(MapColorScheme.FOLLOW_SYSTEM)
                //mapId(cloudMapId)
            }
        }
    }

    val trailMarkers = remember(lipasTrails) {
        getAllMarkers(lipasTrails)
    }

    GoogleMap(
        modifier = modifier.background(themeBackground),
        cameraPositionState = cameraPositionState,
        uiSettings = mapUiSettings,
        properties = mapProperties, // contains the isMyLocationEnabled flag for the location layer
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
        googleMapOptionsFactory = mapOptionsFactory,
        onMapClick = {
            focusManager.clearFocus()
        },
        onMapLoaded = viewModel::onMapLoaded,
        contentPadding = PaddingValues(
            // Both `start` and `end` fix padding for buttons on landscape mode.
            // Hardcoded LayoutDirection.Ltr (Ltr vs Rtl; English vs Arabic) is not recommended for production but good enough for this project.
            start = WindowInsets.safeDrawing.asPaddingValues()
                .calculateStartPadding(LayoutDirection.Ltr),
            top = dynamicPadding.calculateTopPadding(),
            end = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LayoutDirection.Ltr),
            bottom = dynamicPadding.calculateBottomPadding()
        )
    ) {
        // Only for the selected trail marker for now.
        val selectedMarkerState = remember { MarkerState() }

        // Build Polyline segments from all the trail's features and their coordinates
        if (featuresLatLng.isNotEmpty()) {
            featuresLatLng.forEach { coordinates ->
                if (coordinates.size > 1) {
                    Polyline(
                        points = coordinates,
                        color = Color.Magenta,
                        width = 10f
                    )
                }
            }
        }

        // Take the first LatLng from features and set the marker
        featuresLatLng.firstOrNull()?.firstOrNull()?.let { markerPosition ->
            selectedMarkerState.position = markerPosition

            val snippet = remember(selectedTrail?.id) {
                buildString {
                    append(selectedTrail?.location?.address ?: "Tuntematon osoite")
                    if (cityName.isNotEmpty()) {
                        append(", $cityName")
                    }
                    selectedTrail?.properties?.routeLength?.let { length ->
                        if (length > 0) {
                            append(" – $length km")
                        }
                    }
                }
            }
            Marker(
                state = selectedMarkerState,
                title = selectedTrail?.name,
                snippet = snippet
            )
        }

        LaunchedEffect(selectedTrail) {
            // Check that a trail is actually selected and the marker has a valid position
            if (selectedTrail != null && selectedMarkerState.position.latitude != 0.0) {
                selectedMarkerState.showInfoWindow()
            } else {
                // If no trail is selected, hide any existing info window.
                selectedMarkerState.hideInfoWindow()
            }
        }


        listOf(trailMarkers).forEach { markers ->
            Clustering(
                items = markers,

                onClusterItemClick = { item ->
                    viewModel.onTrailSelected(item.itemtrail)
                    false
                },

                onClusterClick = { cluster ->
                    cameraPositionState.move(
                        update = CameraUpdateFactory.zoomIn()
                    )
                    false
                }//,
                // clusterItemContent = { item ->

                //}
            )
        }

        // NAUHOITUKSEN AIKAISET PIIRROKSET: ================================
        allMarkers.forEach { marker ->
            Marker(
                state = MarkerState(
                    LatLng(
                        marker.coordinates.latitude,
                        marker.coordinates.longitude
                    )
                ),
                title = marker.name,
                snippet = marker.description
            )
        }

        if (routeLatLng.size > 1) {
            // WORKAROUND: The Polyline is wrapped in a `listOf().forEach` to ensure
            // the GoogleMapScope is correctly preserved during recompositions
            // where `routeLatLng` (derived from a StateFlow) is updated.
            // A single Polyline is drawn with all the route points.
            listOf(routeLatLng).forEach { points ->
                Polyline(
                    points = points,
                    color = Color.Magenta,
                    width = 10f
                )
            }
        }
    }
}

private fun getAllMarkers(trails: List<Trail>): List<TrailClusterItem> {
    return trails.mapNotNull { trail ->
        val startCoordinate = trail.location?.geometries?.features?.firstOrNull()
            ?.geometry?.coordinates?.firstOrNull()

        val longitude = startCoordinate?.getOrNull(0)
        val latitude = startCoordinate?.getOrNull(1)

        if (latitude != null && longitude != null) {
            TrailClusterItem(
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

data class TrailClusterItem(
    val itemtrail: Trail,
    val itemposition: LatLng,
    val itemtitle: String,
    val itemsnippet: String
) : ClusterItem {
    override fun getPosition(): LatLng = itemposition

    override fun getTitle(): String = itemtitle

    override fun getSnippet(): String = itemsnippet

    override fun getZIndex(): Float? = 0f
}