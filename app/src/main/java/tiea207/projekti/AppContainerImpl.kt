package tiea207.projekti

import android.content.Context
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.lipas.LipasHttpClient
import tiea207.projekti.services.trails.TrailDao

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
                prepopulateDatabase(db.trailDao())
            }
    }

    /**
     * Provides the TrailDao directly, obtained from the database instance.
     */
    override val trailDao: TrailDao by lazy {
        db.trailDao()
    }

    /**
     * Checks if the database is empty and populates it from the network if needed.
     */
    private fun prepopulateDatabase(trailDao: TrailDao) {
        // A dedicated CoroutineScope that lives with the container.
        // Dispatchers.IO prevents blocking the main thread.
        CoroutineScope(Dispatchers.IO).launch {
            if (trailDao.getAll().isEmpty()) {
                // Pass context to delete the db correctly.
                context.deleteDatabase("db") // TODO: might cause race conditions? If so, let Room handle creation.
                val httpClient = LipasHttpClient(db)
                httpClient.populateTrailDatabase()
            }
        }
    }
}