package tiea207.projekti.services.lipas

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.AppHttpClient
import java.sql.SQLException

// Constants for LipasHttpClient pages and logging
private const val LIPAS_PAGE_SIZE = 100
private const val LIPAS_LOG_TAG = "LIPAS"

/**
 * Class for fetching data from the LIPAS API and synchronizing with the database.
 * @param db The Room database instance.
 */
class LipasHttpClient(private val db: AppDatabase) {

    /**
     * Fetches a page of data from the LIPAS API.
     * @param pageNumber The page number to fetch.
     * @param pageSize The number of items per page.
     * @return [LipasResponse] containing the fetched data.
     * @throws Exception if the request fails.
     */
    suspend fun getPage(pageNumber: Int = 1, pageSize: Int = 50): LipasResponse {
        try {
            val pageResponse: LipasResponse = AppHttpClient.client
                .get(
                    "https://api.lipas.fi/v2/sports-sites?" +
                            "page=${pageNumber}&" +
                            "page-size=${pageSize}&" +
                            "statuses=active&statuses=out-of-service-temporarily&type-codes=4401"
                ).body()
            Log.d(LIPAS_LOG_TAG, "Fetched page $pageNumber with ${pageResponse.items.size} items")
            return pageResponse
        } catch (e: Exception) {
            Log.e(LIPAS_LOG_TAG, "HTTP GET request failed for page $pageNumber: $e")
            throw e
        }
    }

    /**
     * Populates the database with all available data from the LIPAS API.
     * @throws Exception if the request or database operation fails.
     */
    suspend fun populateTrailDatabase() {
        var page = 1

        while (true) { // Replacement for hardcoded pages
            try {
                Log.d("LIPAS", "Fetching page $page...")
                val response: LipasResponse = getPage(page, LIPAS_PAGE_SIZE)

                if (response.items.isEmpty()) {
                    Log.i(LIPAS_LOG_TAG, "No more items found. Population complete.")
                    break // Exit the loop gracefully
                }

                try {
                    db.lipasTrailDao().syncWithNetwork(response.items)
                    Log.i(
                        LIPAS_LOG_TAG,
                        "Synced ${response.items.size} LIPAS trails from page $page."
                    )
                } catch (e: SQLException) {
                    Log.e(
                        LIPAS_LOG_TAG,
                        "Failed to sync ${response.items.size} LIPAS trails from page $page.",
                        e
                    )
                }

                page++ // Prepare for the next page

            } catch (e: Exception) {
                // Log the error but continue, allowing for partial population.
                Log.e(LIPAS_LOG_TAG, "Failed to process data from page $page.", e)
                page++ // Prevent retrying a failed page
            }
        }
    }
}