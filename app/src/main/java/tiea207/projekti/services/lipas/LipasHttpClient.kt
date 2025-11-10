package tiea207.projekti.services.lipas

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.trails.Trail
import java.lang.Thread.sleep

// Handles fetching data from LIPAS
class LipasHttpClient(private val db: AppDatabase) {
    val httpClient = HttpClient(Android) {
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

    suspend fun getExamplePage(): LipasResponse {
        val page: LipasResponse =
            httpClient.get("https://api.lipas.fi/v2/sports-sites?page=1&page-size=10&statuses=active&statuses=out-of-service-temporarily&type-codes=4401")
                .body()
        return page
    }

    suspend fun getPage(pageNumber: Int = 1, pageSize: Int = 50): LipasResponse {
        val page: LipasResponse = httpClient
            .get(
                "https://api.lipas.fi/v2/sports-sites?" +
                        "page=${pageNumber}&" +
                        "page-size=${pageSize}&" +
                        "statuses=active&statuses=out-of-service-temporarily&type-codes=4401"
            )
            .body()
        return page
    }

    suspend fun populateTrailDatabase() {
        for (page in 1..20) {
            val response: LipasResponse = getPage(page, 100)
            val trails = response.items.map { sportSite ->
                Trail(
                    lipasId = sportSite.lipasId,
                    name = sportSite.name,
                    properties = sportSite.properties,
                    location = sportSite.location,
                    owner = sportSite.owner,
                    favourite = false,
                )
            }
            sleep(500)
            db.trailDao().insertAll(*trails.toTypedArray())
        }
    }
}
