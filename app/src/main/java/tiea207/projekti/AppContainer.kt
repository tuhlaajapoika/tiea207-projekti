package tiea207.projekti

import com.google.android.gms.location.FusedLocationProviderClient
import tiea207.projekti.services.users.UsersDatabaseHelper

/**
 * A container to share dependencies across the application.
 */
interface AppContainer {
    val locationClient: FusedLocationProviderClient
    val database: UsersDatabaseHelper
}