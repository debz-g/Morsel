package dev.redfox.katori.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FoodEntity::class, FoodLogEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class KatoriDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun foodLogDao(): FoodLogDao

    companion object {
        const val NAME = "katori.db"
    }
}
