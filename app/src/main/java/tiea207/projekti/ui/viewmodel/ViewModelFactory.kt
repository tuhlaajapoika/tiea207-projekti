package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import tiea207.projekti.MainApplication

/**
 * ViewModelFactory object that provides container variables to UI layer.
 *
 * NOTE: Early implementation, needs testing.
 */
object ViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val application =
            checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as MainApplication
        val container = application.container

        if (modelClass.isAssignableFrom(RecordViewModel::class.java)) {
            return RecordViewModel(locationClient = container.locationClient) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}