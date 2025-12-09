package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
    lipasTrailDao: LipasTrailDao,
    localTrailDao: LocalTrailDao
) : ViewModel() {

    private val _selectedTrail = MutableStateFlow<Trail?>(null)
    val selectedTrail = _selectedTrail.asStateFlow()

    private val _hasMovedTrailSelection = MutableStateFlow(false)
    val hasMovedTrailSelection: StateFlow<Boolean> = _hasMovedTrailSelection.asStateFlow()

    val allTrails: StateFlow<List<Trail>> =
        combine(lipasTrailDao.getAll(), localTrailDao.getAll()) { lipasTrails, localTrails ->
            lipasTrails + localTrails
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cities: StateFlow<List<City>> = cityDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Sets the selected trail.
     *
     * @param trail The trail to be set as the selected trail.
     */
    fun selectTrail(trail: Trail) {
        _selectedTrail.value = trail
    }

    /**
     * Consumes the selected trail event.
     * Calling this after you have handled the trail selection prevents it from being processed again on configuration changes.
     */
    fun consumeTrailSelection() {
        _selectedTrail.value = null
    }
}