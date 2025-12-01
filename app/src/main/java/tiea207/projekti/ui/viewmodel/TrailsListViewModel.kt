package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail

/**
 * A ViewModel that handles the state of ListScreen.
 *
 * @param lipasTrailDao database interface
 */
class TrailsListViewModel(
    cityDao: CityDao,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

    // This is now the "source of truth" flow from the database
    private val databaseLipasTrailsFlow: Flow<List<LipasTrail>> = lipasTrailDao.getAll()
    private val databaseLocalTrailsFlow: Flow<List<LocalTrail>> = localTrailDao.getAll()
    private val databaseCitiesFlow: Flow<List<City>> = cityDao.getAll()

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    private val _lipasTrails = MutableStateFlow<List<LipasTrail>>(emptyList())
    //val lipasTrails: StateFlow<List<LipasTrail>> = _lipasTrails.asStateFlow()

    val lipasTrails: StateFlow<List<LipasTrail>> = databaseLipasTrailsFlow
        .stateIn( // Used for expensive operations
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTrails: StateFlow<List<Trail>> =
        combine(databaseLipasTrailsFlow, databaseLocalTrailsFlow) { lipasTrails, localTrails ->
            // The `+` operator works perfectly here because both LipasTrail and LocalTrail
            // implement the `Trail` interface. The result is a single `List<Trail>`.
            lipasTrails + localTrails
        }.stateIn( // Used for expensive operations
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cities: StateFlow<List<City>> = databaseCitiesFlow
        .stateIn( // Used for expensive operations
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Sorting keys supported by the UI. */
    enum class SortBy { NAME, LENGTH }

    init {
        // Not used currently.
    }

    /**
     * Sort the in-memory trail list by the selected key. This affects only
     * the `lipasTrails` StateFlow and does not modify the database.
     *
     * @param by the field to sort by
     * @param ascending whether to sort ascending (default true)
     */
    fun sortTrails(by: SortBy, ascending: Boolean = true) {
        _lipasTrails.update { list ->
            when (by) {
                SortBy.NAME -> if (ascending) list.sortedBy {
                    it.name?.lowercase()
                } else list.sortedByDescending { it.name?.lowercase() }

                SortBy.LENGTH -> if (ascending) list.sortedBy {
                    it.properties?.routeLength ?: 0.0
                } else list.sortedByDescending { it.properties?.routeLength ?: 0.0 }
            }
        }
    }

    /**
     * Updates the favorite status for a given trail directly in the database.
     * The UI will update automatically when the `lipasTrails` flow emits the change.
     *
     * @param id The primary key of the trail to update.
     * @param isFavourite The new value for the `favourite` column.
     */
    fun setFavourite(id: Long, isFavourite: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Directly call the DAO method to update the database.
                lipasTrailDao.updateFavourite(id, isFavourite)
            } catch (e: Exception) {
                Log.e("TrailsListViewModel", "Error updating favourite status in database.", e)
                // If this fails, the UI will simply not update.
            }
        }
    }

//    /**
//     * Update the favorite flag for Trail
//     *
//     * @param id the primary key of the row to update.
//     * @param favourite the new value for the `favourite` column.
//     */
//    fun setFavourite(id: Long, favourite: Boolean) {
//        val previous = _lipasTrails.value.firstOrNull { it.id == id }?.favourite
//
//        if (previous == null) return
//
//        // optimistic UI update
//        _lipasTrails.update { list ->
//            list.map { (if (it.id == id) it.copy(favourite = favourite) else it) }
//        }
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                addLipasTrailToFavourites(id, favourite)
//            } catch (e: Exception) {
//                Log.w("TrailsListViewModel", "Error updating favourite in database.", e)
//                // revert optimistic change on failure
//                _lipasTrails.update { list ->
//                    list.map { (if (it.id == id) it.copy(favourite = previous) else it) }
//                }
//            }
//        }
//    }

    /**
     * Update favourite to the database
     */
    private suspend fun addLipasTrailToFavourites(id: Long, favourite: Boolean) {
        lipasTrailDao.updateFavourite(id, favourite)
    }

}