package tiea207.projekti

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.lipas.LipasHttpClient
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.Trail

/**
 * Default container class that implements AppContainer.
 *
 * Provides access to FusedLocationProviderClient and database instance which live
 * through the whole application process.
 */
class AppContainerImpl(private val context: Context) : AppContainer {

    override val locationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    /**
     * Provides an instance of the Room database.
     */
    override val db: AppDatabase by lazy { // lazy delegate doesn't block main thread
        Room.databaseBuilder(
            context.applicationContext, // Use application context
            AppDatabase::class.java, "db"
        )
            .enableMultiInstanceInvalidation()
            .build()
            .also { db ->
                // Trigger the one-time data population.
                prepopulateDatabase(db.lipasTrailDao())
            }
    }

    /**
     * Provides the TrailDao directly, obtained from the database instance.
     */
    override val lipasTrailDao: LipasTrailDao by lazy {
        db.lipasTrailDao()
    }

    /**
     * Checks if the database is empty and populates it from the network if needed.
     */
    private fun prepopulateDatabase(lipasTrailDao: LipasTrailDao) {
        // A dedicated CoroutineScope that lives with the container.
        // Dispatchers.IO prevents blocking the main thread.
        CoroutineScope(Dispatchers.IO).launch {
            context.applicationContext.deleteDatabase("db") // TODO: comment in if there are problems
            try {
                var existing: List<Trail> = emptyList()
                lipasTrailDao.getAll().collect { trails -> existing = trails }
                if (existing.isNotEmpty()) {
                    Log.i("DB", "LipasTrail table already populated with ${existing.size} items")
                    return@launch
                }

                val httpClient = LipasHttpClient(db)
                httpClient.populateTrailDatabase()
            } catch (e: Exception) {
                // If database insert fails it is most likely because table structure is outdated
                if (e.message?.contains("UnknownHostException") == false) {
                    try {
                        db.openHelper.writableDatabase.execSQL("DROP TABLE IF EXISTS LipasTrail")
                        val httpClient = LipasHttpClient(db)
                        httpClient.populateTrailDatabase()
                    } catch (e: Exception) {
                        Log.e("DB", "Failed to populate LipasTrail Database", e)
                    }
                } else {
                    Log.e("HTTP", "HTTP GET request failed", e)
                }
            }
        }
    }
}