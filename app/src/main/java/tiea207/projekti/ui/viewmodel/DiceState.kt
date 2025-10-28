package tiea207.projekti.ui.viewmodel

import java.time.LocalDateTime

// Source: https://developer.android.com/topic/libraries/architecture/viewmodel#implement-viewmodel

/**
 * Test class for imitating user recorded trails.
 */
data class TestTrail(
    val uuid: Int? = null,
    val name: String,
    //val category: Category.TRAIL, // If we want to combine recorded trails with a certain LIPAS category (/v2/sports-site-categories/{type-code})
    val range: Double? = null,
    val creationDate: LocalDateTime, // NOTE: LocalDateTime.now() is supported on API 26 (Oreo) onwards only
    val lastEditDate: LocalDateTime? = null
)

//@RequiresApi(Build.VERSION_CODES.O)
//class TrailsListViewModel : ViewModel() {
//
//    // TODO: Use trail data passed from tiea207.projekti.services
//    // Expose screen UI state
//    private val _trails = MutableStateFlow<List<TestTrail>>(emptyList())
//    val trails: StateFlow<List<TestTrail>> = _trails.asStateFlow()
//
//    init {
//        loadTrails()
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    private fun loadTrails() {
//        _trails.value = List(5) { index ->
//            TestTrail(
//                uuid = index,
//                name = "Trail #$index",
//                range = (0..3000).random().toDouble(),
//                creationDate = LocalDateTime.now()
//            )
//        }
//    }
//
//    // Handle business logic
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun addNewTrail() {
//
//        // LocalDateTime.now() is supported only Android 8.0 onwards
//        //if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {}
//
//        _trails.update { currentState ->
//            currentState.copy(
//                uuid = UUID.randomUUID().hashCode(),
//                name = "Record #",
//                range = (0..1000).random(),
//                //creationDate = LocalDateTime.now(),
//                lastEditDate = LocalDateTime.now()
//            )
//        }
//    }
//}


data class DiceUiState(
    val firstDieValue: Int? = null,
    val secondDieValue: Int? = null,
    val numberOfRolls: Int = 0,
)