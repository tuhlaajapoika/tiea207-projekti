package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for LipasTrail entities.
 *
 * Provides methods to observe all stored trails, count stored rows, and insert new trails.
 */
@Dao
interface LipasTrailDao {
    /**
     * Returns a Flow that emits the list of all LipasTrail rows in the database.
     *
     * lists will update automatically when the underlying data changes.
     */
    @Query("SELECT * FROM LipasTrail")
    fun getAll(): Flow<List<LipasTrail>>

    /**
     * Returns the number of LipasTrail rows in the database.
     *
     * This is a suspending function and should be called from a coroutine or another
     * suspending context.
     */
    @Query("SELECT COUNT(*) FROM LipasTrail")
    suspend fun count(): Int

    /**
     * Inserts one or more LipasTrail entities into the database.
     *
     * This is a suspending function and should be called from a coroutine. The
     * vararg parameter lets callers insert multiple trails at once.
     */
    @Insert
    suspend fun insertAll(vararg lipasTrails: LipasTrail)


}