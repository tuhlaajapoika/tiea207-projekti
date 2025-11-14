package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.mockito.internal.matchers.Null

@Dao
interface LipasTrailDao {
    @Query("SELECT * FROM LipasTrail")
    fun getAll(): Flow<List<LipasTrail>>

    @Insert
    suspend fun insertAll(vararg lipasTrails: LipasTrail)
}