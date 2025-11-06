package tiea207.projekti

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import tiea207.projekti.services.users.UsersDatabaseHelper

/**
 * Default container class that implements AppContainer.
 *
 * Provides access to FusedLocationProviderClient and UsersDatabaseHelper.
 */
class AppContainerImpl(private val context: Context) : AppContainer {
    override val locationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    override val database: UsersDatabaseHelper by lazy {
        UsersDatabaseHelper(context)
    }
}