package tiea207.projekti.services.cities

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.AppHttpClient
import java.sql.SQLException

private const val CITY_LOG_TAG = "CITY"

class CityHttpClient(private val db: AppDatabase) {

    /**
     * Fetches a list of cities from the Tilastokeskus' API.
     * @return List [CityResponse] containing the fetched data.
     * @throws Exception if the request fails.
     */
    suspend fun getCities(): List<CityResponse> {
        try {
            val response: List<CityResponse> = AppHttpClient.client
                .get(
                    "https://data.stat.fi/api/classifications/v2/classifications/kunta_1_20250101/classificationItems?" +
                            "content=data&format=json&lang=fi&meta=max"
                ).body()
            Log.d(CITY_LOG_TAG, "Fetched ${response.size} items")
            return response
        } catch (e: Exception) {
            Log.e(CITY_LOG_TAG, "HTTP GET request failed.")
            throw e
        }
    }

    /**
     * Populates the database with cities data.
     * @throws Exception if the request or database operation fails.
     */
    suspend fun populateCityDatabase() {
        try {
            Log.d(CITY_LOG_TAG, "Fetching cities...")
            val response: List<CityResponse> = getCities()

            if (response.isEmpty()) {
                Log.i(CITY_LOG_TAG, "No more items found. Population complete.")
                return
            }

            val cities = response.map { city ->
                City(
                    code = city.code.toInt(),
                    name = city.classificationItemNames.firstOrNull()?.name
                )
            }

            try {
                db.cityDao().upsertAll(cities)
                Log.i(CITY_LOG_TAG, "Synced ${cities.size} cities from the network.")
            } catch (e: SQLException) {
                Log.e(CITY_LOG_TAG, "Failed to upsert ${cities.size} cities into the database.", e)
            }

        } catch (e: Exception) {
            Log.e(CITY_LOG_TAG, "Failed to process data.", e)
        }
    }
}