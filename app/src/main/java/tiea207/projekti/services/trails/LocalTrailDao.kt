package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LocalTrailDao {
    @Query("SELECT * FROM LocalTrail")
    suspend fun getAll(): List<LocalTrail>

    @Insert
    suspend fun insertAll(vararg localTrails: LocalTrail)

    @Delete
    suspend fun delete(lipasTrail: LocalTrail)

    suspend fun updateTrail(lipasTrail: LocalTrail, updatedTrail: LocalTrail) {
        delete(lipasTrail)
        insertAll(updatedTrail)
    }
}