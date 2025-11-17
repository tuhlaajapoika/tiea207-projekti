package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.Location.distanceBetween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import tiea207.projekti.ui.viewmodel.RecordViewModel
import java.util.Locale

//class Markers {

//    private var locationClient: FusedLocationProviderClient? = null
//    private var contextReal: Context? = null

//============================================================================== Compose elementit
@Composable
fun BaseControl(modifier: Modifier, context: Context, viewModel: RecordViewModel) {
    //val locationClient = viewModel.getLocationClient()

    val showMarkers by viewModel.showAddingRoute.collectAsStateWithLifecycle(initialValue = false)

    Box(
        modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.BottomStart
    ) {
        if (!showMarkers) {
            Button(
                onClick = {
                    viewModel.empty() //tyhjentää vanhat tallennukset pois, aloittaa uuden tallennuksen puhtaalta pöydältä
                    viewModel.toggleShowAddMarkers() // muuttuu -> true
                },
                Modifier.padding(
                    bottom = WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
                )
            ) { Text("Start recording") }
        } else {
            MarkerControl(
                Modifier.padding(
                    bottom = WindowInsets.safeContent.asPaddingValues().calculateBottomPadding()
                ),
                context,
                viewModel,
                stopRecording = {
                    viewModel.toggleShowAddMarkers() // muuttuu -> false
                }
            )
        }
    }
}

@Composable
fun MarkerControl(
    modifier: Modifier,
    context: Context,
    viewModel: RecordViewModel,
    stopRecording: () -> Unit
) {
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

    var totalDistance by remember { mutableDoubleStateOf(0.0) }
    var timeSpent by remember { mutableIntStateOf(0) }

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

    /**
     * TODO: Voisiko tämän siistiä tai yhdistää markkerien lisäämisen/muokkaamisen kanssa
     * Sillä nyt menee aika paljon samaa molemmissa. Eroavat reknteeltaan mutta silti
     */
    if (addRoutePopUp) {
        Dialog(onDismissRequest = {} /* onDismissRequest = {addRoutePopUp = false}*/) { // Ei voi sulkea vahingossa
            var routeName by remember { mutableStateOf("") }
            var routeDesc by remember { mutableStateOf("") }

            LazyColumn(Modifier.background(MaterialTheme.colorScheme.background)) {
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

                    Row {
                        Button( // Peruutusnappi
                            onClick = {
                                addRoutePopUp = false
                                pauseRecording = false
                            }
                        ) { Text("Cancel") }

                        Button( // Hyväksymisnappi
                            onClick = {
                                if (routeName.trim() != "") {
                                    addRoute(
                                        routeName.trim(),
                                        routeDesc.trim(),
                                        totalDistance,
                                        allRoutePoints,
                                        allMarkers
                                    )
                                    stopRecording() // Lopettaa tallentamisen ja palautuu kokonaan alkuperäiseen näkymään
                                }
                            }
                        ) { Text("Add") }
                    }
                }
            }
        }
    }

    /**
     * Avaa popupin lisäämistä varten ja lisää markkerin listaan
     */
    if (addMarkerPopUp) {
        Dialog(onDismissRequest = {} /* onDismissRequest = {addMarkerPopUp = false}*/) { // Ei voi sulkea vahingossa
            var markerName by remember { mutableStateOf("") }
            var markerDesc by remember { mutableStateOf("") }

            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background)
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

                    Row {
                        Button( // Peruutusnappi
                            onClick = {
                                addMarkerPopUp = false
                                pauseRecording = false
                            }
                        ) { Text("Cancel") }

                        Button( // Hyväksymisnappi
                            onClick = {
                                if (markerName.trim() != "") {
                                    addMarker(
                                        context,
                                        viewModel,
                                        markerName.trim(),
                                        markerDesc.trim()
                                    ) { result ->
                                        //allMarkers.add(result)
                                        viewModel.addMarker(result)
                                    }
                                    addMarkerText(
                                        context,
                                        viewModel,
                                        markerName.trim(),
                                        markerDesc.trim()
                                    ) { result ->
                                        messageTest = result
                                    } //TODO: POISTA
                                    addMarkerPopUp = false
                                    pauseRecording = false
                                }
                            }
                        ) { Text("Add") }
                    }
                }
            }
        }
    }

    /**
     * Tarkastellaan vain yhtä markkeria, eli avataan jo olemassa oleva markkeri halutuilla tiedoilla
     */
    if (viewMarker) {
        Dialog(onDismissRequest = {}) {
            var markerName by remember { mutableStateOf(selectedMarker!!.name) }
            var markerDesc by remember { mutableStateOf(selectedMarker!!.description) }

            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background)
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

                    Row {
                        Button( // Peruutusnappi
                            onClick = {
                                viewMarker = false
                                viewMarkerListPopUp = true
                                selectedMarker = null
                            }
                        ) { Text("Cancel") }

                        Button( // Editoinnin hyväksyminen
                            onClick = {
                                if (markerName.trim() != "") {
                                    selectedMarker!!.name = markerName
                                    selectedMarker!!.description = markerDesc
                                    viewMarker = false
                                    viewMarkerListPopUp = true
                                    selectedMarker = null
                                }
                            }
                        ) { Text("Save changes") }

                        Button( // Poistaa kyseisen alkion kokonaan
                            onClick = {
                                //allMarkers.remove(selectedMarker)
                                selectedMarker?.let { viewModel.removeMarker(it) }
                                selectedMarker = null
                                viewMarker = false
                                viewMarkerListPopUp = true
                            }
                        ) { Text("Delete") }
                    }
                }
            }
        }
    }

    /**
     * Avaa markkerilistan
     */
    if (viewMarkerListPopUp) {
        Dialog(onDismissRequest = {} /* onDismissRequest = {addMarkerPopUp = false}*/) {

            LazyColumn(
                Modifier.background(MaterialTheme.colorScheme.background)
                //.heightIn(max = 400.dp)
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
                                .padding(1.dp)
                                .border(width = 1.dp, Color(255, 0, 0, 255))
                                .padding(3.dp)
                        )
                    }
                    if (allMarkers.isEmpty()) {
                        Text("No added markers")
                    }
                    Button( // Sulkee näkymän
                        onClick = {
                            viewMarkerListPopUp = false
                            pauseRecording = false
                        }
                    ) { Text("Close") }
                }
            }
        }
    }

    Text( //TODO: POISTA
        text = "$messageTest, distance: $totalDistance",
        modifier = Modifier.padding(
            bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 200.dp
        )
    )

    // TOIMIVA LOOPPERI, VAIHDA. Toimii kun appi aktiivinen, ei kuitenkaan voi hakea näin kun taustalla

    LaunchedEffect(pauseRecording) {
        if (!pauseRecording) {
            while (isActive) {
                println("Adding new point to list, size before: " + allRoutePoints.size)
                addPointOnTrack(context, viewModel) { result ->
                    //allRoutePoints.add(result)
                    viewModel.addPoint(result)
                    if (allRoutePoints.size > 1) {
                        val previousPoint = allRoutePoints[allRoutePoints.size - 1]
                        val distance = FloatArray(1)
                        distanceBetween(
                            previousPoint.lat, previousPoint.lon,
                            result.lat, result.lon, distance
                        )
                        totalDistance += distance[0]
                        println("distance: $totalDistance") //TODO: POISTA KUN OK
                    }
                }
                delay(10_000) // 10 sekunnin viive
            }
        } else { //TODO: MAHDOLLINEN POISTO
            println(
                "Recording on pause, not adding new data points while on another screen \n" +
                        "Adds the current point automatically when recording paused"
            )
            addPointOnTrack(context, viewModel) { result ->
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
            println("new point coordinates: $point")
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
            timeSpent += 1
            val hours = timeSpent / 3600
            val minutes = (timeSpent % 3600) / 60
            val seconds = timeSpent % 60
            println(String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds))
            delay(1_000) // 1 sekuntti
        }
    }
}

//============================================================ Kotlin elementit
//============ Itse polut ja niiden tallentamisensa
data class Route(
    var name: String, //nimi
    var description: String, //kuvaus
    var length: Double, //pituus kilometreissä tai metreissä
    //var time: Double, //reitillä käytetty aika, EI TARVITA
    var coordinates: List<Coordinate>, //kaikki tallennetut koordinaatit, ei voi muokata
    var markers: List<Marker> //kaikki lisätyt markkerit, voidaan muokata
)

/**
 * Kaikki radat, tässä vain testinä jotta tallennusta saa testattua.
 * TODO: Laita oikea tallennuspaikka sitten kun selvää minkä alle ja missä muodossa. Tämä vain VÄLIAIKAINEN
 */
var allRoutes = mutableListOf<Route>()

/**
 * Lisää uuden radan kaikkiin ratoihin
 * TODO: Laita oikea paikka jonne tallennetaan ja oikea muoto kun tuo selvää
 */
fun addRoute(
    name: String,
    description: String,
    length: Double,
    coordinates: List<Coordinate>,
    markers: List<Marker>
) {
    val route = Route(name, description, length, coordinates, markers)
    println("Current size: " + allRoutes.size)
    allRoutes.add(route)
}

//============ Koordinaatit ja polun tallennus

/**
 * Perus koordinaattielementti koordinaattien tallessa pitämiseen
 */
data class Coordinate(
    var lat: Double,
    var lon: Double
)

/**
 * Lisää polulle uuden koordinaatin
 */
fun addPointOnTrack(context: Context, viewModel: RecordViewModel, onResult: (Coordinate) -> Unit) {
    // TODO: perm checks are done in RecordScreen
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        println("No location")
        return
    }

    val locationClient = viewModel.getLocationClient()

    // Tai .getCurrentLocation(), katso miten toimii TODO
    locationClient.lastLocation.addOnSuccessListener { location: Location? ->

        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val newPoint = Coordinate(currentLat, currentLon)

            println("Point added")
            onResult(newPoint)
        } else {
            println("Location null, no point added in the loop")
        }
    }
    return
}

//============ Markkerit

/**
 * Perusluokka jolla hoidetaan markkerien ylläpito ja luonti
 */
data class Marker(
    var lat: Double,
    var lon: Double,
    var name: String,
    var description: String
)

/**
 * Lisätään uusi markkeri luodun luokan avulla
 * Palauttaa datan takaisin synkronisesti napille, jotta oikea
 * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
 * saa sen haettua
 */
fun addMarker(
    context: Context,
    viewModel: RecordViewModel,
    markerName: String,
    markerDesc: String,
    onResult: (Marker) -> Unit
) {
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        println("No location")
        return
    }

    val locationClient = viewModel.getLocationClient()

    // Tai .getCurrentLocation(), katso miten toimii TODO
    locationClient.lastLocation.addOnSuccessListener { location: Location? ->

        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val name = markerName // Ota vastaan user input, pakollinen
            val desc = markerDesc // Ota vastaan user input, ei pakollinen
            val newMarker = Marker(currentLat, currentLon, name, desc)

            //TODO: Lisää markker karttaan kun kartta toiminnassa

            println("Marker added")
            onResult(newMarker)

        } else {
            println("Location null, not fetched")
        }
    }
    return
}

/**
 * Lisätään uusi markkeri luodun luokan avulla, VANHA, PALAUTTAA TEKSTIN.
 * TODO: POISTA HETI KUN POISTETAAN TEKSTI-ILMOITUS LISÄYKSISTÄ (Eli se debug apu teksti)
 * Palauttaa datan takaisin synkronisesti napille, jotta oikea
 * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
 * saa sen haettua
 */
fun addMarkerText(
    context: Context,
    viewModel: RecordViewModel,
    markerName: String,
    markerDesc: String,
    onResult: (String) -> Unit
) {
    //var returnLocation = "Returned too early"
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        onResult("Location permission not granted!")
        return
    }

    val locationClient = viewModel.getLocationClient()

    // Tai .getCurrentLocation(), katso miten toimii TODO
    locationClient.lastLocation.addOnSuccessListener { location: Location? ->

        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val name = markerName // Ota vastaan user input, pakollinen
            val desc = markerDesc // Ota vastaan user input, ei pakollinen

            onResult("Lat: $currentLat\nLon: $currentLon\nMarker name: $name")

        } else {
            onResult("Location null, nothing added")
        }
    }
    return
}
//}