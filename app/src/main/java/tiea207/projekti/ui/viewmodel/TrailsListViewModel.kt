package tiea207.projekti.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    // Expose Lipas trails as a StateFlow so UI can collect and display names
    private val _lipasTrails = MutableStateFlow<List<LipasTrail>>(emptyList())
    val lipasTrails: StateFlow<List<LipasTrail>> = _lipasTrails.asStateFlow()

    // Load trails from DAO when the ViewModel is created
    init {
        viewModelScope.launch {
            try {
                val items = lipasTrailDao.getAll()
                _lipasTrails.value = items
            } catch (e: Exception) {
                Log.e("TrailsListViewModel", "Error loading trails", e)
            }
        }
    }
}
