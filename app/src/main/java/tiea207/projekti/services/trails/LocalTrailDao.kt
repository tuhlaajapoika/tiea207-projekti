package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalTrailDao {
    @Query("SELECT * FROM LocalTrail")
    fun getAll(): Flow<List<LocalTrail>>

    @Insert
    suspend fun insertAll(vararg localTrails: LocalTrail)

    @Delete
    suspend fun delete(localTrail: LocalTrail)

    suspend fun updateTrail(localTrail: LocalTrail, updatedTrail: LocalTrail) {
        delete(localTrail)
        insertAll(updatedTrail)
    }
}