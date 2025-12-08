package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.navigation.TrailSource
import tiea207.projekti.ui.state.FilterState
import tiea207.projekti.utils.SortKeys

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

    // Source which Trail type to process.
    val trailSource = MutableStateFlow(TrailSource.ALL)

    // This is now the "source of truth" flow from the database
    private val databaseLipasTrailsFlow: Flow<List<LipasTrail>> = lipasTrailDao.getAll()
    private val databaseLocalTrailsFlow: Flow<List<LocalTrail>> = localTrailDao.getAll()
    private val databaseCitiesFlow: Flow<List<City>> = cityDao.getAll()

    // Used as a workaround for over five combined flows
    private val _filterState = MutableStateFlow(FilterState())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val onlyFavourites = MutableStateFlow(false)
    val sortKey = MutableStateFlow(SortKeys.NAME)
    val sortIsAscending = MutableStateFlow(true)

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    // private val _lipasTrails = MutableStateFlow<List<LipasTrail>>(emptyList())
    // val lipasTrails: StateFlow<List<LipasTrail>> = _lipasTrails.asStateFlow()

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

    init {
        Log.d("TrailsListViewModel", "ViewModel initialized.")
        //Log.d("TrailsListViewModel", "SOURCE: ${trailSource.value}") // init has ALL as source, change is done via UI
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
                when (trailSource.value) {
                    TrailSource.LIPAS -> lipasTrailDao.updateFavourite(id, isFavourite)
                    TrailSource.LOCAL -> localTrailDao.updateFavourite(id, isFavourite)
                    TrailSource.ALL -> { /* Do nothing, use all trails */ }
                }
                // Directly call the DAO method to update the database.
                //lipasTrailDao.updateFavourite(id, isFavourite)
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

    fun favouritesToggle(value: Boolean) {
        onlyFavourites.value = value
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // New: filtered and sorted view of all trails based on search, favourites and sort settings
    /**
     * Public StateFlow that emits the list of trails filtered by the search query,
     * filtered for favourites if requested, and sorted according to the selected
     * sort key and direction.
     */
    val filteredTrails: StateFlow<List<Trail>> =
        combine(
            allTrails,
            searchQuery,
            onlyFavourites,
            sortKey,
            sortIsAscending
        ) { trails, query, onlyFav, sortKey, ascending ->
            FilterState(
                allTrails = trails,
                query = query,
                onlyFavourites = onlyFav,
                sortKey = sortKey,
                isAscending = ascending
            )
        }
            .combine(trailSource) { filterState, source ->
                val trails = filterState.allTrails
                val query = filterState.query
                val onlyFav = filterState.onlyFavourites
                val sKey = filterState.sortKey
                val ascending = filterState.isAscending

                var result: List<Trail> = trails

                when (source) {
                    TrailSource.LIPAS -> result = result.filterIsInstance<LipasTrail>()
                    TrailSource.LOCAL -> result = result.filterIsInstance<LocalTrail>()
                    TrailSource.ALL -> { /* Do nothing, use all trails */ }
                }

                val q = query.trim().lowercase()
                if (q.isNotEmpty()) {
                    result = result.filter { trail ->
                        val name = trail.name?.lowercase() ?: ""
                        val owner = trail.owner?.lowercase() ?: ""
                        name.contains(q) || owner.contains(q)
                    }
                }

                if (onlyFav) {
                    result = result.filter { it.favourite == true }
                }

                val comparator = when (sKey) {
                    SortKeys.NAME -> compareBy<Trail> { it.name?.lowercase() ?: "" }
                    SortKeys.LENGTH -> compareBy<Trail> { it.properties?.routeLength ?: 0.0 }
                    SortKeys.DISTANCE -> compareBy<Trail> { it.properties?.routeLength ?: 0.0 }
                }

                result =
                    if (ascending) result.sortedWith(comparator) else result.sortedWith(comparator.reversed())

            result
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveTrail(trail: Trail) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                when (trail) {
                    is LocalTrail -> localTrailDao.upsertAll(listOf(trail))
                    is LipasTrail -> {
                        // lipasTrailDao.update(trail)
                        Log.w(
                            "TrailsListViewModel",
                            "Cannot edit LipasTrail from local DB via UI: ${trail.id}"
                        )
                    }

                    else -> Log.w(
                        "TrailsListViewModel",
                        "Attempted to save unknown Trail subtype: ${trail::class}"
                    )
                }
            } catch (e: Exception) {
                Log.e("TrailsListViewModel", "Error saving trail", e)
            }
        }
    }

    fun deleteTrail(trail: Trail) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                when (trail) {
                    is LocalTrail -> localTrailDao.delete(trail)
                    is LipasTrail -> Log.w(
                        "TrailsListViewModel",
                        "Cannot delete LipasTrail from local DB via UI: ${trail.id}"
                    )

                    else -> Log.w(
                        "TrailsListViewModel",
                        "Attempted to delete unknown Trail subtype: ${trail::class}"
                    )
                }
            } catch (e: Exception) {
                Log.e("TrailsListViewModel", "Error deleting trail", e)
            }
        }
    }
}