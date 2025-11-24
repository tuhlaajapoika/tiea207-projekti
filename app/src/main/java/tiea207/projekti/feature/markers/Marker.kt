package tiea207.projekti.feature.markers

import java.util.UUID

/**
 * Represents a single point of interest on a route, marked by geographical coordinates.
 *
 * @param coordinates latitude and longitude of the marker.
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
        /**
         * Factory container for creating [Marker] instances.
         *
         * Provides helper functions to create markers with generated ids and constructed coordinates.
         */
        @JvmStatic
                /**
                 * Create a new [Marker] with the given latitude and longitude.
                 *
                 * @param lat Latitude in decimal degrees.
                 * @param lon Longitude in decimal degrees.
                 * @param name User-visible name for the marker.
                 * @param description Optional description for the marker. Defaults to an empty string.
                 * @param id Optional id for the marker. If `0L`, a random id is generated using `UUID.randomUUID().mostSignificantBits`.
                 * @return A new [Marker] instance.
                 */
        fun createMarker(
            lat: Double,
            lon: Double,
            name: String = "unnamed",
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
