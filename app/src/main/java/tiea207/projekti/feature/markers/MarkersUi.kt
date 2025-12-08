package tiea207.projekti.feature.markers

import android.content.Context
import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tiea207.projekti.ui.state.RecordingState
import tiea207.projekti.ui.viewmodel.RecordViewModel


/*
 * Kaikki radat, tässä vain testinä jotta tallennusta saa testattua.
 * TODO: Laita oikea tallennuspaikka sitten kun selvää minkä alle ja missä muodossa. Tämä vain VÄLIAIKAINEN
 * TODO: Update Documentation
 */
@Composable
fun RecordingControl(modifier: Modifier, viewModel: RecordViewModel) {

    val context = LocalContext.current
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()

    val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = viewModel::onPermissionResult // The ViewModel handles the result
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomStart
    ) {
        if (!recordingState.isRecording) {
            Button(
                onClick = {
                    // (Double)check if we have all necessary permissions
                    if (permissionState.hasLocationPermission && permissionState.hasNotificationPermission) {
                        // Permissions granted: Start recording
                        Log.d(
                            "RecordingControl",
                            "Starting recording state."
                        )
                        startRecording(viewModel, context)
                    } else {
                        // Permissions not granted: request the missing permissions
                        Log.d("RecordingControl", "Permissions missing. Launching request.")
                        val missingPermissions = viewModel.getMissingPermissions()
                        permissionLauncher.launch(missingPermissions)
                    }
                },
                Modifier.padding(
                    bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                )
            ) { Text("Aloita tallennus") }
        }
    }
}

@Composable
fun MarkerControl(
    modifier: Modifier,
    viewModel: RecordViewModel,
    recordingState: RecordingState
) {

    val context = LocalContext.current

    // From the refactored recording logic and state
    val allMarkers = recordingState.markers
    val routePoints = recordingState.routePoints
    val totalDistance = recordingState.totalDistance

//    var messageTest by remember { mutableStateOf("No location yet") } // TODO: POISTA
//    val allRoutes by viewModel.allRoutes.collectAsStateWithLifecycle(initialValue = emptyList()) // TODO: POISTA

    // JOS MITÄÄN EI LISÄTÄ, SILLOIN SIJAINTIA EI OLE SAATAVILLA. VIRHE SIELTÄ
    var selectedMarker by remember { mutableStateOf<Marker?>(null) }
    // ^^ Tallentaa markkerin tuohon kun on 1, muuten tyhjä. Käytetään muokkaukseen/poistoon

    var addMarkerPopUp by remember { mutableStateOf(false) }
    var viewMarkerListPopUp by remember { mutableStateOf(false) }
    var viewMarker by remember { mutableStateOf(false) }
    var addRoutePopUp by remember { mutableStateOf(false) }
    var showFinishedRoute by remember { mutableStateOf(false) }
    var recordingFinished by remember { mutableStateOf(viewModel.wasSaveCompleted()) }
    println("Recording: $recordingFinished")

    /**
     * Tämä polku jo talennettu, mutta näkymä suljettu väärään aikaan.
     * Pakotetaan sulku nyt ja palataan takaisin alkunäkymään.
     * Ei jatketa jo valmiin polun tallentamista.
     */
    if (recordingFinished) {
        stopRecording(viewModel, context)
    }

    // Main buttons after recording has started.
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (!showFinishedRoute) {
            Button( // Lisää markkerin
                onClick = {
                    addMarkerPopUp = true
                }
            ) { Text("Lisää merkki") }

            Button( // Avaa listauksen lisätyistä markkereista
                onClick = {
                    viewMarkerListPopUp = true
                }
            ) { Text("Näytä merkit") }

            Button( // Lopettaa tallentamisen
                onClick = {
                    viewModel.pauseRecording()
                    addRoutePopUp = true
                }
            ) { Text("Lopeta tallennus") }
        } else {
            Button(
                onClick = {
                    stopRecording(viewModel, context)
                }
            ) { Text("Sulje katselu") }
        }
    }

    // Avaa popupin lisäämistä varten ja lisää markkerin listaan
    if (addMarkerPopUp) {
        Dialog(
            onDismissRequest = {
                // Same as pressing cancel button
                addMarkerPopUp = false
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
            var requiredFieldColor by remember { mutableStateOf(Transparent)}
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Text(
                        text = "Lisää merkki",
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
                            requiredFieldColor = if (markerName.trim().isEmpty()) {
                                Red
                            } else Transparent
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Nimi: *") },
                        modifier = Modifier.padding(8.dp), //TODO: Kts. verticalScroll
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = requiredFieldColor
                            /*
                                focusedContainerColor = Color.DarkGray, //kun valittu
                                unfocusedContainerColor = Color.DarkGray, //kun ei valittu
                                focusedTextColor = Color.Red, //TEKSTON VÄRI KUN AKTIIVINEN
                                unfocusedTextColor = Color.Blue //TEKSTIN VÄRI KUN EI AKTIIVINEN
                            */
                        )
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Kuvaus: ") },
                        modifier = Modifier.padding(8.dp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Transparent
                        )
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
                            }
                        ) { Text("Peruuta", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Hyväksymisnappi
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (markerName.trim().isEmpty()) {
                                    requiredFieldColor = Red
                                    Toast.makeText(
                                        context,
                                        "Nimi ei voi olla tyhjä",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    val newMarker = createMarkerAtCurrentLocation(
                                        markerName.trim(),
                                        markerDesc.trim()
                                    )
                                    if (newMarker != null) {
                                        viewModel.addMarker(newMarker)
                                        addMarkerPopUp = false
                                    } else {
                                        // TODO: Optionally show a Toast to the user that location is not available
                                    }
                                }
                            }
                        ) { Text("Lisää", maxLines = 1) }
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
                        Text("Ei merkkejä")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        // Sulkee näkymän
                        onClick = {
                            viewMarkerListPopUp = false
                        },
                    ) { Text("Sulje") }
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
            var requiredFieldColor by remember { mutableStateOf(Transparent)}
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) { //TODO: Älä käytä samaa koodia, voisiko yhdistää "add marker" kanssa
                item {
                    Text(
                        text = "Muokkaa merkkiä",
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
                            requiredFieldColor = if (markerName.trim().isEmpty()) {
                                Red
                            } else Transparent
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Nimi: *") },
                        modifier = Modifier.padding(8.dp), //TODO: Kts. verticalScroll
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = requiredFieldColor
                        )
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Kuvaus: ") },
                        modifier = Modifier.padding(8.dp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Transparent
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Button( // Peruutusnappi
                            modifier = Modifier.weight(0.5f),
                            onClick = {
                                viewMarker = false
                                viewMarkerListPopUp = true
                                selectedMarker = null
                            }
                        ) { Text("Peruuta", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Editoinnin hyväksyminen
                            modifier = Modifier.weight(0.5f),
                            onClick = {
                                if (markerName.trim().isEmpty()) {
                                    requiredFieldColor = Red
                                    Toast.makeText(
                                        context,
                                        "Nimi ei voi olla tyhjä",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    selectedMarker!!.name = markerName
                                    selectedMarker!!.description = markerDesc
                                    viewMarker = false
                                    viewMarkerListPopUp = true
                                    selectedMarker = null
                                }
                            }
                        ) { Text("Tallenna", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Poistaa kyseisen alkion kokonaan
                            modifier = Modifier.weight(0.33f),
                            onClick = {
                                //allMarkers.remove(selectedMarker)
                                selectedMarker?.let { viewModel.removeMarker(it) }
                                selectedMarker = null
                                viewMarker = false
                                viewMarkerListPopUp = true
                            }
                        ) { Icon(Icons.Default.Delete, contentDescription = "Poista merkki") }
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
                viewModel.resumeRecording()
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,  // Can't be closed accidentally
                dismissOnBackPress = true       // Closable with system back navigation
            )
        ) {
            var routeName by remember { mutableStateOf("") }
            var routeDesc by remember { mutableStateOf("") }
            var requiredFieldColor by remember { mutableStateOf(Transparent)}
            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Text(
                        text = "Lisää reitti",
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
                            requiredFieldColor = if (routeName.trim().isEmpty()) {
                                Red
                            } else Transparent
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Nimi: *") },
                        modifier = Modifier.padding(8.dp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = requiredFieldColor
                        )
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = routeDesc,
                        onValueChange = {
                            routeDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Kuvaus: ") },
                        modifier = Modifier.padding(8.dp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Transparent
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button( // Cancel button, resumes recording
                            modifier = Modifier.weight(0.5f),
                            onClick = {
                                addRoutePopUp = false
                                viewModel.resumeRecording()
                            }
                        ) { Text("Jatka", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Hyväksymisnappi
                            modifier = Modifier.weight(0.5f),
                            onClick = {
                                if (routeName.trim().isEmpty()) {
                                    requiredFieldColor = Red
                                    Toast.makeText(
                                        context,
                                        "Nimi ei voi olla tyhjä",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    val route = createRoute(
                                        name = routeName.trim(),
                                        description = routeDesc.trim(),
                                        distance = totalDistance.toDouble(),
                                        coordinates = routePoints,
                                        markers = allMarkers
                                    )
                                    viewModel.addRoute(route)
                                    //stopRecording(viewModel, context)
                                    showFinishedRoute = true
                                    addRoutePopUp = false
                                    viewModel.markSaveAsCompleted()
                                }
                            }
                        ) { Text("Tallenna", maxLines = 1) }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button( // Stops recording and doesn't save the route.
                            modifier = Modifier.weight(0.33f),
                            onClick = {
                                stopRecording(viewModel, context, saveRoute = false)
                            }
                        ) { Icon(Icons.Default.Delete, contentDescription = "Poista tallennus") }
                    }
                }
            }
        }
    }
//        // Debugging print
//        Text( //TODO: POISTA
//            text = "saved routes: ${allRoutes.size}\n\n$messageTest\ndistance: $totalDistance",
//            modifier = Modifier.padding(
//                bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 200.dp
//            )
//        )
}

/**
 * A helper function for start recording logic.
 * @param viewModel The ViewModel instance.
 * @param context The application context.
 */
private fun startRecording(viewModel: RecordViewModel, context: Context) {
    //LocationUpdateService.startService(context) // Start background location service
    viewModel.startRouteRecording()
}

/**
 * A helper function for stop recording logic.
 * @param viewModel The ViewModel instance.
 * @param context The application context.
 * @param saveRoute Flag indicating if the route should be saved, defaults to true.
 */
private fun stopRecording(viewModel: RecordViewModel, context: Context, saveRoute: Boolean = true) {
    //LocationUpdateService.stopService(context) // Stop background location service
    viewModel.stopRouteRecording()
    if (!saveRoute) {
        viewModel.resetRecordingState()
    }
}