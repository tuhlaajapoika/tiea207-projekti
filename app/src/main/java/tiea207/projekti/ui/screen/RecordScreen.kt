package tiea207.projekti.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapColorScheme
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import tiea207.projekti.feature.markers.MarkerControl
import tiea207.projekti.feature.markers.RecordingControl
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.SwipeMenuHandleHeight
import tiea207.projekti.ui.components.SwipeUpMenu
import tiea207.projekti.ui.navigation.searchbar.SearchBarCompose
import tiea207.projekti.ui.state.RecordingState
import tiea207.projekti.ui.viewmodel.RecordViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory
import kotlin.math.roundToInt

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
    viewModel: RecordViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    val cities by viewModel.cities.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredTrails by viewModel.searchedTrails.collectAsStateWithLifecycle()
    val selectedTrail by viewModel.selectedTrail.collectAsStateWithLifecycle()

    val hasMovedCamera by viewModel.hasMovedCameraToTrail.collectAsStateWithLifecycle()

    // Poistaa haun näkyvistä kun siirrytään tallentamaan reittiä
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()

    val systemBarsInsets = WindowInsets.systemBars.asPaddingValues()

    // SwipeUpMenu specifics
    var swipeMenuOffset by remember { mutableFloatStateOf(0f) }

    // Search bar specifics
    var searchBarHeight by remember { mutableIntStateOf(0) }
    val focusManager = LocalFocusManager.current

    val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = viewModel::onPermissionResult // Directly pass the event handler
    )

    // Gets the initial location once and not on every recompose.
    LaunchedEffect(Unit) {
        viewModel.getInitialLocation()
    }

    // Draw UI based on the result of `permissionState.hasLocationPermission`
    Box(modifier = modifier) {
        if (permissionState.hasLocationPermission) {
            // PERMISSIONS GRANTED
            GoogleMapView(
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel,
                recordingState = recordingState,
                cities = cities,
                selectedTrail = selectedTrail,
                focusManager = focusManager,
                swipeMenuOffset = swipeMenuOffset,
                searchBarHeight = searchBarHeight
            )

            if (!recordingState.isRecording) {
                // If not recording, show the simple "Start" button control.
                RecordingControl(
                    modifier = Modifier.padding(systemBarsInsets),
                    viewModel
                )
            } else {
                MarkerControl(
                    modifier = Modifier.padding(systemBarsInsets)
                        .align(Alignment.BottomStart)
                        // Moves the buttons together with SwipeUpMenu element calculating the offset
                        // The negative sign is because offset moves down for positive Y.
                        .offset {
                            val staticOffset =
                                systemBarsInsets.calculateBottomPadding() + SwipeMenuHandleHeight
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
        } else {
            // PERMISSIONS NOT GRANTED
            Box {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Location permission is required to use the map.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                    Button(onClick = {
                        val missingPermissions = viewModel.getMissingPermissions()
                        if (missingPermissions.isNotEmpty()) {
                            permissionLauncher.launch(missingPermissions)
                        }
                    }) {
                        Text("Request Permissions")
                    }
                }
            }
        }
        // Show search bar only when not recording
        if (!recordingState.isRecording) {
            SearchBarCompose(
                modifier = Modifier,
                queryFieldModifier = Modifier.onSizeChanged { newSize ->
                    searchBarHeight = newSize.height
                },
                query = searchQuery,
                cities = cities,
                filteredResults = filteredTrails,
                hasMovedCamera = hasMovedCamera,
                revertCamera = viewModel::revertCameraPosition,
                onQueryChanged = viewModel::onSearchQueryChanged, // Pass the ViewModel's function directly
                onTrailSelected = viewModel::onTrailSelected,
                placeholder = "Hae reittiä..."
            )
        }
    }
}

/**
 * Composable that displays Google Maps in UI
 */
@Composable
private fun GoogleMapView(
    modifier: Modifier = Modifier,
    viewModel: RecordViewModel,
    recordingState: RecordingState,
    cities: List<City>,
    selectedTrail: Trail?,
    focusManager: FocusManager,
    swipeMenuOffset: Float,
    searchBarHeight: Int
) {
    val cameraPositionState = viewModel.cameraPositionState
    val mapUiSettings by viewModel.mapUiSettings.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_UI_SETTINGS)
    val mapProperties by viewModel.mapProperties.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_PROPERTIES)
    val hasMovedCamera = viewModel.hasMovedCameraToTrail.collectAsStateWithLifecycle().value
    val selectedTrailFeatures = selectedTrail?.location?.geometries?.features

    val isRecording = recordingState.isRecording
    val allMarkers = recordingState.markers
    val allRoutePoints = recordingState.routePoints

    val cityCodeToNameMap = remember(cities) {
        cities.associate { it.code to (it.name) }
    }

    val cityName = remember(selectedTrail?.id) { ->
        selectedTrail?.cityCode?.let { cityCode ->
            cityCodeToNameMap[cityCode.toInt()] ?: ""
        } ?: ""
    }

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
                //backgroundColor(backgroundColorArgb)
                mapColorScheme(MapColorScheme.FOLLOW_SYSTEM)
                //mapId(cloudMapId)
            }
        }
    }

    // For each trail's feature, create a list of LatLng objects for Polylines.
    val featuresLatLng: List<List<LatLng>> =
        remember(selectedTrail?.id) {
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
    val routeLatLng: List<LatLng> = remember(allRoutePoints.size) {
        allRoutePoints.map {
            LatLng(it.latitude, it.longitude)
        }
    }

    // Take the first LatLng from features and moves the camera.
    // hasMovedCameraToTrail prevents launching on recompose.
    LaunchedEffect(featuresLatLng, hasMovedCamera) {
        if (!hasMovedCamera) {
            featuresLatLng.firstOrNull()?.firstOrNull()?.let { firstCoordinate ->
                viewModel.setCameraPosition(firstCoordinate)
            }
        }
    }

    // Padding calculations move Google Maps' buttons dynamically depending which elements are visible
    val topPadding = with(LocalDensity.current) {
        val searchBarHeightDp = searchBarHeight.toDp().plus(24.dp)
        val safePadding = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

        remember(searchBarHeightDp, !isRecording) {
            if (!isRecording) {
                safePadding + searchBarHeightDp + 8.dp // 8.dp margin
            } else {
                safePadding
            }
        }
    }

    val bottomPadding = with(LocalDensity.current) {
        remember(swipeMenuOffset, isRecording) {
            if (isRecording) {
                SwipeMenuHandleHeight + swipeMenuOffset.toDp() // convert pixels to dp
            } else {
                0.dp
            }
        }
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
        contentPadding = PaddingValues(
            // Both `start` and `end` fix padding for buttons on landscape mode.
            // Hardcoded LayoutDirection.Ltr (Ltr vs Rtl; English vs Arabic) is not recommended for production but good enough for this project.
            start = WindowInsets.safeDrawing.asPaddingValues()
                .calculateStartPadding(LayoutDirection.Ltr),
            top = topPadding,
            end = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LayoutDirection.Ltr),
            bottom = bottomPadding
        )
    ) {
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

//        // Take the first LatLng from features and set the marker
//        featuresLatLng.firstOrNull()?.firstOrNull()?.let { markerPosition ->
//            val address = selectedTrail?.location?.address ?: "Unknown address"
//            val routeLength = selectedTrail?.properties?.routeLength
//            val snippet = if (routeLength != null && routeLength > 0) {
//                "$address – $routeLength km"
//            } else {
//                address
//            }
//            Marker(
//                state = MarkerState(position = markerPosition),
//                title = selectedTrail?.name,
//                snippet = snippet
//            )
//        }

        // Take the first LatLng from features and set the marker
        featuresLatLng.firstOrNull()?.firstOrNull()?.let { markerPosition ->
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
                state = MarkerState(position = markerPosition),
                title = selectedTrail?.name,
                snippet = snippet
            )
        }

        // NAUHOITUKSEN AIKAISET PIIRROKSET: ================================
        allMarkers.forEach { marker ->
            Marker(
                //TODO: Katso tarviiko erroria hoitaa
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