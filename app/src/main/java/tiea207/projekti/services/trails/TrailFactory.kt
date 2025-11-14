package tiea207.projekti.services.trails

// Class contain method to create Trails
abstract class TrailFactory {
    public fun createTrail(
        name: String,
        routeLength: Double = 0.0,
        coordinates: List<List<Double>>,
        owner: String = "User",
        id: Long,
    ) {

    }
}