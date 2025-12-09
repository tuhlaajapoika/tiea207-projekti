package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import androidx.sqlite.db.SimpleSQLiteQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.ui.components.navigation.TrailSource
import tiea207.projekti.utils.SortKeys

private const val LOG_TAG = "TrailsListViewModel"

/**
 * A ViewModel that handles the state of ListScreen.
 *
 * @param lipasTrailDao database interface
 */
class TrailsListViewModel(
    sharedViewModel: SharedViewModel,
    trailSource: TrailSource,
    private val lipasTrailDao: LipasTrailDao,
    private val localTrailDao: LocalTrailDao
) : ViewModel() {

    // Source which Trail type to process.
    private val _trailSource = MutableStateFlow(trailSource)

    // Pager configuration
    private val pagingConfig = PagingConfig(
        pageSize = 20, // How many items to load at a time.
        enablePlaceholders = false
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val onlyFavourites = MutableStateFlow(false)
    val sortKey = MutableStateFlow(SortKeys.NAME)
    val sortIsAscending = MutableStateFlow(true)

    init {
        Log.d(LOG_TAG, "ViewModel initialized. SOURCE: $trailSource")
    }

    /**
     * Creates flow of PagedData consisting of filtered trails.
     * Dynamic SQL queries are created based on used filters.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredTrails: Flow<PagingData<Trail>> =
        // Combine all filter states, including sorting
        combine(
            searchQuery,
            onlyFavourites,
            sortKey,
            sortIsAscending
        ) { query, onlyFav, sKey, isAsc ->
            // Create a tuple or data class of all filter parameters
            object {
                val query = query
                val onlyFav = onlyFav
                val sortKey = sKey
                val sortAsc = isAsc
            }
        }
            // Use flatMapLatest to create a new Pager whenever filters change
            .flatMapLatest { filters ->
                val sKey = filters.sortKey
                val isAsc = filters.sortAsc
                val q = filters.query.trim()

                // 1. Map your SortKeys enum to actual database column names
                val columnName = when (sKey) {
                    SortKeys.NAME -> "name"
                    SortKeys.LENGTH -> "CAST(json_extract(properties, '$.\"route-length-km\"') AS REAL)"
                    //SortKeys.DISTANCE -> "CAST(json_extract(properties, '$.\"route-length-km\"') AS REAL)"
                }
                val sortDirection = if (isAsc) "ASC" else "DESC"

                val tableName = when (_trailSource.value) {
                    TrailSource.LIPAS -> "LipasTrail"
                    TrailSource.LOCAL -> "LocalTrail"
                    else -> "LipasTrail" // Default
                }

                val args = mutableListOf<Any>()
                val whereClauses = mutableListOf<String>()

                if (q.isNotEmpty()) {
                    val likeQuery = "%$q%"

                    val searchParts = mutableListOf("name LIKE ?")
                    args.add(likeQuery) // Argument for name

                    searchParts.add("city_code IN (SELECT code FROM City WHERE name LIKE ?)")
                    args.add(likeQuery) // Argument for city name
                }

                if (filters.onlyFav) {
                    whereClauses.add("favourite = 1") // In SQLite, true is represented by 1
                }

                // Build the dynamic SQL query
                val sqlQuery = buildString {
                    append("SELECT * FROM $tableName")
                    if (whereClauses.isNotEmpty()) {
                        append(" WHERE ")
                        append(whereClauses.joinToString(" AND "))
                    }
                    append(" ORDER BY $columnName $sortDirection")
                }
                val simpleSQLiteQuery = SimpleSQLiteQuery(sqlQuery, args.toTypedArray())

                // 3. Create the Pager with the new sorted PagingSource
                Pager(pagingConfig) {
                    when (_trailSource.value) {
                        TrailSource.LIPAS -> lipasTrailDao.getAllPagedSorted(simpleSQLiteQuery)
                        TrailSource.LOCAL -> localTrailDao.getAllPagedSorted(simpleSQLiteQuery)
                        else -> throw IllegalArgumentException("Unsupported TrailSource")
                    }
                }.flow
                    .map { pagingData ->
                        pagingData.map { it as Trail }
                    }
            }
            .cachedIn(viewModelScope)  // Cache the final result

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
                when (_trailSource.value) {
                    TrailSource.LIPAS -> lipasTrailDao.updateFavourite(id, isFavourite)
                    TrailSource.LOCAL -> localTrailDao.updateFavourite(id, isFavourite)
                    TrailSource.ALL -> { /* Do nothing, use all trails */ }
                }
                // Directly call the DAO method to update the database.
                //lipasTrailDao.updateFavourite(id, isFavourite)
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error updating favourite status in database.", e)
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
//                Log.w(LOG_TAG, "Error updating favourite in database.", e)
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

    fun saveTrail(trail: Trail) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                when (trail) {
                    is LocalTrail -> localTrailDao.upsertAll(listOf(trail))
                    is LipasTrail -> {
                        // lipasTrailDao.update(trail)
                        Log.w(LOG_TAG, "Cannot edit LipasTrail from local DB via UI: ${trail.id}")
                    }

                    else -> throw Exception("Trail type not supported: ${trail::class}")
                }
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error saving trail.", e)
            }
        }
    }

    fun deleteTrail(trail: Trail) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                when (trail) {
                    is LocalTrail -> localTrailDao.delete(trail)
                    is LipasTrail -> Log.w(
                        LOG_TAG,
                        "Cannot delete LipasTrail from local DB via UI: ${trail.id}"
                    )

                    else -> throw Exception("Trail type not supported: ${trail::class}")
                }
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error deleting trail.", e)
            }
        }
    }
}