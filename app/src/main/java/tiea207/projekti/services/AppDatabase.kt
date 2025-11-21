package tiea207.projekti.services

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao

@Database(
    entities = [LipasTrail::class, LocalTrail::class, User::class],
    version = 1,
    exportSchema = true // true by default
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lipasTrailDao(): LipasTrailDao
    abstract fun localTrailDao(): LocalTrailDao
    abstract fun userDao(): UserDao
}