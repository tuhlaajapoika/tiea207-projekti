package tiea207.projekti.services.cities

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.AppHttpClient

class CityHttpClient(private val db: AppDatabase) {

    suspend fun getCities(): List<CityResponse> {
        try {
            Log.i("CITY", "Fetching cities")
            val data: List<CityResponse> = AppHttpClient.client
                .get(
                    "https://data.stat.fi/api/classifications/v2/classifications/kunta_1_20250101/classificationItems?" +
                            "content=data&format=json&lang=fi&meta=max"
                ).body()
            //val response = data.firstOrNull() ?: CityResponse()
            Log.i("CITY", "Fetched ${data.size} items")
            return data
        } catch (e: Exception) {
            Log.e("CITY", "HTTP GET request failed: $e")
            throw e
        }
    }

    suspend fun populateCityDatabase() {
        try {
            val responseData: List<CityResponse> = try {
                getCities()
            } catch (e: Exception) {
                Log.e("CITY", "Skipping due to fetch error", e)
                return
            }

            if (responseData.isEmpty()) {
                Log.i("CITY", "Got no items from response; stopping population")
                return
            }

            val cities = responseData.map { city ->
                City(
                    code = city.code.toInt(),
                    name = city.classificationItemNames.firstOrNull()?.name
                )
            }

            try {
                db.cityDao().insertAll(*cities.toTypedArray())
                Log.i("CITY", "Inserted ${cities.size} cities from HTTP response")
            } catch (e: Exception) {
                Log.e("CITY", "Database insert failed: $e", e)
                // continue with next page; don't rethrow to allow partial population
            }
        } catch (e: Exception) {
            Log.e("CITY", "Unexpected error while processing response: $e", e)
        }
    }

}