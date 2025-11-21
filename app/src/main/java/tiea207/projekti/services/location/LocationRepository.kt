package tiea207.projekti.services.location

import android.location.Location
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Process-wide repository for latest location updates.
 * Foreground service writes here; ViewModels can collect from [locations].
 */
object LocationRepository {
    private val _locations = MutableStateFlow<Location?>(null)
    val locations: StateFlow<Location?> = _locations

    internal fun setLatest(location: Location?) {
        _locations.value = location
    }
}

