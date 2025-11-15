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
import tiea207.projekti.services.trails.TrailFactory
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first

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

            val trail = TrailFactory.createLocalTrail(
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

            val trail = TrailFactory.createLocalTrail(
                "test_trail",
                0.0,
                Geometry(),
                "User",
                id = 0
            )

            localTrailDao.insertAll(trail)
            localTrailDao.updateTrail(
                trail,
                TrailFactory.createLocalTrail("new_trail", 0.0, Geometry())
            )
            val listOfTrails: List<LocalTrail> = localTrailDao.getAll().first()

            assertThat(listOfTrails.size, equalTo(1))
            assertThat(listOfTrails[0].name, equalTo("new_trail"))
            assertThat(listOfTrails[0].owner, equalTo("User"))
        }

    }
}