package dev.redfox.katori.di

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
import dev.redfox.katori.data.local.DailyTargetDao
import dev.redfox.katori.data.local.FoodDao
import dev.redfox.katori.data.local.FoodLogDao
import dev.redfox.katori.data.local.KatoriDatabase
import dev.redfox.katori.data.seed.FoodSeed
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KatoriDatabase =
        Room.databaseBuilder(context, KatoriDatabase::class.java, KatoriDatabase.NAME)
            .addMigrations(KatoriDatabase.MIGRATION_1_2)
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
    fun provideFoodDao(database: KatoriDatabase): FoodDao = database.foodDao()

    @Provides
    fun provideFoodLogDao(database: KatoriDatabase): FoodLogDao = database.foodLogDao()

    @Provides
    fun provideDailyTargetDao(database: KatoriDatabase): DailyTargetDao = database.dailyTargetDao()
}
