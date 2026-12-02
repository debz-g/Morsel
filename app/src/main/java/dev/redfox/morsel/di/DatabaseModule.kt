package dev.redfox.morsel.di

import android.content.ContentValues
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.redfox.morsel.data.local.DailyTargetDao
import dev.redfox.morsel.data.local.FoodDao
import dev.redfox.morsel.data.local.FoodLogDao
import dev.redfox.morsel.data.local.MorselDatabase
import dev.redfox.morsel.data.local.WorkoutLogDao
import dev.redfox.morsel.data.seed.FoodSeed
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MorselDatabase =
        Room.databaseBuilder(context, MorselDatabase::class.java, MorselDatabase.NAME)
            .addMigrations(
                MorselDatabase.MIGRATION_1_2,
                MorselDatabase.MIGRATION_2_3,
                MorselDatabase.MIGRATION_3_4,
                MorselDatabase.MIGRATION_4_5,
            )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    FoodSeed.foods.forEach { seed ->
                        db.insert(
                            "foods",
                            android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE,
                            ContentValues().apply {
                                put("name", seed.name)
                                put("localName", seed.localName)
                                put("category", seed.category.name)
                                put("servingLabel", seed.servingLabel)
                                put("kcal", seed.kcal)
                                put("source", seed.source)
                                put("isEstimate", if (seed.isEstimate) 1 else 0)
                                if (seed.barcode == null) putNull("barcode") else put("barcode", seed.barcode)
                                put("isCustom", 0)
                                put("searchTerms", seed.searchTerms)
                                put("createdAt", System.currentTimeMillis())
                            },
                        )
                    }
                }
            })
            .build()

    @Provides
    fun provideFoodDao(database: MorselDatabase): FoodDao = database.foodDao()

    @Provides
    fun provideFoodLogDao(database: MorselDatabase): FoodLogDao = database.foodLogDao()

    @Provides
    fun provideDailyTargetDao(database: MorselDatabase): DailyTargetDao = database.dailyTargetDao()

    @Provides
    fun provideWorkoutLogDao(database: MorselDatabase): WorkoutLogDao = database.workoutLogDao()
}
