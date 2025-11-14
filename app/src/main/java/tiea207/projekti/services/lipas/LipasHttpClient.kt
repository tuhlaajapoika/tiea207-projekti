package tiea207.projekti.services.lipas

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.trails.LipasTrail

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

    suspend fun getPage(pageNumber: Int = 1, pageSize: Int = 50): LipasResponse {
        try {
            Log.i("LIPAS", "Fetching page $pageNumber (size $pageSize)")
            val page: LipasResponse = httpClient
                .get(
                    "https://api.lipas.fi/v2/sports-sites?" +
                            "page=${pageNumber}&" +
                            "page-size=${pageSize}&" +
                            "statuses=active&statuses=out-of-service-temporarily&type-codes=4401"
                ).body()
            Log.i("LIPAS", "Fetched page $pageNumber with ${page.items.size} items")
            return page
        } catch (e: Exception) {
            Log.e("LIPAS", "HTTP GET request failed for page $pageNumber: $e")
            throw e
        }
    }

    suspend fun populateTrailDatabase() {
        for (page in 1..17) {
            try {
                val response: LipasResponse = try {
                    getPage(page, 100)
                } catch (e: Exception) {
                    Log.e("LIPAS", "Skipping page $page due to fetch error", e)
                    continue
                }

                if (response.items.isEmpty()) {
                    Log.i("LIPAS", "No items on page $page; stopping population")
                    break
                }

                val lipasTrails = response.items.map { sportSite ->
                    LipasTrail(
                        lipasId = sportSite.lipasId,
                        name = sportSite.name,
                        properties = sportSite.properties,
                        location = sportSite.location,
                        owner = sportSite.owner,
                        favourite = false,
                    )
                }

                try {
                    db.lipasTrailDao().insertAll(*lipasTrails.toTypedArray())
                    Log.i("LIPAS", "Inserted ${lipasTrails.size} LipasTrails from page $page")
                } catch (e: Exception) {
                    Log.e("LIPAS", "Database insert failed for page $page: $e", e)
                    // continue with next page; don't rethrow to allow partial population
                }
            } catch (e: Exception) {
                Log.e("LIPAS", "Unexpected error while processing page $page: $e", e)
            }
        }
    }
}