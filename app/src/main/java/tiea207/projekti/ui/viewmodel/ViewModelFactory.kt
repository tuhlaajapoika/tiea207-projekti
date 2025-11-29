package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.google.android.gms.location.LocationServices
import tiea207.projekti.MainApplication
import tiea207.projekti.PermissionManager

/**
 * ViewModelFactory object that provides container variables to UI layer.
 *
 * This is a manual method compared to Hilt dependency injector which handles ViewModelFactory etc.
 */
object ViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val application =
            checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as MainApplication
        val container = application.container

        // When RecordViewModel is requested...
        if (modelClass.isAssignableFrom(RecordViewModel::class.java)) {
            return RecordViewModel(
                locationClient = container.locationClient,
                lipasTrailDao = container.lipasTrailDao,
                permissionManager = PermissionManager(application.applicationContext)
                cityDao = container.cityDao,
                lipasTrailDao = container.lipasTrailDao,
                localTrailDao = container.localTrailDao
            ) as T
        }

        // When TrailsListViewModel is requested...
        if (modelClass.isAssignableFrom(TrailsListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrailsListViewModel(
                cityDao = container.cityDao,
                lipasTrailDao = container.lipasTrailDao,
                localTrailDao = container.localTrailDao
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}