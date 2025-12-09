package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.activity.result.launch
import androidx.compose.animation.core.copy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.state.SelectedTrailState

private const val LOG_TAG = "SharedViewModel"

/**
 * A ViewModel that can be used to share data between multiple destinations in the app.
 */
class SharedViewModel(
    private val cityDao: CityDao,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

//    private val _selectedTrail = MutableStateFlow<Trail?>(null)
//    val selectedTrail = _selectedTrail.asStateFlow()
//
//    private val _hasMovedTrailSelection = MutableStateFlow(false)
//    val hasMovedTrailSelection: StateFlow<Boolean> = _hasMovedTrailSelection.asStateFlow()

    // allTrails and cities are initialised manually after the UI is ready.
    private val _allTrails = MutableStateFlow<List<Trail>>(emptyList())
    val allTrails: StateFlow<List<Trail>> = _allTrails.asStateFlow()

    private val _cities = MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities.asStateFlow()

    private val _trailSelectEvents = Channel<Trail>()
    val trailSelectEvents = _trailSelectEvents.receiveAsFlow() // Expose as a cold Flow

    /**
     * Loads all trails and cities from the database.
     */
    fun loadData() {
        Log.d(LOG_TAG, "Loading data from database...")

        // Collect all trails
        combine(lipasTrailDao.getAll(), localTrailDao.getAll()) { lipasTrails, localTrails ->
            lipasTrails + localTrails
        }.onEach { combinedTrails ->
            _allTrails.value = combinedTrails
        }.launchIn(viewModelScope)

        // Collect all cities
        cityDao.getAll().onEach { cityList ->
            _cities.value = cityList
        }.launchIn(viewModelScope)
    }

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