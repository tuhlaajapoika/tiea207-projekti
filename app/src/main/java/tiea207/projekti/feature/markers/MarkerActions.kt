package tiea207.projekti.feature.markers

import android.location.Location
import android.util.Log
import tiea207.projekti.services.location.LocationRepository

/**
 * Lisätään uusi markkeri luodun luokan avulla
 * Palauttaa datan takaisin synkronisesti napille, jotta oikea
 * viesti saadaan näkyville. Eli palauttaa sen sitten kun vihdoinkin
 * saa sen haettua
 */
fun addMarker(
    markerName: String,
    markerDesc: String,
    onResult: (Marker) -> Unit
) {

    /*
    Permission check poistettu.

    Sama tehdään, ja oikeudet varmistetaan jo RecordScreenissä, eikä äppiä ei voi käyttää ilman oikeuksia.
    Yleisesti hyvä tehdä tarkastuskutsut siinä UI:n osiossa, jossa kyseistä ominaisuutta tarvitaan, ei täällä "irrallisessa funktiossa".
    Lisäksi uuden PermissionManagerin luonti täällä ylläpitää uutta erillistä tilaa. PermissionManager instanssi luodaan AppContainerImpl:ssa.
     */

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
    markerName: String,
    markerDesc: String,
    onResult: (String) -> Unit
) {

    /*
    Permission check poistettu.

    Sama tehdään, ja oikeudet varmistetaan jo RecordScreenissä, eikä äppiä ei voi käyttää ilman oikeuksia.
    Yleisesti hyvä tehdä tarkastuskutsut siinä UI:n osiossa, jossa kyseistä ominaisuutta tarvitaan, ei täällä "irrallisessa funktiossa".
    Lisäksi uuden PermissionManagerin luonti täällä ylläpitää uutta erillistä tilaa. PermissionManager instanssi luodaan AppContainerImpl:ssa.
     */

    val location: Location? = LocationRepository.locations.value
    if (location != null) {
        onResult("Lat: ${location.latitude}\nLon: ${location.longitude}\nMarker name: $markerName")
    } else {
        onResult("Location null, nothing added")
    }
}