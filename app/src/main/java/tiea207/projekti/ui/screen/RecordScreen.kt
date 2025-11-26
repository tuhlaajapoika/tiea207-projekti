package tiea207.projekti.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
import tiea207.projekti.feature.markers.BaseControl
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.navigation.searchbar.SearchBarCompose
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.ui.components.SearchBarCompose
import tiea207.projekti.ui.viewmodel.RecordViewModel
import tiea207.projekti.ui.viewmodel.ViewModelFactory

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
    val isRecordingRoute by viewModel.showAddingRoute.collectAsStateWithLifecycle(initialValue = false)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var hasPermissions by rememberSaveable {
        mutableStateOf(
            // Check initial permission status
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            // Check if ALL permissions were granted in the dialog
            hasPermissions = permissions.values.all { it }
        }
    )

    // A LaunchedEffect that triggers when `hasPermissions` becomes true
    LaunchedEffect(hasPermissions) {
        if (hasPermissions) {
            // Tell the ViewModel that permissions are granted so that the location layer gets enabled.
            viewModel.onPermissionsGranted()
        }
    }

    // Gets the initial location once and not on every recompose.
    LaunchedEffect(Unit) {
        viewModel.getInitialLocation()
    }

    // Build UI based on the `hasPermissions` state
    Box(modifier = modifier) {
        if (hasPermissions) {
            // PERMISSIONS GRANTED
            GoogleMapView(
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel,
                selectedTrail = selectedTrail,
                focusManager = focusManager
            )

            // Markers
            BaseControl(Modifier, context, viewModel)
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
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }) {
                        Text("Request Permissions")
                    }
                }
            }
        }
        if (!isRecordingRoute) {
            SearchBarCompose(
                query = searchQuery,
                cities = cities,
                filteredResults = filteredTrails,
                hasMovedCamera = hasMovedCamera,
                revertCamera = viewModel::revertCameraPosition,
                onQueryChanged = viewModel::onSearchQueryChanged, // Pass the ViewModel's function directly
                onTrailSelected = viewModel::onTrailSelected,
                placeholder = "Hae reittiä..."
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                            .plus(8.dp),
                        bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
                    )
            ) {
                SearchBarCompose(
                    query = searchQuery,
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
}

/**
 * Composable that displays Google Maps in UI
 */
@Composable
private fun GoogleMapView(
    modifier: Modifier = Modifier,
    viewModel: RecordViewModel,
    selectedTrail: Trail?,
    focusManager: FocusManager
) {
    val cameraPositionState = viewModel.cameraPositionState
    val mapUiSettings by viewModel.mapUiSettings.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_UI_SETTINGS)
    val mapProperties by viewModel.mapProperties.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_PROPERTIES)
    val hasMovedCamera = viewModel.hasMovedCameraToTrail.collectAsStateWithLifecycle().value
    val selectedTrailFeatures = selectedTrail?.location?.geometries?.features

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

    // Take the first LatLng from features and moves the camera.
    // hasMovedCameraToTrail prevents launching on recompose.
    LaunchedEffect(featuresLatLng, hasMovedCamera) {
        if (!hasMovedCamera) {
            featuresLatLng.firstOrNull()?.firstOrNull()?.let { firstCoordinate ->
                viewModel.setCameraPosition(firstCoordinate, 14f)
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
            top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                    + 100.dp, // moves buttons from the top closer to the bottom
            end = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LayoutDirection.Ltr),
            // bottom, not needed because of WindowInsets
        )
    ) {
        // Build Polyline segments from all the trail's features and their coordinates
        if (featuresLatLng.isNotEmpty()) {
            featuresLatLng.forEach { coordinates ->
                if (coordinates.size >= 2) {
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
            val address = selectedTrail?.location?.address ?: "Unknown address"
            val routeLength = selectedTrail?.properties?.routeLength
            val snippet = if (routeLength != null && routeLength > 0) {
                "$address – $routeLength km"
            } else {
                address
            }
            Marker(
                state = MarkerState(position = markerPosition),
                title = selectedTrail?.name,
                snippet = snippet
            )
        }
    }
}