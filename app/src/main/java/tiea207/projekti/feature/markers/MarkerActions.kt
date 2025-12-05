package tiea207.projekti.feature.markers

import android.util.Log
import tiea207.projekti.services.location.LocationRepository


/**
 * Creates a new Marker object based on the current location from the location repository.
 *
 * This is a synchronous function that returns a Marker if a location is available or null otherwise.
 *
 * @param markerName The name for the new marker.
 * @param markerDesc The description for the new marker.
 * @return A new [Marker] instance, or null if the current location is not available.
 */
fun createMarkerAtCurrentLocation(
    markerName: String,
    markerDesc: String
): Marker? {
    val location = LocationRepository.locations.value

    return if (location != null) {
        val newMarker = Marker.createMarker(
            name = markerName,
            description = markerDesc,
            latitude = location.latitude,
            longitude = location.longitude
        )
        Log.d("MarkerActions", "New marker created at current location.")
        newMarker
    } else {
        Log.w("MarkerActions", "Could not create marker, location is not available.")
        null
    }
}

/*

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
            name = markerName,
            description = markerDesc,
            latitude = location.latitude,
            longitude = location.longitude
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
        onResult("Leveys: ${location.latitude}\nPituus: ${location.longitude}\nMerkin nimi: $markerName")
    } else {
        onResult("Sijainti puuttuu, merkkiä ei voida lisätä")
    }
}

 */