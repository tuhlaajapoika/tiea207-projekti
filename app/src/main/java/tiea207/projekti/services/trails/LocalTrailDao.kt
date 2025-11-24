package tiea207.projekti.services.trails

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for LocalTrail entities stored in the local Room database.
 *
 * Provides methods to observe all stored trails, insert new trails, delete
 * existing ones, and a default update implementation that replaces a trail.
 */
@Dao
interface LocalTrailDao {
    /**
     * Returns a cold Flow that emits the list of all LocalTrail rows in the database.
     *
     * The emitted lists will update automatically when the underlying data changes.
     */
    @Query("SELECT * FROM LocalTrail")
    fun getAll(): Flow<List<LocalTrail>>

    /**
     * Inserts one or more LocalTrail entities into the database.
     *
     * This is a suspending function and should be called from a coroutine. The
     * vararg parameter allows inserting multiple trails in a single call.
     *
     * @param localTrails the trails to insert
     */
    @Insert
    suspend fun insertAll(vararg localTrails: LocalTrail)

    /**
     * Deletes the given LocalTrail from the database.
     *
     * This is a suspending function and should be called from a coroutine.
     * @param localTrail the trail to delete
     */
    @Delete
    suspend fun delete(localTrail: LocalTrail)

    /**
     * Updates an existing trail by deleting the old entry and inserting the updated one.
     *
     * The default implementation composes `delete` and `insertAll` and therefore
     * should be called from a coroutine.
     *
     * @param localTrail the existing trail to remove
     * @param updatedTrail the new trail that replaces the existing one
     */
    suspend fun updateTrail(localTrail: LocalTrail, updatedTrail: LocalTrail) {
        delete(localTrail)
        insertAll(updatedTrail)
    }
}