package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import tiea207.projekti.services.MyClusterItem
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
    private val cityDao: CityDao,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

    // allTrails and cities are initialised during startup.
    private val _allTrails = MutableStateFlow<List<Trail>>(emptyList())
    val allTrails: StateFlow<List<Trail>> = _allTrails.asStateFlow()

    private val _cities = MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities.asStateFlow()

    private val _clusterItems = MutableStateFlow<List<MyClusterItem>>(emptyList())
    val clusterItems: StateFlow<List<MyClusterItem>> = _clusterItems.asStateFlow()

    private val _trailSelectEvents = Channel<Trail>()
    val trailSelectEvents = _trailSelectEvents.receiveAsFlow() // Expose as a cold Flow

    /**
     * Loads all trails and cities from the database and prepares ClusterItems.
     */
    fun loadData() {
        Log.d(LOG_TAG, "Loading data from database...")

        // Combine Trail Flows
        val combinedTrailsFlow =
            combine(lipasTrailDao.getAll(), localTrailDao.getAll()) { lipasTrails, localTrails ->
                lipasTrails + localTrails
            }

        // Combine Trail Flows and map to MyClusterItems
        combinedTrailsFlow
            .onEach { combined -> _allTrails.value = combined } // Also update the allTrails state
            .map { trails -> initialiseClusterItems(trails) } // Map to MyClusterItems
            .flowOn(Dispatchers.Default) // Perform the mapping on a background thread
            .onEach { clusters -> _clusterItems.value = clusters }
            .launchIn(viewModelScope)

        // Collect all cities
        cityDao.getAll().onEach { cityList ->
            _cities.value = cityList
        }.flowOn(Dispatchers.Default).launchIn(viewModelScope)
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

    /**
     * TODO: Documentation
     */
    private fun initialiseClusterItems(trails: List<Trail>): List<MyClusterItem> {
        return trails.mapNotNull { trail ->
            val startCoordinate = trail.location?.geometries?.features?.firstOrNull()
                ?.geometry?.coordinates?.firstOrNull()

            val longitude = startCoordinate?.getOrNull(0)
            val latitude = startCoordinate?.getOrNull(1)

            if (latitude != null && longitude != null) {
                MyClusterItem(
                    trail = trail,
                    position = LatLng(latitude, longitude)
                )
            } else {
                null
            }
        }
    }
}