package tiea207.projekti.services.lipas

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data classes for serializing JSON data
@Serializable
data class LipasResponse(
    val items: List<SportSite>,
    val pagination: Pagination
)

@Serializable
data class SportSite(
    @SerialName("lipas-id")
    val lipasId: Long,
    val properties: Properties? = null,
    val name: String,
    val location: Location,
    val owner: String,
)

@Serializable
data class Properties(
    @SerialName("route-length-km")
    val routeLength: Double = 0.0,
)

@Serializable
data class Location(
    @SerialName("postal-code")
    val postalCode: String,
    val address: String,
    val geometries: Geometries
)

@Serializable
data class Geometries(
    val features: List<Feature>
)

@Serializable
data class Feature(
    val geometry: Geometry,
    val type: String
)

@Serializable
data class Geometry(
    val coordinates: List<List<Double>>,
    val type: String
)

@Serializable
data class Pagination(
    @SerialName("current-page")
    val currentPage: Long,
    @SerialName("page-size")
    val pageSize: Long
)