package tiea207.projekti

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.matcher.ViewMatchers.assertThat
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.io.IOException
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
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Properties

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

    }
}