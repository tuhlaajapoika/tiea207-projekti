package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import tiea207.projekti.MainApplication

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

        // Get the SavedStateHandle from the CreationExtras
        val savedStateHandle = extras.createSavedStateHandle()

        if (modelClass.isAssignableFrom(SharedViewModel::class.java)) {
            return SharedViewModel(
                cityDao = container.cityDao,
                lipasTrailDao = container.lipasTrailDao,
                localTrailDao = container.localTrailDao
            ) as T
        } else if (modelClass.isAssignableFrom(RecordViewModel::class.java)) {
            return RecordViewModel(
                application = application,
                savedStateHandle = savedStateHandle,
                locationClient = container.locationClient,
                permissionManager = container.permissionManager,
                lipasTrailDao = container.lipasTrailDao,
                localTrailDao = container.localTrailDao
            ) as T
        }
        // Factory for TrailsListViewModel moved to a private function within PolkuNavController.kt
        // We need to share data via SharedViewModel and this Factory doesn't have information about the created instance.

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}