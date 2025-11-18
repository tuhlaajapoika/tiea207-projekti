package tiea207.projekti.feature.markers

/**
 * Represents a single point of interest on a route, marked by geographical coordinates.
 *
 * @param lat The latitude of the marker.
 * @param lon The longitude of the marker.
 * @param name The name of the marker, provided by the user.
 * @param description A user-provided description for the marker.
 */
data class Marker(
    var lat: Double,
    var lon: Double,
    var name: String,
    var description: String
)
