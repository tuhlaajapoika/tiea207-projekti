package tiea207.projekti.feature.markers

import tiea207.projekti.services.trails.LocalTrail
import java.util.UUID

/**
 * Represents a single point of interest on a route, marked by geographical coordinates.
 *
 * @param lat The latitude of the marker.
 * @param lon The longitude of the marker.
 * @param name The name of the marker, provided by the user.
 * @param description A user-provided description for the marker.
 */
class Marker(
    var coordinates: Coordinates,
    var name: String,
    var description: String,
    var id: Long
) {
    companion object {
        @JvmStatic
        fun createMarker(
            lat: Double,
            lon: Double,
            name: String,
            description: String = "",
            id: Long = 0L
        ): Marker {
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits
            val coordinates = Coordinates(lat, lon)

            return Marker(
                coordinates = coordinates,
                name = name,
                description = description,
                id = id
            )
        }
    }
}
