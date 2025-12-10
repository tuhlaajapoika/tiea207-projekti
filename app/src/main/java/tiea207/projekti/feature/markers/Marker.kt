package tiea207.projekti.feature.markers

import java.util.UUID

/**
 * Represents a single point of interest on a route, marked by geographical coordinates.
 *
 * @param name The name of the marker, provided by the user.
 * @param description A user-provided description for the marker.
 * @param coordinates latitude and longitude of the marker.
 */
class Marker(
    var name: String,
    var description: String,
    var coordinates: Coordinates,
    var id: Long
) {
    companion object {
        /**
         * Create a new [Marker] with the given latitude and longitude.
         *
         * @param name User-visible name for the marker.
         * @param description Optional description for the marker. Defaults to an empty string.
         * @param latitude Latitude in decimal degrees.
         * @param longitude Longitude in decimal degrees.
         * @param id Optional id for the marker. If `0L`, a random id is generated using `UUID.randomUUID().mostSignificantBits`.
         * @return A new [Marker] instance.
         */
        @JvmStatic
        fun createMarker(
            name: String = "Ei nimeä",
            description: String = "",
            latitude: Double,
            longitude: Double,
            id: Long = 0L
        ): Marker {
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits
            val coordinates = Coordinates(latitude, longitude)

            return Marker(
                name = name,
                description = description,
                coordinates = coordinates,
                id = id
            )
        }
    }
}
