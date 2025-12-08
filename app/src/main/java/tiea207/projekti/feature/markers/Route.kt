package tiea207.projekti.feature.markers

/**
 * Represents a recorded route, including its metadata and geographical data.
 *
 * @param name The user-defined name of the route.
 * @param description A user-provided description of the route.
 * @param distance The total length of the route in meters.
 * @param coordinates A list of [Coordinates] objects representing the path of the route.
 * @param markers A list of [Marker] objects placed along the route.
 */

@Deprecated("Do not use")
data class Route(
    var name: String,
    var description: String,
    var distance: Double,
    //var time: Double, // Not used
    var coordinates: List<Coordinates>,
    var markers: List<Marker>
)