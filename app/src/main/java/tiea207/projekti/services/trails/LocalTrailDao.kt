package tiea207.projekti.services.trails

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.room.Upsert
import androidx.sqlite.db.SimpleSQLiteQuery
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

    @Query("SELECT * FROM LocalTrail")
    fun getAllPaged(): PagingSource<Int, LocalTrail>

    @RawQuery(observedEntities = [LocalTrail::class])
    fun getAllPagedSorted(query: SimpleSQLiteQuery): PagingSource<Int, LocalTrail>

    /**
     * Returns a simple list of all local trails matching a query.
     * Used by the CombinedTrailsPagingSource.
     */
    @Query(
        """
            SELECT * FROM LocalTrail WHERE name LIKE '%' || :query || '%' OR
                city_code IN (SELECT code FROM City WHERE name LIKE '%' || :query || '%')
            """
    )
    suspend fun getAllMatchingQuery(query: String): List<LocalTrail>

    /**
     * Count all rows in the `LocalTrail` table.
     *
     * @return the number of stored trails.
     */
    @Query("SELECT COUNT(*) FROM LocalTrail")
    suspend fun count(): Int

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
     * Inserts or updates one or more LocalTrail entities. Recommended for most "save" operations.
     * - Updates if a LocalTrail with the same primary key (`id`) already exists.
     * - Inserts a new one if no such trail exists.
     *
     * @param localTrails A list of LocalTrail entities to insert or update.
     */
    @Upsert
    suspend fun upsertAll(localTrails: List<LocalTrail>)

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
     * @param updatedTrail the new trail that replaces the existing one (matches the trail by id)
     */
    @Update
    suspend fun updateTrail(updatedTrail: LocalTrail)

    /**
     * Partially update the `favourite` flag for a trail without loading the full entity.
     *
     * @param id the primary key of the row to update.
     * @param favourite the new value for the `favourite` column.
     */
    @Query("UPDATE LocalTrail SET favourite = :favourite WHERE id = :id")
    suspend fun updateFavourite(id: Long, favourite: Boolean)
}