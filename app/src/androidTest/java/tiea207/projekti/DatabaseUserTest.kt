package tiea207.projekti

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import tiea207.projekti.services.users.AppDatabase
import tiea207.projekti.services.users.User

@RunWith(AndroidJUnit4::class)
class DatabaseUserTest {

    @Test
    fun userDatabaseTest() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        val db = Room.databaseBuilder(
            appContext,
            AppDatabase::class.java, "users_test"
        ).build()

        val userDao = db.userDao()
        userDao.insertAll(User(1, "First", "Last"))

        val users: List<User> = userDao.getAll()
        assertEquals(users[0], User(1, "First", "Last"))
    }

}