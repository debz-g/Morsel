package dev.redfox.morsel.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntity::class, FoodLogEntity::class, DailyTargetEntity::class, WorkoutLogEntity::class],
    version = 5,
    exportSchema = true,
)
abstract class MorselDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun dailyTargetDao(): DailyTargetDao
    abstract fun workoutLogDao(): WorkoutLogDao

    companion object {
        // Kept from the first build so the existing install updates in place.
        const val NAME = "katori.db"

        /**
         * Existing installs keep their log. The known initial target is used as the baseline for
         * days already recorded; the first target edit adds a new row from that day onward.
         */
        /** Breakfast is no longer a meal; old entries become snacks. */
        /** Imported library rows get a stable key so a re-import is idempotent. */
        /** Exercise tab: one row per day of circuit rounds and walking minutes. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workout_logs` " +
                        "(`dateEpochDay` INTEGER NOT NULL, `rounds` INTEGER NOT NULL, `walkMinutes` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`dateEpochDay`))"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE foods ADD COLUMN sourceKey TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_foods_sourceKey ON foods (sourceKey)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE food_logs SET meal = 'SNACKS' WHERE meal = 'BREAKFAST'")
            }
        }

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
