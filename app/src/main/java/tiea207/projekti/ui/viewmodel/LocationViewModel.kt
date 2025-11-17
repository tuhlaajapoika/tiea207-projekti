package tiea207.projekti.ui.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import tiea207.projekti.services.LocationUpdateService

class LocationViewModel : ViewModel() {
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    fun bindToLocationService(service: LocationUpdateService) {
        viewModelScope.launch {
            service.locationUpdates.collectLatest { location ->
                _currentLocation.value = location
            }
        }
    }
}