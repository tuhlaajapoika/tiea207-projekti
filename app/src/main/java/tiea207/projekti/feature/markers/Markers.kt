package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

//class Markers {

//    private var locationClient: FusedLocationProviderClient? = null
//    private var contextReal: Context? = null

//============================================================================== Compose elementit
@Composable
fun BaseControl(context: Context, viewModel: RecordViewModel) {
    //val locationClient = viewModel.getLocationClient()

    val showMarkers =
        viewModel.showAddingRoute.collectAsStateWithLifecycle().value.markersToggled

    if (!showMarkers) {
        Button(
            onClick = {
                viewModel.changeMarkersState()
                //showMarkers = true
            },
            Modifier.padding(top = 700.dp)
        ) { Text("Start recording") }
    } else { //TAI if (showMarkers), mutta 'else' nätimpi
        MarkerControl(context,
            viewModel,
            stopRecording = {
                viewModel.changeMarkersState()
                //showMarkers = false
            }
        )
    }
}

@Composable
fun MarkerControl(context: Context, viewModel: RecordViewModel, stopRecording: () -> Unit ) {
    var messageTest by remember { mutableStateOf("No location yet") } // TODO: POISTA

    //val allRoutePoints = remember { mutableStateListOf<Coordinate>() }
    val allRoutePoints = viewModel.allRoutePoints

    var addMarkerPopUp by remember { mutableStateOf(false) }
    var viewMarkerListPopUp by remember { mutableStateOf(false) }
    var viewMarker by remember { mutableStateOf(false) }
    var addRoutePopUp by remember { mutableStateOf(false) }

    // JOS MITÄÄN EI LISÄTÄ, SILLOIN SIJAINTIA EI OLE SAATAVILLA. VIRHE SIELTÄ
    val allMarkers = remember { mutableStateListOf<Marker>() }
    var selectedMarker by remember { mutableStateOf<Marker?>(null) }
    // ^^ Tallentaa markkerin tuohon kun on 1, muuten tyhjä

    var pauseRecording by remember { mutableStateOf(false) }
    //val scheduler = Executors.newScheduledThreadPool(1) //TODO: POISTA

    Button( // Lisää markkerin
        onClick = {
            addMarkerPopUp = true
            pauseRecording = true},
        //scheduler.shutdown()}, TODO, POISTA
        Modifier.padding(top = 100.dp)
    ) { Text("Add Marker") }

    Button( // Avaa listauksen lisätyistä markkereista
        onClick = {
            viewMarkerListPopUp = true
            pauseRecording = true},
        //scheduler.shutdown()}, TODO, POISTA
        Modifier.padding(top = 500.dp)
    ) { Text("View Marker List") }

    Button( // Lopettaa tallentamisen
        onClick = {
            addRoutePopUp = true
            pauseRecording = true},
        //scheduler.shutdown()}, TODO, POISTA
        Modifier.padding(top = 700.dp)
    ) { Text("Finish Recording")}

    /**
     * TODO: Voisiko tämän siistiä tai yhdistää markkerien lisäämisen/muokkaamisen kanssa
     * Sillä nyt menee aika paljon samaa molemmissa. Eroavat reknteeltaan mutta silti
     */
    if (addRoutePopUp) {
        Dialog( onDismissRequest = {} /* onDismissRequest = {addRoutePopUp = false}*/){ // Ei voi sulkea vahingossa
            var routeName by remember { mutableStateOf("")}
            var routeDesc by remember { mutableStateOf("")}

            LazyColumn {
                item {
                    Text(
                        text = "Add route",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = Color(158, 134, 232, 255)
                    )

                    TextField( // Lisätään nimi
                        value = routeName,
                        onValueChange = {
                            routeName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(5.dp), //TODO: Kts. verticalScroll
                        //maxLines = 5
                    )

                    TextField( // Lisätään kuvaus
                        value = routeDesc,
                        onValueChange = {
                            routeDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(5.dp),
                        //maxLines = 30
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
        Dialog( onDismissRequest = {} /* onDismissRequest = {addMarkerPopUp = false}*/){ // Ei voi sulkea vahingossa
            var markerName by remember { mutableStateOf("")}
            var markerDesc by remember { mutableStateOf("")}

            LazyColumn {
                item {
                    Text(
                        text = "Add marker",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = Color(158, 134, 232, 255)
                    )

                    TextField(
                        // Lisätään nimi
                        value = markerName,
                        onValueChange = {
                            markerName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(5.dp), //TODO: Kts. verticalScroll
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(5.dp),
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
                                        allMarkers.add(result)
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
    if(viewMarker) {
        Dialog(onDismissRequest = {}) {
            var markerName by remember { mutableStateOf(selectedMarker!!.name) }
            var markerDesc by remember { mutableStateOf(selectedMarker!!.description) }

            LazyColumn { //TODO: Älä käytä samaa koodia, voisiko yhdistää "add marker" kanssa
                item {
                    Text(
                        text = "Edit marker",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = Color(158, 134, 232, 255)
                    )

                    TextField(
                        // Lisätään nimi
                        value = markerName,
                        onValueChange = {
                            markerName = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Name: ") },
                        modifier = Modifier.padding(5.dp), //TODO: Kts. verticalScroll
                    )

                    TextField(
                        // Lisätään kuvaus
                        value = markerDesc,
                        onValueChange = {
                            markerDesc = it
                        }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                        label = { Text("Description: ") },
                        modifier = Modifier.padding(5.dp),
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
                                allMarkers.remove(selectedMarker)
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

            LazyColumn {
                item {
                    for (marker in allMarkers) {
                        Text(
                            text = marker.name,
                            color = Color(255, 255, 255),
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
        text = messageTest,
        modifier = Modifier
            .padding(top = 300.dp)
        //.clickable(onClick = { viewMarkerListPopUp = true })
    )

    //======================= ALLA LÖYTYY TÄLLÄ HTEKELLÄ MENEVÄ LOOPPERI

    /* TODO: VANHA SCHEDULERILL, EI OK
    if(!pauseRecording){ //TODO: POISTA, ei schedulereitä composessa, rikkoo logiikan
        scheduler.scheduleWithFixedDelay({
            println("Adding new point to list, size before: " + allRoutePoints.size)
            addPointOnTrack(context) { result ->
                allRoutePoints.add(result)
            }
        }, 0, 10, TimeUnit.SECONDS)
    }
    else { // TODO: TÄMÄN VOI MAHD. POISTAA, RIIPPUU TARVITSEEKO TALLETTAA PISTETTÄ NÄKYMÄN VAIHTUESSA
           // sillä tallentaa tuon kun näkymä suletaan
        println("Recording on pause, not adding new data points while on another screen \n" +
                "Adds the current point automatically when recording paused")
        addPointOnTrack(context) { result ->
            allRoutePoints.add(result)
        }
    }
    */

    LaunchedEffect(pauseRecording) {
        if (!pauseRecording) {
            while (isActive) {
                println("Adding new point to list, size before: " + allRoutePoints.size)
                addPointOnTrack(context, viewModel) { result ->
                    allRoutePoints.add(result)
                }
                delay(10_000) // 10 sekunnin viive
            }
        } else { //TODO: MAHDOLLINEN POISTO
            println("Recording on pause, not adding new data points while on another screen \n" +
                        "Adds the current point automatically when recording paused")
            addPointOnTrack(context, viewModel) { result ->
                allRoutePoints.add(result)
            }
        }
    }
}

//============================================================ Kotlin elementit
//============ Itse polut ja niiden tallentamisensa
data class Route(
    var name: String, //nimi
    //var length: Double, //pituus kilometreissä tai metreissä
    //var time: Double, //reitillä käytetty aika
    var description: String, //kuvaus
    var coordinates: List<Coordinate>, //kaikki tallennetut koordinaatit, ei voi muokata
    var markers: MutableList<Marker> //kaikki lisätyt markkerit, voidaan muokata
)

/**
 * Kaikki radat, tässä vain testinä jotta tallennusta saa testattua.
 * TODO: Laita oikea tallennuspaikka sitten kun selvää minkä alle ja missä muodossa
 */
var allRoutes = mutableListOf<Route>()

/**
 * Lisää uuden radan kaikkiin ratoihin
 * TODO: Laita oikea paikka jonne tallennetaan ja oikea muoto kun tuo selvää
 */
fun addRoute (name: String, description: String, coordinates: List<Coordinate>, markers: MutableList<Marker>) {
    val route = Route(name, description, coordinates, markers)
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
     * Luodaan lista markkereista aina yhtä rataa kohden. Tämä
     * Ohjelmassa sinne sisään kun alotetaan nauhottaminen.
     * Sitten kun nauhoittaminen loppuu, markkerien lista tallennetaan
     * luodun radan yhteyteen yhtenä atribuuttina
     */
    var allMarkersOfTrack = mutableListOf<Marker>()

    /**
     * Lisätään uusi markkeri luodun luokan avulla
     * Palauttaa datan takaisin synkronisesti napille, jotta oikea
     * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
     * saa sen haettua
     */
    fun addMarker(context: Context, viewModel: RecordViewModel, markerName: String, markerDesc: String, onResult: (Marker) -> Unit) {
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
                allMarkersOfTrack.add(newMarker)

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
    fun addMarkerText(context: Context, viewModel: RecordViewModel, markerName: String, markerDesc: String, onResult: (String) -> Unit) {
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

                onResult("Lat: " + currentLat + "\nLon: " + currentLon + "\nMarkers added: " + allMarkersOfTrack.size
                            + "\nMarker name: " + name)

            } else {
                onResult("Location null, nothing added")
            }
        }
        return
    }
//}