package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient

/**
 * Lisää polulle uuden koordinaatin
 * @param
 */
fun addPointOnTrack(
    context: Context,
    getLocationClient: () -> FusedLocationProviderClient,  // Function from ViewModel
    onResult: (Coordinates) -> Unit
) {
    // TODO: perm checks are done in RecordScreen
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        println("No location")
        return
    }

    val locationClient = getLocationClient()

    // TODO: Tai .getCurrentLocation(), katso miten toimii
    locationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
            val currentLat = location.latitude // Hae tähän lat
            val currentLon = location.longitude // Hae tähän lon
            val newPoint = Coordinates(currentLat, currentLon)

            println("Point added")
            onResult(newPoint)
        } else {
            println("Location null, no point added in the loop")
        }
    }
    return
}