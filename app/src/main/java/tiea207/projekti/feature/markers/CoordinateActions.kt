package tiea207.projekti.feature.markers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.StateFlow
import tiea207.projekti.PermissionManager

/**
 * Lisää polulle uuden koordinaatin lukemalla nykyisen sijainnin StateFlow:lta kerran.
 * Ei kerää flowta loputtomasti, jotta sitä voidaan kutsua silmukassa (LaunchedEffect while) ilman että
 * ekakutsu jää odottamaan uusia emissioneja.
 */
fun addPointOnTrack(
    context: Context,
    locationFlow: StateFlow<Location?>,
    permissionManager: PermissionManager,
    onResult: (Coordinates) -> Unit
) {
    // Oletus: permission check tehty jo RecordScreenissä, mutta tehdään varmistus.
    val hasPermmission = permissionManager.hasPermissions.value
    if (!hasPermmission) {
        Log.w("CoordinateActions", "No location permission")
        return
    }

    val location = locationFlow.value // Haetaan uusin arvo ilman keräystä
    if (location != null) {
        val newPoint = Coordinates(location.latitude, location.longitude)
        Log.d("CoordinateActions", "Point added")
        onResult(newPoint)
    } else {
        Log.w("CoordinateActions", "Location null, no point added")
    }
}