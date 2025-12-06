package tiea207.projekti.feature.markers

/**
 * Creates and returns a new [Route] object with the specified properties.
 *
 * This function acts as a factory for creating [Route] instances. The created route is not
 * automatically saved or added to any collection; the caller is responsible for its storage.
 *
 * @param name The user-defined name of the route.
 * @param description A user-provided description of the route.
 * @param distance The total length of the route in meters.
 * @param coordinates The list of [Coordinates] objects that make up the route's path.
 * @param markers The list of [Marker] objects associated with the route.
 * @return A new [Route] instance.
 *
 * TODO: Laita oikea paikka jonne tallennetaan ja oikea muoto kun tuo selvää
 */
fun createRoute(
    name: String,
    description: String,
    distance: Double,
    coordinates: List<Coordinates>,
    markers: List<Marker>,
): Route = Route(name, description, distance, coordinates, markers)
