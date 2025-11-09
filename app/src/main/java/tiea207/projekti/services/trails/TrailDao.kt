package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.DeleteTable
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TrailDao {
    @Query("SELECT * FROM trail")
    suspend fun getAll(): List<Trail>

    @Insert
    suspend fun insertAll(vararg trails: Trail)

    @Delete
    suspend fun delete(trail: Trail)
}