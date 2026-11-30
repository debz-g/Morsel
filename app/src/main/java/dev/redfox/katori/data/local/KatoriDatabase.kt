package dev.redfox.katori.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntity::class, FoodLogEntity::class, DailyTargetEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class KatoriDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun dailyTargetDao(): DailyTargetDao

    companion object {
        const val NAME = "katori.db"

        /**
         * Existing installs keep their log. The known initial target is used as the baseline for
         * days already recorded; the first target edit adds a new row from that day onward.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `daily_targets` " +
                        "(`dateEpochDay` INTEGER NOT NULL, `targetKcal` INTEGER NOT NULL, PRIMARY KEY(`dateEpochDay`))"
                )
                db.execSQL("INSERT OR IGNORE INTO `daily_targets` (`dateEpochDay`, `targetKcal`) VALUES (0, 2155)")
            }
        }
    }
}
