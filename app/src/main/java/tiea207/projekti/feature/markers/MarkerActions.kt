package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient

/**
 * Lisätään uusi markkeri luodun luokan avulla
 * Palauttaa datan takaisin synkronisesti napille, jotta oikea
 * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
 * saa sen haettua
 */
fun addMarker(
    context: Context,
    getLocationClient: () -> FusedLocationProviderClient, // Function from ViewModel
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

    val locationClient = getLocationClient() // Function from ViewModel

    // Tai .getCurrentLocation(), katso miten toimii TODO
    locationClient.lastLocation.addOnSuccessListener { location: Location? ->

        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val name = markerName // Ota vastaan user input, pakollinen
            val desc = markerDesc // Ota vastaan user input, ei pakollinen
            val newMarker = Marker.createMarker(currentLat, currentLon, name, desc)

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
    getLocationClient: () -> FusedLocationProviderClient,  // Function from ViewModel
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

    val locationClient = getLocationClient() // Function from ViewModel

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