package tiea207.projekti

import android.content.Context
import android.util.Log
import android.util.Log.e
import android.util.Log.i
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
                prepopulateDatabase(db.cityDao())
                prepopulateDatabase(db.lipasTrailDao())
            }
    }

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
     * Checks if the database is empty and populates it from the network if needed.
     */
    private fun prepopulateDatabase(lipasTrailDao: LipasTrailDao) {
//        context.applicationContext.deleteDatabase("db") // TODO: comment in if there are problems
        CoroutineScope(Dispatchers.IO).launch {
            val alreadyPopulated = try {
                lipasTrailDao.count() > 0
            } catch (error: Exception) {
                e("DB", "Failed to check LipasTrail table state", error)
                false
            }

            if (alreadyPopulated) {
                i("DB", "LipasTrail already populated; skipping prepopulation")
                return@launch
            }

            try {
                val httpClient = LipasHttpClient(db)
                i("HTTP", "Calling populateTrailDatabase()")
                httpClient.populateTrailDatabase()
            } catch (error: Exception) {
                e("DB", "populateTrailDatabase() failed, attempting fallback", error)
                try {
                    if (error.message?.contains("UnknownHostException") == false) {
                        db.openHelper.writableDatabase.execSQL("DROP TABLE IF EXISTS LipasTrail")
                        val httpClient = LipasHttpClient(db)
                        httpClient.populateTrailDatabase()
                    }
                } catch (fallbackError: Exception) {
                    e("DB", "Failed to populate LipasTrail Database", fallbackError)
                }
            }
        }
    }


    /**
     * Checks if the database is empty and populates it from the network if needed.
     */
    private fun prepopulateDatabase(cityDao: CityDao) {
        context.applicationContext.deleteDatabase("db") // TODO: comment in if there are problems
        CoroutineScope(Dispatchers.IO).launch {
            val alreadyPopulated = try {
                cityDao.count() > 0
            } catch (error: Exception) {
                e("DB", "Failed to check City table state", error)
                false
            }

            if (alreadyPopulated) {
                i("DB", "Cities already populated; skipping prepopulation")
                return@launch
            }

            try {
                val httpClient = CityHttpClient(db)
                i("HTTP", "Calling populateCityDatabase()")
                httpClient.populateCityDatabase()
            } catch (error: Exception) {
                e("DB", "populateCityDatabase() failed, attempting fallback", error)
                try {
                    if (error.message?.contains("UnknownHostException") == false) {
                        db.openHelper.writableDatabase.execSQL("DROP TABLE IF EXISTS City")
                        val httpClient = CityHttpClient(db)
                        httpClient.populateCityDatabase()
                    }
                } catch (fallbackError: Exception) {
                    e("DB", "Failed to populate City Database", fallbackError)
                }
            }
        }
    }
}