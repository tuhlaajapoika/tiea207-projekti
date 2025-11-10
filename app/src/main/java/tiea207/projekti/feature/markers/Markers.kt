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
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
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

//============================================================================== Compose elementit
@Composable
fun NewButton(context: Context) {
    var messageTest by remember { mutableStateOf("No location yet") }

    var addMarkerPopUp by remember { mutableStateOf(false) }
    var viewMarkerListPopUp by remember { mutableStateOf(false) }
    var viewMarker by remember { mutableStateOf(false) }

    val allMarkers = remember { mutableStateListOf<Marker>() }
    var selectedMarker by remember { mutableStateOf<Marker?>(null) }
    // ^^ Tallentaa markkerin tuohon kun on 1, muuten tyhjä

    Button(
        onClick = { addMarkerPopUp = true},
        Modifier.padding(top = 100.dp)
    ) { Text("Add Marker") }

    Button(
        onClick = { viewMarkerListPopUp = true},
        Modifier.padding(top = 500.dp)
    ) { Text("View Marker List") }

    /**
     * Avaa popupin lisäämistä varten ja lisää markkerin listaan
     */
    if (addMarkerPopUp) {
        Dialog( onDismissRequest = {} /* onDismissRequest = {addMarkerPopUp = false}*/){ // Ei voi sulkea vahingossa
            var markerName by remember { mutableStateOf("")}
            var markerDesc by remember { mutableStateOf("")}

            Column {
                Text(
                    text = "Add marker",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = Color(158, 134, 232, 255)
                )

                TextField( // Lisätään nimi
                    value = markerName,
                    onValueChange = {
                        markerName = it
                    }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                    label = { Text("Name: ")},
                    modifier = Modifier.padding(5.dp), //TODO: Kts. verticalScroll
                    maxLines = 5
                )

                TextField( // Lisätään kuvaus
                    value = markerDesc,
                    onValueChange = {
                        markerDesc = it
                    }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                    label = { Text("Description: ")},
                    modifier = Modifier.padding(5.dp),
                    maxLines = 30
                )

                Row {
                    Button( // Peruutusnappi
                        onClick = { addMarkerPopUp = false }
                    ) { Text("Cancel") }

                    Button( // Hyväksymisnappi
                        onClick = {
                            if (markerName.trim() != "") {
                                addMarker(context, markerName.trim(), markerDesc.trim()) { result ->
                                    allMarkers.add(result)
                                }
                                addMarkerText(context, markerName.trim(), markerDesc.trim()) { result ->
                                    messageTest = result
                                }
                                addMarkerPopUp = false
                            }
                        }
                    ) { Text("Add") }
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

            Column { //TODO: Älä käytä samaa koodia, voisiko yhdistää "add marker" kanssa
                Text(
                    text = "Edit marker",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = Color(158, 134, 232, 255)
                )

                TextField( // Lisätään nimi
                    value = markerName,
                    onValueChange = {
                        markerName = it
                    }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                    label = { Text("Name: ")},
                    modifier = Modifier.padding(5.dp), //TODO: Kts. verticalScroll
                    maxLines = 5
                )

                TextField( // Lisätään kuvaus
                    value = markerDesc,
                    onValueChange = {
                        markerDesc = it
                    }, // 'it' vetoaa tämänhetkiseen muutettuun arvoon
                    label = { Text("Description: ")},
                    modifier = Modifier.padding(5.dp),
                    maxLines = 30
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
                    ) { Text("Edit") }

                    Button( // Postaa kyseisen alkion kokonaan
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

    /**
     * Avaa markkerilistan
     */
    if (viewMarkerListPopUp) {
        Dialog(onDismissRequest = {} /* onDismissRequest = {addMarkerPopUp = false}*/) {

            Column {
                for (marker in allMarkers) {
                    Text(
                        text = marker.name,
                        color = Color(255,255,255),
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
                Button( // Sulkee näkymän
                    onClick = {
                        viewMarkerListPopUp = false
                    }
                ) { Text("Close") }
            }
            /*
            var currentMarker = 0
            val totalMarkers = listLength()

            Column {
                while (currentMarker < totalMarkers) {
                    val addedMarker = listElement(currentMarker)
                    currentMarker++

                    Text(
                        text = "Name: "+ addedMarker.name + "\nLat: " + addedMarker.lat
                               + "\nLon: " + addedMarker.lon,
                        color = Color(255,255,255),
                        modifier = Modifier
                            .clickable(onClick = {
                                viewMarker = true
                                viewMarkerListPopUp = false
                            })
                            .padding(1.dp)
                            .border(width = 1.dp, Color(255, 0, 0, 255))
                            .padding(3.dp)
                    )
                }
                Button( // Sulkee näkymän
                    onClick = {
                        viewMarkerListPopUp = false
                    }
                ) { Text("Close") }
            }
             */
        }
    }

    Text(
        text = messageTest,
        modifier = Modifier
            .padding(top = 300.dp)
        //.clickable(onClick = { viewMarkerListPopUp = true })
    )
}

//============================================================ Kotlin elementit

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
fun addMarker(context: Context, markerName: String, markerDesc: String, onResult: (Marker) -> Unit) {
    //var returnLocation = "Returned too early"

    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        println("No location")
        return
    }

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
fun addMarkerText(context: Context, markerName: String, markerDesc: String, onResult: (String) -> Unit) {
    //var returnLocation = "Returned too early"
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        onResult("Location permission not granted!")
        return
    }

    locationClient.lastLocation.addOnSuccessListener { location: Location? ->

        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val name = markerName // Ota vastaan user input, pakollinen
            val desc = markerDesc // Ota vastaan user input, ei pakollinen

            onResult("Lat: " + currentLat + "\nLon: " + currentLon + "\nMarkers added: " + allMarkersOfTrack.size
                    + "\nMarker name: " + name)

        }
    }
    return
}