package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import tiea207.projekti.ui.viewmodel.RecordViewModel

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