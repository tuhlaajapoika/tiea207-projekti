package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val lipasTrails: StateFlow<List<LipasTrail>> = _lipasTrails.asStateFlow()

    // Load trails from DAO when the ViewModel is created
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
     * Partially update the `favourite` flag for a trail without loading the full entity.
     *
     * @param id the primary key of the row to update.
     * @param favourite the new value for the `favourite` column.
     */
    fun addToFavourites(id: Long, favourite: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            lipasTrailDao.updateFavourite(id, favourite)
        }
    }
}