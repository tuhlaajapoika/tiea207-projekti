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
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.cities.CityHttpClient
import tiea207.projekti.services.lipas.LipasHttpClient
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrailDao

private const val DB_INIT_LOG_TAG = "DB_INIT"

/**
 * Default container class that implements AppContainer.
 *
 * Provides access to FusedLocationProviderClient and database instance which live
 * through the whole application process.
 * @param context The application context.
 */
class AppContainerImpl(private val context: Context) : AppContainer {

    /**
     * Provides an instance of the FusedLocationProviderClient.
     */
    override val locationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    /**
     * Provides an instance of the PermissionManager.
     */
    override val permissionManager: PermissionManager by lazy {
        PermissionManager(context)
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
                initializeDatabase(db)
            }
    }

    /**
     * Provides the CityDao directly, obtained from the database instance.
     */
    override val cityDao: CityDao by lazy {
        db.cityDao()
    }

    /**
     * Provides the TrailDao directly, obtained from the database instance.
     */
    override val lipasTrailDao: LipasTrailDao by lazy {
        db.lipasTrailDao()
    }

    /**
     * Provides the LocalTrailDao directly, obtained from the database instance.
     */
    override val localTrailDao: LocalTrailDao by lazy {
        db.localTrailDao()
    }

    /**
     * Initializes the database and back-fills city codes if they are missing.
     * @param db The database instance to initialize.
     * @throws Exception if the database initialization fails.
     */
    private fun initializeDatabase(db: AppDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            // context.applicationContext.deleteDatabase("db") // TODO: Commented out, removes database. Use if there are problems.

            // Check LIPAS trails.
            if (db.lipasTrailDao().count() == 0) {
                Log.i(DB_INIT_LOG_TAG, "LipasTrail table is empty. Starting prepopulation...")
                try {
                    // Fetch all data from the network and populate the database.
                    LipasHttpClient(db).populateTrailDatabase()
                } catch (error: Exception) {
                    Log.e(DB_INIT_LOG_TAG, "Failed to populate LipasTrail Database", error)
                }
            } else {
                Log.d(
                    DB_INIT_LOG_TAG,
                    "LipasTrail table already populated. Checking for missing city_codes..."
                )
                try {
                    // Check if any trails have NULL city_code and back-fill.
                    if (db.lipasTrailDao().getTrailsWithNullCityCode().isNotEmpty()) {
                        Log.d(
                            DB_INIT_LOG_TAG,
                            "Found trails with NULL city_code. Starting one-time sync to back-fill data..."
                        )
                        LipasHttpClient(db).populateTrailDatabase()
                    } else {
                        Log.d(DB_INIT_LOG_TAG, "All trails have city_codes. No back-fill needed.")
                    }
                } catch (error: Exception) {
                    Log.e(DB_INIT_LOG_TAG, "Failed to check or back-fill city_codes.", error)
                }
            }

            // Check cities (runs when table is empty).
            if (db.cityDao().count() == 0) {
                Log.i(DB_INIT_LOG_TAG, "City table is empty. Starting prepopulation...")
                try {
                    CityHttpClient(db).populateCityDatabase()
                } catch (error: Exception) {
                    Log.e(DB_INIT_LOG_TAG, "Failed to populate City Database", error)
                }
            } else {
                Log.i(DB_INIT_LOG_TAG, "City table already populated. Skipping prepopulation.")
            }
        }
    }
}