package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.StateFlow

/**
 * Lisää polulle uuden koordinaatin lukemalla nykyisen sijainnin StateFlow:lta kerran.
 * Ei kerää flowta loputtomasti, jotta sitä voidaan kutsua silmukassa (LaunchedEffect while) ilman että
 * ekakutsu jää odottamaan uusia emissioneja.
 */
fun addPointOnTrack(
    context: Context,
    locationFlow: StateFlow<Location?>,
    onResult: (Coordinates) -> Unit
) {
    // Oletus: permission check tehty jo RecordScreenissä, mutta tehdään varmistus.
    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        println("No location permission")
        return
    }

    val location = locationFlow.value // Haetaan uusin arvo ilman keräystä
    if (location != null) {
        val newPoint = Coordinates(location.latitude, location.longitude)
        println("Point added")
        onResult(newPoint)
    } else {
        println("Location null, no point added")
    }
}