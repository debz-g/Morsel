package dev.redfox.morsel.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM workout_logs ORDER BY dateEpochDay DESC")
    fun observeAll(): Flow<List<WorkoutLogEntity>>

    @Query("INSERT OR IGNORE INTO workout_logs (dateEpochDay, rounds, walkMinutes) VALUES (:day, 0, 0)")
    suspend fun ensure(day: Long)

    @Query("UPDATE workout_logs SET rounds = MAX(0, MIN(99, rounds + :delta)) WHERE dateEpochDay = :day")
    suspend fun addRounds(day: Long, delta: Int)

    @Query("UPDATE workout_logs SET walkMinutes = MAX(0, MIN(600, walkMinutes + :delta)) WHERE dateEpochDay = :day")
    suspend fun addWalk(day: Long, delta: Int)
}
