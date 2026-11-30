package dev.redfox.katori.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTargetDao {
    @Query("SELECT * FROM daily_targets ORDER BY dateEpochDay")
    fun observeAll(): Flow<List<DailyTargetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(target: DailyTargetEntity)
}
