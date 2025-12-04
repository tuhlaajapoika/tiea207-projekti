package tiea207.projekti

import com.google.android.gms.location.FusedLocationProviderClient
import tiea207.projekti.services.AppDatabase
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrailDao

/**
 * An interface for the container to share dependencies across the application.
 */
interface AppContainer {
    val locationClient: FusedLocationProviderClient
    val permissionManager: PermissionManager
    val db: AppDatabase
    val cityDao: CityDao
    val lipasTrailDao: LipasTrailDao
    val localTrailDao: LocalTrailDao
}