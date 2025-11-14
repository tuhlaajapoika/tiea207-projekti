package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LipasTrailDao {
    @Query("SELECT * FROM LipasTrail")
    fun getAll(): Flow<List<LipasTrail>>

    @Query("SELECT COUNT(*) FROM LipasTrail")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(vararg lipasTrails: LipasTrail)
}