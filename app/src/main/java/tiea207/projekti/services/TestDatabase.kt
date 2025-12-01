package tiea207.projekti.services

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import tiea207.projekti.services.cities.City
import tiea207.projekti.services.cities.CityDao
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LipasTrailDao
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.LocalTrailDao
import tiea207.projekti.services.users.User
import tiea207.projekti.services.users.UserDao

@Database(
    version = 2,
    entities = [LipasTrail::class, LocalTrail::class, User::class, City::class],
    exportSchema = true, // Explicitly set eventhough it's the default
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
@TypeConverters(Converters::class)
abstract class TestDatabase : RoomDatabase() {
    abstract fun lipasTrailDao(): LipasTrailDao
    abstract fun localTrailDao(): LocalTrailDao
    abstract fun userDao(): UserDao
    abstract fun cityDao(): CityDao
}