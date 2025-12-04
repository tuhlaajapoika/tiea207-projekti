package tiea207.projekti.feature.markers

import android.content.Context
import android.location.Location
import android.util.Log
import kotlinx.coroutines.flow.StateFlow
import tiea207.projekti.PermissionManager

/**
 * Lisää polulle uuden koordinaatin lukemalla nykyisen sijainnin StateFlow:lta kerran.
 * Ei kerää flowta loputtomasti, jotta sitä voidaan kutsua silmukassa (LaunchedEffect while) ilman että
 * ekakutsu jää odottamaan uusia emissioneja.
 */
fun addPointOnTrack(
    locationFlow: StateFlow<Location?>,
    onResult: (Coordinates) -> Unit
) {

    /*
    Permission check poistettu.

    Sama tehdään, ja oikeudet varmistetaan jo RecordScreenissä, eikä äppiä ei voi käyttää ilman oikeuksia.
    Yleisesti hyvä tehdä tarkastuskutsut siinä UI:n osiossa, jossa kyseistä ominaisuutta tarvitaan, ei täällä "irrallisessa funktiossa".
    Lisäksi uuden PermissionManagerin luonti täällä ylläpitää uutta erillistä tilaa. PermissionManager instanssi luodaan AppContainerImpl:ssa.
     */

    val location = locationFlow.value // Haetaan uusin arvo ilman keräystä
    if (location != null) {
        val newPoint = Coordinates(location.latitude, location.longitude)
        Log.d("CoordinateActions", "Point added")
        onResult(newPoint)
    } else {
        Log.w("CoordinateActions", "Location null, no point added")
    }
}