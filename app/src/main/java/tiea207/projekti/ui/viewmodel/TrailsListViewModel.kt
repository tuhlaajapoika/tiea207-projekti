package tiea207.projekti.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.ui.DiceState
import kotlin.random.Random

/**
 * A ViewModel that handles the state of ListScreen.
 *
 * @param lipasTrailDao database interface
 */
class TrailsListViewModel(
    private val lipasTrailDao: LipasTrailDao
) : ViewModel() {

    // Expose screen UI state
    private val _uiState = MutableStateFlow(DiceState())
    val uiState: StateFlow<DiceState> = _uiState.asStateFlow()
    val lipasTrails: List<LipasTrail> = emptyList()

    // Left as reference if something is needed during ViewModel init.
//    init {
//        // This init block runs ONCE when the ViewModel is created.
//    }

    // Handle business logic
    fun rollDice() {
        _uiState.update { currentState ->
            currentState.copy(
                firstDieValue = Random.nextInt(from = 1, until = 7),
                secondDieValue = Random.nextInt(from = 1, until = 7),
                numberOfRolls = currentState.numberOfRolls + 1,
            )
        }
    }
}
