package tiea207.projekti.feature.markers

import android.content.Context
import android.location.Location.distanceBetween
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plcoding.composeswipetoreveal.SwipeablePopUp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import tiea207.projekti.services.location.LocationUpdateService
import tiea207.projekti.ui.viewmodel.RecordViewModel
import java.util.Locale

/*
 * Kaikki radat, tässä vain testinä jotta tallennusta saa testattua.
 * TODO: Laita oikea tallennuspaikka sitten kun selvää minkä alle ja missä muodossa. Tämä vain VÄLIAIKAINEN
 */

//var allRoutes = mutableListOf<Route>() // Used by RouteActions.addRoute()

//============================================================================== Compose elementit
@Composable
fun BaseControl(modifier: Modifier, viewModel: RecordViewModel) {

    val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
    val showMarkers by viewModel.showAddingRoute.collectAsStateWithLifecycle(initialValue = false)
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = viewModel::onPermissionResult // The ViewModel handles the result
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeContent),
        contentAlignment = Alignment.BottomStart
    ) {
        if (!showMarkers) {
            Button(
                onClick = {
                    // (Double)check if we have all necessary permissions
                    if (permissionState.hasLocationPermission && permissionState.hasNotificationPermission) {
                        // Permissions granted: Start recording
                        Log.d(
                            "MARKERS_BASE_CONTROL",
                            "Permissions already granted. Starting recording."
                        )
                        startRecording(viewModel, context)
                    } else {
                        // Permissions not granted: request the missing permissions
                        Log.d("MARKERS_BASE_CONTROL", "Permissions missing. Launching request.")
                        val missingPermissions = viewModel.getMissingPermissions()
                        permissionLauncher.launch(missingPermissions)
                    }
                },
                Modifier.padding(
                    bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                )
            ) { Text("Aloita tallennus") }
        } else {
            MarkerControl(
                Modifier.padding(
                    bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                ),
                viewModel,
                stopRecording = { stopRecording(viewModel, context) }
            )
        }
    }
}

/**
 * A helper function for start recording logic.
 * @param viewModel The ViewModel instance.
 * @param context The application context.
 */
private fun startRecording(viewModel: RecordViewModel, context: Context) {
    viewModel.emptyMarkers() //tyhjentää vanhat tallennukset pois, aloittaa uuden tallennuksen puhtaalta pöydältä
    viewModel.toggleShowAddMarkers() // muuttuu -> true
    LocationUpdateService.startService(context) // Start background location service
}

/**
 * A helper function for stop recording logic.
 * @param viewModel The ViewModel instance.
 * @param context The application context.
 */
private fun stopRecording(viewModel: RecordViewModel, context: Context) {
    viewModel.toggleShowAddMarkers() // muuttuu -> false
    LocationUpdateService.stopService(context) // Stop background location service
}

@Composable
fun MarkerControl(
    modifier: Modifier,
    viewModel: RecordViewModel,
    stopRecording: () -> Unit
) {
    val allRoutes by viewModel.allRoutes.collectAsStateWithLifecycle(initialValue = emptyList())
    var messageTest by remember { mutableStateOf("No location yet") } // TODO: POISTA

    val allRoutePoints by viewModel.routePoints.collectAsStateWithLifecycle()
    // JOS MITÄÄN EI LISÄTÄ, SILLOIN SIJAINTIA EI OLE SAATAVILLA. VIRHE SIELTÄ
    val allMarkers by viewModel.allMarkers.collectAsStateWithLifecycle()
    var selectedMarker by remember { mutableStateOf<Marker?>(null) }
    // ^^ Tallentaa markkerin tuohon kun on 1, muuten tyhjä. Käytetään muokkaukseen/poistoon

    var addMarkerPopUp by remember { mutableStateOf(false) }
    var viewMarkerListPopUp by remember { mutableStateOf(false) }
    var viewMarker by remember { mutableStateOf(false) }
    var addRoutePopUp by remember { mutableStateOf(false) }
    var pauseRecording by remember { mutableStateOf(false) }

    //var totalDistance by remember { mutableDoubleStateOf(0.0) }
    //var timeSpent by remember { mutableIntStateOf(0) }
    val totalDistance by viewModel.totalDistance.collectAsStateWithLifecycle()
    val timeSpent by viewModel.timeSpent.collectAsStateWithLifecycle()

    // TOIMIVA LOOPPERI, VAIHDA. Toimii kun appi aktiivinen, ei kuitenkaan voi hakea näin kun taustalla

    LaunchedEffect(pauseRecording) {
        if (!pauseRecording) {
            while (isActive) {
                Log.d("MarkersUI", "Adding new point to list, size before: " + allRoutePoints.size)
                addPointOnTrack(locationFlow = viewModel.getLocationFlow()) { result ->
                    //allRoutePoints.add(result)
                    viewModel.addPoint(result)
                    if (allRoutePoints.size > 1) {
                        val previousPoint = allRoutePoints[allRoutePoints.size - 1]
                        val distance = FloatArray(1)
                        distanceBetween(
                            previousPoint.lat, previousPoint.lon,
                            result.lat, result.lon, distance
                        )
                        viewModel.updateDistance(distance[0])
                        println("distance: $totalDistance") //TODO: POISTA KUN OK
                    }
                }
                delay(10_000) // 10 sekunnin viive
            }
        } else { //TODO: MAHDOLLINEN POISTO
            Log.d(
                "MarkersUI",
                "Recording on pause, not adding new data points while on another screen."
                        + " Adds the current point automatically when recording paused."
            )
            addPointOnTrack(viewModel.getLocationFlow()) { result ->
                //allRoutePoints.add(result)
                viewModel.addPoint(result)
            }
        }
    }

    // UUSI LOOPPERI, EI TOIMI :D, väärä malli
    /*
    val client = viewModel.getLocationClient()
    val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return // Jos null, palaa takaisin
            val point = Coordinate(location.latitude, location.longitude)
            Log.d("MarkersUI", "new point coordinates: $point")
            viewModel.addPoint(point)
        }
    }

    fun start() {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        )
            client.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper())
    }

    fun stop() {
        client.removeLocationUpdates(callback)
    }

    LaunchedEffect(pauseRecording) {
        if (!pauseRecording) {
            start()
        } else {
            stop()
        }
    }
    */

    // AJASTIN =========================

    LaunchedEffect(true) {
        while (isActive) {
            viewModel.updateTime()
            val hours = timeSpent / 3600
            val minutes = (timeSpent % 3600) / 60
            val seconds = timeSpent % 60
            Log.d("MarkersUI", String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds))
            delay(1_000) // 1 sekuntti
        }
    }

    // Main buttons after recording has started.
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Bottom
    ) {
        Button( // Lisää markkerin
            onClick = {
                addMarkerPopUp = true
                pauseRecording = true
            }
        ) { Text("Add Marker") }

        Button( // Avaa listauksen lisätyistä markkereista
            onClick = {
                viewMarkerListPopUp = true
                pauseRecording = true
            }
        ) { Text("View Marker List") }

        Button( // Lopettaa tallentamisen
            onClick = {
                addRoutePopUp = true
                pauseRecording = true
            }
        ) { Text("Finish Recording") }
    }

    // Avaa popupin lisäämistä varten ja lisää markkerin listaan
    if (addMarkerPopUp) {
        Dialog(
            onDismissRequest = {
                // Same as pressing cancel button
                addMarkerPopUp = false
                pauseRecording = false
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,  // Can't be closed accidentally
                dismissOnBackPress = true       // Closable with system back navigation
                //usePlatformDefaultWidth = false, // Crucial for custom sizing and insets
                //decorFitsSystemWindows = false   // THE KEY: Let's your content handle insets
            )
        ) {
            var markerName by remember { mutableStateOf("") }
            var markerDesc by remember { mutableStateOf("") }
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Text(
                        text = "Add marker",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        //color = Color(158, 134, 232, 255)
                    )

                    TextField(
                        // Lisätään nimi
                        value = markerName,
                        onValueChange = {
                            markerName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(8.dp), //TODO: Kts. verticalScroll
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(8.dp),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button( // Peruutusnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                addMarkerPopUp = false
                                pauseRecording = false
                            }
                        ) { Text("Cancel", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Hyväksymisnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (markerName.trim() != "") {
                                    addMarker(
                                        markerName.trim(),
                                        markerDesc.trim()
                                    ) { result ->
                                        //allMarkers.add(result)
                                        viewModel.addMarker(result)
                                    }
                                    addMarkerText(
                                        markerName.trim(),
                                        markerDesc.trim()
                                    ) { result ->
                                        messageTest = result
                                    } //TODO: POISTA YLLÄ OLEVA MARKERTEXT ^^
                                    addMarkerPopUp = false
                                    pauseRecording = false
                                }
                            }
                        ) { Text("Add", maxLines = 1) }
                    }
                }
            }
        }
    }

    // Avaa markkerilistan
    if (viewMarkerListPopUp) {
        Dialog(
            onDismissRequest = {
                // Same as pressing close button
                viewMarkerListPopUp = false
                pauseRecording = false
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,  // Can't be closed accidentally
                dismissOnBackPress = true       // Closable with system back navigation
                //usePlatformDefaultWidth = false, // Crucial for custom sizing and insets
                //decorFitsSystemWindows = false   // THE KEY: Let's your content handle insets
            )
        ) {
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    for (marker in allMarkers) {
                        Text(
                            text = marker.name,
                            //color = Color(255, 255, 255),
                            modifier = Modifier
                                .clickable(onClick = {
                                    viewMarker = true
                                    viewMarkerListPopUp = false
                                    selectedMarker = marker // asetetaan valittu marker
                                })
                                .padding(8.dp)
                                .border(width = 1.dp, MaterialTheme.colorScheme.outline)
                                .padding(8.dp)
                        )
                    }
                    if (allMarkers.isEmpty()) {
                        Text("No added markers")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        // Sulkee näkymän
                        onClick = {
                            viewMarkerListPopUp = false
                            pauseRecording = false
                        },
                    ) { Text("Close") }
                }
            }
        }
    }

    // Tarkastellaan vain yhtä markkeria, eli avataan jo olemassa oleva markkeri halutuilla tiedoilla
    if (viewMarker) {
        Dialog(
            onDismissRequest = {
                // Same as pressing cancel button
//                viewMarker = false
//                viewMarkerListPopUp = true
//                selectedMarker = null
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,  // Can't be closed accidentally
                dismissOnBackPress = true       // Closable with system back navigation
            )
        ) {
            var markerName by remember { mutableStateOf(selectedMarker!!.name) }
            var markerDesc by remember { mutableStateOf(selectedMarker!!.description) }
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { //TODO: Älä käytä samaa koodia, voisiko yhdistää "add marker" kanssa
                item {
                    Text(
                        text = "Edit marker",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        //color = Color(158, 134, 232, 255)
                    )

                    TextField(
                        // Lisätään nimi
                        value = markerName,
                        onValueChange = {
                            markerName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(8.dp)
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button( // Peruutusnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewMarker = false
                                viewMarkerListPopUp = true
                                selectedMarker = null
                            }
                        ) { Text("Cancel", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Editoinnin hyväksyminen
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (markerName.trim() != "") {
                                    selectedMarker!!.name = markerName
                                    selectedMarker!!.description = markerDesc
                                    viewMarker = false
                                    viewMarkerListPopUp = true
                                    selectedMarker = null
                                }
                            }
                        ) { Text("Save", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Poistaa kyseisen alkion kokonaan
                            modifier = Modifier.weight(1f),
                            onClick = {
                                //allMarkers.remove(selectedMarker)
                                selectedMarker?.let { viewModel.removeMarker(it) }
                                selectedMarker = null
                                viewMarker = false
                                viewMarkerListPopUp = true
                            }
                        ) { Icon(Icons.Default.Delete, contentDescription = "Delete marker") }
                    }
                }
            }
        }
    }

    /*
     * TODO: Voisiko tämän siistiä tai yhdistää markkerien lisäämisen/muokkaamisen kanssa
     * Sillä nyt menee aika paljon samaa molemmissa. Eroavat reknteeltaan mutta silti
     */
    if (addRoutePopUp) {
        Dialog(
            onDismissRequest = {
                // Same as pressing cancel button
                addRoutePopUp = false
                pauseRecording = false
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,  // Can't be closed accidentally
                dismissOnBackPress = true       // Closable with system back navigation
            )
        ) {
            var routeName by remember { mutableStateOf("") }
            var routeDesc by remember { mutableStateOf("") }
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Text(
                        text = "Add route",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        //color = Color(158, 134, 232, 255)
                    )

                    TextField(
                        // Lisätään nimi
                        value = routeName,
                        onValueChange = {
                            routeName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(8.dp)
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = routeDesc,
                        onValueChange = {
                            routeDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button( // Peruutusnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                addRoutePopUp = false
                                pauseRecording = false
                            }
                        ) { Text("Cancel", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Hyväksymisnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (routeName.trim() != "") {
                                    val route = createRoute(
                                        routeName.trim(),
                                        routeDesc.trim(),
                                        totalDistance,
                                        allRoutePoints,
                                        allMarkers
                                    )
                                    viewModel.addRoute(route)
                                    // Stops recording and returns to the pre-recording state
                                    // Calls MarkersUi's private helper function stopRecording(...)
                                    stopRecording()
                                }
                            }
                        ) { Text("Add", maxLines = 1) }
                    }
                }
            }
        }
    }

    // Debugging print
    Text( //TODO: POISTA
        text = "saved routes: ${allRoutes.size}\n\n$messageTest\ndistance: $totalDistance",
        modifier = Modifier.padding(
            bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 200.dp
        )
    )


    Column(
        modifier = Modifier
            .padding(top = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Text(text = "time: $timeSpent\ndistance: $totalDistance")
    }

    Column (
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        SwipeablePopUp(
            timeSpent,
            totalDistance,
            MaterialTheme.colorScheme.background
        )
    }
}
