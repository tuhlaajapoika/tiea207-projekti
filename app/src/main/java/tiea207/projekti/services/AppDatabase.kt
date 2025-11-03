package tiea207.projekti.services

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import tiea207.projekti.services.trails.TrailDao
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao

@Database(entities = [Trail::class, User::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trailDao(): TrailDao
    abstract fun userDao(): UserDao
}