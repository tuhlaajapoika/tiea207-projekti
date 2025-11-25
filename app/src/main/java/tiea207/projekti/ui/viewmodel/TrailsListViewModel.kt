package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao

/**
 * A ViewModel that handles the state of ListScreen.
 *
 * @param lipasTrailDao database interface
 */
class TrailsListViewModel(
    private val lipasTrailDao: LipasTrailDao
) : ViewModel() {

    // This is now the "source of truth" flow from the database
    private val databaseTrailsFlow: Flow<List<LipasTrail>> = lipasTrailDao.getAll()

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    private val _lipasTrails = MutableStateFlow<List<LipasTrail>>(emptyList())

    /** Observed list of Lipas trails for the UI. */
    val lipasTrails: StateFlow<List<LipasTrail>> = _lipasTrails.asStateFlow()

    /** Sorting keys supported by the UI. */
    enum class SortBy { NAME, LENGTH }

    init {
        // When the database is updated (prepopulation),
        // this flow will emit the new list, and _lipasTrails will be updated.
        viewModelScope.launch {
            try {
                databaseTrailsFlow.collect { trails ->
                    _lipasTrails.value = trails
                    Log.d("TrailsListViewModel", "Database updated. Got ${trails.size} trails.")
                }
            } catch (e: Exception) {
                Log.e("TrailsListViewModel", "Error loading trails from database.", e)
            }
        }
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
     * Update the favorite flag for Trail
     *
     * @param id the primary key of the row to update.
     * @param favourite the new value for the `favourite` column.
     */
    fun setFavourite(id: Long, favourite: Boolean) {
        val previous = _lipasTrails.value.firstOrNull { it.id == id }?.favourite

        if (previous == null) return

        // optimistic UI update
        _lipasTrails.update { list ->
            list.map { (if (it.id == id) it.copy(favourite = favourite) else it) as LipasTrail }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                addLipasTrailToFavourites(id, favourite)
            } catch (e: Exception) {
                Log.w("TrailsListViewModel", "Error updating favourite in database.", e)
                // revert optimistic change on failure
                _lipasTrails.update { list ->
                    list.map { (if (it.id == id) it.copy(favourite = previous) else it) as LipasTrail }
                }
            }
        }
    }

    /**
     * Update favourite to the database
     */
    private suspend fun addLipasTrailToFavourites(id: Long, favourite: Boolean) {
        lipasTrailDao.updateFavourite(id, favourite)
    }

}