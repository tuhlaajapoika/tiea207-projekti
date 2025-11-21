package tiea207.projekti.services.lipas

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data classes for serializing JSON data
@Serializable
data class LipasResponse(
    val items: List<SportSite> = emptyList(),
    val pagination: Pagination? = null
)

@Serializable
data class SportSite(
    @SerialName("lipas-id")
    val lipasId: Long,
    val properties: Properties? = null,
    val name: String? = null,
    val location: Location? = null,
    val owner: String? = null,
)

@Serializable
data class Properties(
    @SerialName("route-length-km")
    val routeLength: Double? = null,
)

@Serializable
data class Location(
    @SerialName("postal-code")
    val postalCode: String? = null,
    val address: String? = null,
    val city: CityCode? = null,
    val geometries: Geometries? = null
)

@Serializable
data class CityCode(
    @SerialName("city-code")
    val code: String? = null
)

@Serializable
data class Geometries(
    val features: List<Feature> = emptyList()
)

@Serializable
data class Feature(
    val geometry: Geometry? = null,
    val type: String? = null
)

@Serializable
data class Geometry(
    val coordinates: List<List<Double>> = emptyList(),
    val type: String? = null
)

@Serializable
data class Pagination(
    @SerialName("current-page")
    val currentPage: Long? = null,
    @SerialName("page-size")
    val pageSize: Long? = null
)

@Serializable
data class Marker(
    val name: String,
    val description: String,
    val lat: Double,
    val lng: Double,
    val id: Long,
)