package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import tiea207.projekti.PermissionManager
import tiea207.projekti.services.location.LocationRepository

/**
 * Lisätään uusi markkeri luodun luokan avulla
 * Palauttaa datan takaisin synkronisesti napille, jotta oikea
 * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
 * saa sen haettua
 */
fun addMarker(
    context: Context,
    markerName: String,
    markerDesc: String,
    onResult: (Marker) -> Unit
) {
    val hasPermission = permissionManager.hasPermissions.value
    if (!hasPermission) {
        Log.w("addMarker", "No location permission")
    val permissionManager = PermissionManager(context)
    if (!permissionManager.hasPermissions.value) {
        println("No locatin permission")
        return
    }
    //if (ActivityCompat.checkSelfPermission(
    //        context,
    //        Manifest.permission.ACCESS_FINE_LOCATION
    //    ) != PackageManager.PERMISSION_GRANTED
    //) {
    //    println("No location permission")
    //    return
    //}

    val location: Location? = LocationRepository.locations.value

    if (location != null) {
        val newMarker = Marker.createMarker(
            location.latitude,
            location.longitude,
            markerName,
            markerDesc
        )
        Log.d("addMarker", "Marker added")
        onResult(newMarker)
    } else {
        Log.w("addMarker", "Location null or not available")
    }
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
    markerName: String,
    markerDesc: String,
    onResult: (String) -> Unit
) {
    val permissionManager = PermissionManager(context)
    if (!permissionManager.hasPermissions.value) {
        println("Location permission not granted!")
        return
    }
    //if (ActivityCompat.checkSelfPermission(
    //        context,
    //        Manifest.permission.ACCESS_FINE_LOCATION
    //    ) != PackageManager.PERMISSION_GRANTED
    //) {
    //    onResult("Location permission not granted!")
    //}

    val location: Location? = LocationRepository.locations.value
    if (location != null) {
        onResult("Lat: ${location.latitude}\nLon: ${location.longitude}\nMarker name: $markerName")
    } else {
        onResult("Location null, nothing added")
    }
}