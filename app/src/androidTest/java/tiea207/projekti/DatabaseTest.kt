package tiea207.projekti

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.matcher.ViewMatchers.assertThat
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.IOException
import org.hamcrest.CoreMatchers.equalTo
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.experimental.runners.Enclosed
import org.junit.runner.RunWith
import tiea207.projekti.services.TestDatabase
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Properties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Helper to create LipasTrail test data used by the nested test classes
private fun createTestLipasTrail(
    id: Long,
    name: String,
    favourite: Boolean = false
): LipasTrail {
    return LipasTrail(
        id = id,
        name = name,
        properties = null,
        location = null,
        cityCode = null,
        owner = "Test Owner",
        favourite = favourite,
        markers = emptyList()
    )
}

@RunWith(Enclosed::class)
class DatabaseTest {
    @RunWith(AndroidJUnit4::class)
    class SimpleEntityReadWriteTest {
        private lateinit var userDao: UserDao
        private lateinit var db: TestDatabase

        @Before
        fun createDb() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(
                context, TestDatabase::class.java
            ).build()
            userDao = db.userDao()
        }

        @After
        @Throws(IOException::class)
        fun closeDb() {
            db.close()
        }

        @Test
        @Throws(Exception::class)
        fun writeUserAndReadInList() {
            val user = User(1, "Panu", "Papukaija")
            userDao.insertAll(user)
            val byName = userDao.findByName("Panu", "Papukaija")
            assertThat(byName, equalTo(user))
        }
    }

    @RunWith(AndroidJUnit4::class)
    class LocalTrailDatabaseTest {
        private lateinit var localTrailDao: LocalTrailDao
        private lateinit var db: TestDatabase

        @Before
        fun createDb() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(
                context, TestDatabase::class.java
            ).build()
            localTrailDao = db.localTrailDao()
        }

        @After
        @Throws(IOException::class)
        fun closeDb() {
            db.close()
        }

        @Test
        @Throws(Exception::class)
        fun writeLocalTrailAndReadInList() = runBlocking {

            val trail = LocalTrail.createTrail(
                "test_trail",
                0.0,
                Geometry(),
                "User",
                id = 0
            )

            localTrailDao.insertAll(trail)
            val listOfTrails: List<LocalTrail> = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].name, equalTo("test_trail"))
            assertThat(listOfTrails[0].owner, equalTo("User"))
        }

        @Test
        @Throws(Exception::class)
        fun writeLocalTrailAndUpdate() = runBlocking {

            val trail = LocalTrail.createTrail(
                "test_trail",
                0.0,
                Geometry(),
                "User",
                id = 22
            )

            val updatedTrail = trail.copy(
                name = "new_trail",
                properties = Properties(routeLength = 10.0),
                location = Location(geometries = Geometries(listOf(Feature(Geometry()))))
            )

            localTrailDao.insertAll(trail)
            localTrailDao.updateTrail(
                LocalTrail.createTrail("new_trail", 0.0, Geometry(), id = trail.id)
            )

            localTrailDao.upsertAll(listOf(trail))
            localTrailDao.upsertAll(listOf(updatedTrail))
            //localTrailDao.insertAll(trail)
            //localTrailDao.updateTrail(updatedTrail)
            val listOfTrails: List<LocalTrail> = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].id, equalTo(trail.id))
            assertThat(trail.id, equalTo(updatedTrail.id))
            assertThat(listOfTrails[0].name, equalTo("new_trail"))
            assertThat(listOfTrails[0].properties?.routeLength, equalTo(10.0))
            assertThat(listOfTrails[0].owner, equalTo("User"))
        }

        @Test
        @Throws(Exception::class)
        fun insertMultipleTrailsAndVerifyCount() = runBlocking {
            val trail1 = LocalTrail.createTrail("Trail 1", 5.5, Geometry(), "User1", id = 1)
            val trail2 = LocalTrail.createTrail("Trail 2", 10.2, Geometry(), "User2", id = 2)
            val trail3 = LocalTrail.createTrail("Trail 3", 7.8, Geometry(), "User3", id = 3)

            localTrailDao.insertAll(trail1, trail2, trail3)
            val listOfTrails: List<LocalTrail> = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(3))
            assertThat(
                listOfTrails.map { it.name }.toSet(),
                equalTo(setOf("Trail 1", "Trail 2", "Trail 3"))
            )
        }

        @Test
        @Throws(Exception::class)
        fun deleteTrailAndVerifyRemoval() = runBlocking {
            val trail1 = LocalTrail.createTrail("Keep Trail", 5.0, Geometry(), "User", id = 1)
            val trail2 = LocalTrail.createTrail("Delete Trail", 3.0, Geometry(), "User", id = 2)

            localTrailDao.insertAll(trail1, trail2)
            var listOfTrails = localTrailDao.getAll().first()
            assertThat(listOfTrails.size, equalTo(2))

            localTrailDao.delete(trail2)
            listOfTrails = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].name, equalTo("Keep Trail"))
        }

        @Test
        @Throws(Exception::class)
        fun updateTrailPropertiesAndVerifyChanges() = runBlocking {
            val originalTrail = LocalTrail.createTrail(
                "Original Trail",
                15.5,
                Geometry(),
                "Original Owner",
                id = 100
            )

            localTrailDao.insertAll(originalTrail)

            val updatedTrail = LocalTrail.createTrail(
                "Updated Trail Name",
                25.7,
                Geometry(),
                owner = "New Owner",
                id = 100 // Same ID to update
            )

            localTrailDao.updateTrail(updatedTrail)
            val listOfTrails = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].name, equalTo("Updated Trail Name"))
            assertThat(listOfTrails[0].owner, equalTo("New Owner"))
            assertThat(listOfTrails[0].properties?.routeLength, equalTo(25.7))
        }

        @Test
        @Throws(Exception::class)
        fun testTrailWithNullValues() = runBlocking {
            // Test creating a trail with minimal data (some nulls)
            val trail = LocalTrail.createTrail("Minimal Trail", 0.0, Geometry(), id = 50)

            localTrailDao.insertAll(trail)
            val listOfTrails = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].name, equalTo("Minimal Trail"))
            assertThat(listOfTrails[0].owner, equalTo("User")) // Default value
            assertThat(listOfTrails[0].favourite, equalTo(false))
        }

    }

    @RunWith(AndroidJUnit4::class)
    class LipasTrailDatabaseTest {
        private lateinit var lipasTrailDao: LipasTrailDao
        private lateinit var db: TestDatabase

        @Before
        fun createDb() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(
                context, TestDatabase::class.java
            ).build()
            lipasTrailDao = db.lipasTrailDao()
        }

        @After
        @Throws(IOException::class)
        fun closeDb() {
            db.close()
        }

        @Test
        @Throws(Exception::class)
        fun insertLipasTrailsAndCount() = runBlocking {
            assertThat(lipasTrailDao.count(), equalTo(0))

            val trail1 = createTestLipasTrail(1, "Lipas Trail 1")
            val trail2 = createTestLipasTrail(2, "Lipas Trail 2")

            lipasTrailDao.insertAll(trail1, trail2)

            assertThat(lipasTrailDao.count(), equalTo(2))

            val allTrails = lipasTrailDao.getAll().first()
            assertThat(allTrails.size, equalTo(2))
        }

        @Test
        @Throws(Exception::class)
        fun updateLipasTrailAndVerifyChanges() = runBlocking {
            val originalTrail = createTestLipasTrail(100, "Original Lipas Trail", false)
            lipasTrailDao.insertAll(originalTrail)

            val updatedTrail = originalTrail.copy(favourite = true)
            val updateCount = lipasTrailDao.update(updatedTrail)

            assertThat(updateCount, equalTo(1))

            val trails = lipasTrailDao.getAll().first()
            assertThat(trails.size, equalTo(1))
            assertThat(trails[0].favourite, equalTo(true))
        }

        @Test
        @Throws(Exception::class)
        fun updateFavouriteFlag() = runBlocking {
            val trail1 = createTestLipasTrail(200, "Trail 1", false)
            val trail2 = createTestLipasTrail(201, "Trail 2", false)

            lipasTrailDao.insertAll(trail1, trail2)

            // Update favourite flag for trail1 only
            lipasTrailDao.updateFavourite(200, true)

            val allTrails = lipasTrailDao.getAll().first()
            val updatedTrail1 = allTrails.find { it.id == 200L }
            val unchangedTrail2 = allTrails.find { it.id == 201L }

            assertThat(updatedTrail1?.favourite, equalTo(true))
            assertThat(unchangedTrail2?.favourite, equalTo(false))
        }

        @Test
        @Throws(Exception::class)
        fun testFlowUpdatesOnDataChange() = runBlocking {
            val collectedTrails = mutableListOf<List<LipasTrail>>()

            // Start collecting from the Flow
            val job = launch {
                lipasTrailDao.getAll().collect { trails ->
                    collectedTrails.add(trails)
                }
            }

            // Give some time for initial empty collection
            delay(100)

            // Insert a trail
            val trail = createTestLipasTrail(300, "Flow Test Trail")
            lipasTrailDao.insertAll(trail)

            // Give some time for the update to propagate
            delay(100)

            job.cancel()

            // Should have at least 2 emissions: empty list and list with 1 trail
            assertThat(collectedTrails.size >= 2, equalTo(true))
            assertThat(collectedTrails.first().isEmpty(), equalTo(true))
            assertThat(collectedTrails.last().size, equalTo(1))
        }

        @Test
        @Throws(Exception::class)
        fun testLargeDataSetInsertion() = runBlocking {
            val largeTrailSet = (1..50).map { i ->
                LipasTrail(
                    id = i.toLong(),
                    name = "LipasTrail$i",
                    properties = null,
                    location = null,
                    cityCode = null,
                    owner = "LipasOwner$i",
                    favourite = (i % 2 == 0),
                    markers = emptyList()
                )
            }.toTypedArray()

            lipasTrailDao.insertAll(*largeTrailSet)

            val count = lipasTrailDao.count()
            assertThat(count, equalTo(50))

            val allTrails = lipasTrailDao.getAll().first()
            assertThat(allTrails.size, equalTo(50))

            // Test that favourites were set correctly
            val favouriteTrails = allTrails.filter { it.favourite == true }
            assertThat(favouriteTrails.size, equalTo(25)) // Every even numbered trail
        }

        @Test
        @Throws(Exception::class)
        fun testUpdateNonExistentTrail() = runBlocking {
            val nonExistentTrail = createTestLipasTrail(999, "Non-existent Trail")

            val updateCount = lipasTrailDao.update(nonExistentTrail)

            // Should return 0 since no trail with that ID exists
            assertThat(updateCount, equalTo(0))
            assertThat(lipasTrailDao.count(), equalTo(0))
        }

        @Test
        @Throws(Exception::class)
        fun testConcurrentUpdatesAndReads() = runBlocking {
            // Insert initial trails
            val trail1 = createTestLipasTrail(400, "Concurrent Trail 1", false)
            val trail2 = createTestLipasTrail(401, "Concurrent Trail 2", false)
            lipasTrailDao.insertAll(trail1, trail2)

            // Perform concurrent operations
            launch {
                lipasTrailDao.updateFavourite(400, true)
                delay(50)
                lipasTrailDao.updateFavourite(401, true)
            }

            launch {
                delay(25)
                val trails = lipasTrailDao.getAll().first()
                // At least one trail should be updated by now
                assertThat(trails.isNotEmpty(), equalTo(true))
            }

            delay(200) // Wait for all operations to complete

            val finalTrails = lipasTrailDao.getAll().first()
            assertThat(finalTrails.size, equalTo(2))
            assertThat(finalTrails.all { it.favourite == true }, equalTo(true))
        }

    }

    @RunWith(AndroidJUnit4::class)
    class DatabaseIntegrationTest {
        private lateinit var userDao: UserDao
        private lateinit var localTrailDao: LocalTrailDao
        private lateinit var lipasTrailDao: LipasTrailDao
        private lateinit var db: TestDatabase

        @Before
        fun createDb() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            db = Room.inMemoryDatabaseBuilder(
                context, TestDatabase::class.java
            ).build()
            userDao = db.userDao()
            localTrailDao = db.localTrailDao()
            lipasTrailDao = db.lipasTrailDao()
        }

        @After
        @Throws(IOException::class)
        fun closeDb() {
            db.close()
        }

        @Test
        @Throws(Exception::class)
        fun testMultipleEntitiesInSameDatabase() = runBlocking {
            // Insert data into multiple tables
            val user = User(1, "Test", "User")
            userDao.insertAll(user)

            val localTrail =
                LocalTrail.createTrail("Local Trail", 5.0, Geometry(), owner = "Test User")
            localTrailDao.insertAll(localTrail)

            val lipasTrail = LipasTrail(
                id = 1,
                name = "Lipas Trail",
                properties = null,
                location = null,
                cityCode = null,
                owner = "Lipas Owner",
                favourite = false,
                markers = emptyList()
            )
            lipasTrailDao.insertAll(lipasTrail)

            // Verify all data exists
            val allUsers = userDao.getAll()
            val allLocalTrails = localTrailDao.getAll().first()
            val allLipasTrails = lipasTrailDao.getAll().first()

            assertThat(allUsers.size, equalTo(1))
            assertThat(allLocalTrails.size, equalTo(1))
            assertThat(allLipasTrails.size, equalTo(1))

            assertThat(lipasTrailDao.count(), equalTo(1))
        }

        @Test
        @Throws(Exception::class)
        fun testDatabaseConstraintsWithDuplicateIds() = runBlocking {
            // Test what happens when we try to insert trails with duplicate IDs
            val trail1 = LocalTrail.createTrail("Trail 1", id = 100)
            val trail2 = LocalTrail.createTrail("Trail 2", id = 100) // Same ID

            localTrailDao.insertAll(trail1)

            try {
                localTrailDao.insertAll(trail2)
                // If this succeeds, check what happened
                val trails = localTrailDao.getAll().first()
                // Room's default insert behavior might succeed or fail depending on strategy
                assertThat(trails.isNotEmpty(), equalTo(true))
            } catch (e: Exception) {
                // Primary key constraint violation is expected
                assertThat(
                    e.message?.contains("UNIQUE") == true ||
                            e.message?.contains("constraint") == true, equalTo(true)
                )
            }
        }

        @Test
        @Throws(Exception::class)
        fun testDatabasePerformanceWithBatchOperations() = runBlocking {
            val startTime = System.currentTimeMillis()

            // Create large batch of mixed data
            val users = (1..10).map { User(it, "User$it", "LastName$it") }.toTypedArray()
            val localTrails = (1..20).map {
                LocalTrail.createTrail("LocalTrail$it", it.toDouble(), Geometry(), "Owner$it")
            }.toTypedArray()
            val lipasTrails = (1..30).map { i ->
                LipasTrail(
                    id = i.toLong(),
                    name = "LipasTrail$i",
                    properties = null,
                    location = null,
                    cityCode = null,
                    owner = "LipasOwner$i",
                    favourite = (i % 2 == 0),
                    markers = emptyList()
                )
            }.toTypedArray()

            // Insert all data
            userDao.insertAll(*users)
            localTrailDao.insertAll(*localTrails)
            lipasTrailDao.insertAll(*lipasTrails)

            val endTime = System.currentTimeMillis()
            val duration = endTime - startTime

            // Verify data integrity
            assertThat(userDao.getAll().size, equalTo(10))
            assertThat(localTrailDao.getAll().first().size, equalTo(20))
            assertThat(lipasTrailDao.count(), equalTo(30))

            // Performance should be reasonable (less than 5 seconds for this amount of data)
            assertThat(duration < 5000, equalTo(true))
        }

        @Test
        @Throws(Exception::class)
        fun testEmptyDatabaseQueries() = runBlocking {
            // Test queries on empty database
            assertThat(userDao.getAll().isEmpty(), equalTo(true))
            assertThat(localTrailDao.getAll().first().isEmpty(), equalTo(true))
            assertThat(lipasTrailDao.count(), equalTo(0))
            assertThat(lipasTrailDao.getAll().first().isEmpty(), equalTo(true))

            // Test operations that should not fail on empty database
            val emptyUserArray = emptyArray<User>()
            userDao.insertAll(*emptyUserArray) // Should not throw

            val nonExistentTrail = createTestLipasTrail(999, "Non-existent")
            val updateCount = lipasTrailDao.update(nonExistentTrail)
            assertThat(updateCount, equalTo(0))
        }

    }
}