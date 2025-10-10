package tiea207.projekti.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Serializer
import kotlinx.serialization.json.Json
import tiea207.projekti.services.routes.Trail

// Handles fetching data from LIPAS
class LipasHttpClient {
    val myHttpClient = HttpClient(Android) {
        install(HttpTimeout) {
            requestTimeoutMillis = 10000
        }
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun getExample(): LipasResponse {
        val trail: LipasResponse =
            myHttpClient.get("https://api.lipas.fi/v2/sports-sites?page=1&page-size=10&statuses=active&statuses=out-of-service-temporarily&type-codes=4401")
                .body()
        return trail
    }
}


// Data classes for serializing JSON data
@Serializable
data class LipasResponse(
    val items: List<SportSite>,
    val pagination: Pagination? = null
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
    @SerialName("free-use?")
    val freeUse: Boolean,
    @SerialName("route-length-km")
    val length: Double,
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
    val geometry: List<Geometry>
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