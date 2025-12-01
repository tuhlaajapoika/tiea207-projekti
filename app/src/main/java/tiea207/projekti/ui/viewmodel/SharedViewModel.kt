package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import tiea207.projekti.services.trails.Trail

/**
 * A ViewModel that can be used to share data between multiple destinations in the app.
 */
class SharedViewModel : ViewModel() {

    private val _selectedTrail = MutableStateFlow<Trail?>(null)
    val selectedTrail = _selectedTrail.asStateFlow()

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