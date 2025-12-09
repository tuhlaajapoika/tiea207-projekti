package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail

private const val LOG_TAG = "SharedViewModel"

/**
 * A ViewModel that can be used to share data between multiple destinations in the app.
 */
class SharedViewModel(
    cityDao: CityDao,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

    val cities: StateFlow<List<City>> = cityDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val _trailSelectEvents = Channel<Trail>()
    val trailSelectEvents = _trailSelectEvents.receiveAsFlow() // Expose as a cold Flow

    /**
     * Sends a one-time event to select a trail.
     *
     * @param trail The trail to be set as the selected trail.
     */
    fun selectTrail(trail: Trail) {
        viewModelScope.launch {
            _trailSelectEvents.send(trail)
        }
    }
}