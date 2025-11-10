package tiea207.projekti.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
    Box(modifier = modifier.fillMaxSize()) {
        if (hasPermissions) {
            // PERMISSIONS GRANTED
            GoogleMapView(
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel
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
    viewModel: RecordViewModel
) {
    val cameraPositionState = viewModel.cameraPositionState
    val mapUiSettings by viewModel.mapUiSettings.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_UI_SETTINGS)
    val mapProperties by viewModel.mapProperties.collectAsStateWithLifecycle(initialValue = RecordViewModel.INITIAL_MAP_PROPERTIES)

    // TODO: Test compatibility with other UI elements such as SearchBar.
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        uiSettings = mapUiSettings,
        properties = mapProperties, // contains the isMyLocationEnabled flag for the location layer
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
        // Move compass button away from status bar
        contentPadding = PaddingValues(
            //start = WindowInsets.safeContent.asPaddingValues().calculateStartPadding(), //  { layoutDirection = ... }
            top = WindowInsets.safeContent.asPaddingValues().calculateTopPadding(),
            //end = WindowInsets.safeContent.asPaddingValues().calculateEndPadding(), // { layoutDirection = ... }
            bottom = WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
        )
    )
}