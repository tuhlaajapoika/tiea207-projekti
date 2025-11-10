package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LipasTrailDao {
    @Query("SELECT * FROM LipasTrail")
    suspend fun getAll(): List<LipasTrail>

    @Insert
    suspend fun insertAll(vararg lipasTrails: LipasTrail)

    @Delete
    suspend fun delete(lipasTrail: LipasTrail)
}