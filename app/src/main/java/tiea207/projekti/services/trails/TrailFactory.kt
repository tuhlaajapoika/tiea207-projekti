package tiea207.projekti.services.trails

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import tiea207.projekti.services.TestDatabase

// Class contain method to create Trails
abstract class TrailFactory {
    public fun createTrail(
        name: String,
        routeLength: Double = 0.0,
        coordinates: List<List<Double>>,
        owner: String = "User",
        id: Long,
    ) {

    }
}