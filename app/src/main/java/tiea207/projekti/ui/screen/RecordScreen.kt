package tiea207.projekti.ui.screen

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.GoogleMapOptions
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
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
    // ViewModelFactory needed to pass the locationClient from AppContainer
    viewModel: RecordViewModel = viewModel(
        factory = ViewModelFactory
    )
) {
    var selectedSite: SportSite? by remember { mutableStateOf(null) } // TODO: selectedSite ViewModeliin
    val context = LocalContext.current

    // TODO: Move to ViewModel? Runs everytime user navigates back to this screen.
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
            SearchBarCompose(
                modifier = Modifier,
                onPlaceSelected = { site -> // TODO: refaktorointi ViewModelia varten?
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
            // PERMISSIONS GRANTED
            GoogleMapView(
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel,
                selectedSite = selectedSite
            )
            SearchBarCompose(
                modifier = Modifier,
                onPlaceSelected = { site -> // TODO: refaktorointi ViewModelia varten?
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
        } else {
            // PERMISSIONS NOT GRANTED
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
}

/**
 * Composable that displays Google Maps in UI
 */
@Composable
private fun GoogleMapView(
    modifier: Modifier = Modifier,
    viewModel: RecordViewModel,
    selectedSite: SportSite?
) {
    val cameraPositionState = viewModel.cameraPositionState
    val mapUiSettings by viewModel.mapUiSettings.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_UI_SETTINGS)
    val mapProperties by viewModel.mapProperties.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_PROPERTIES)

    /*
     * Custom Cloud Map Styles - https://console.cloud.google.com/google/maps-apis/studio/styles
     * `cloudMapId` is for custom map styles.
     *
     * Using a map ID on Maps SDK for Android or Maps SDK for iOS triggers a map load that is charged against the Dynamic Maps SKU.
     * See Google Maps billing for more information: https://developers.google.com/maps/billing/gmp-billing
     */

    //val cloudMapId = stringResource(id = R.string.map_id_recreation)

    // Set background colour to prevent flashing on dark theme when rotating the device.
    val backgroundColorArgb = MaterialTheme.colorScheme.background.toArgb()
    val mapOptionsFactory = remember(backgroundColorArgb) {
        {
            GoogleMapOptions().apply {
                backgroundColor(backgroundColorArgb)
                //mapColorScheme(MapColorScheme.DARK)
                //mapId(cloudMapId)
                //compassEnabled(false)
            }
        }
    }

    // TODO: Either narrow down SearchBar or add top padding
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        uiSettings = mapUiSettings,
        properties = mapProperties, // contains the isMyLocationEnabled flag for the location layer
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
        googleMapOptionsFactory = mapOptionsFactory,
        contentPadding = PaddingValues(
            // Both `start` and `end` fix padding for buttons on landscape mode.
            // Hardcoded LayoutDirection.Ltr (Ltr vs Rtl; English vs Arabic) is not recommended for production but good enough for this project.
            start = WindowInsets.safeDrawing.asPaddingValues()
                .calculateStartPadding(LayoutDirection.Ltr),
            top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                    - WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
                    + 100.dp, // (safeDrawingTop - safeContentBottom + magic number); moves buttons from the top closer to the bottom
            end = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LayoutDirection.Ltr),
            // bottom, not needed because of WindowInsets
        )
    )     {
        selectedSite?.location?.geometries?.features?.firstOrNull()?.geometry?.coordinates?.let { coords -> // TODO: refaktorointi ViewModelia varten?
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