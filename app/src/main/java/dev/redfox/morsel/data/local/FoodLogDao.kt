package dev.redfox.morsel.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs WHERE dateEpochDay = :epochDay ORDER BY loggedAt ASC")
    fun observeForDate(epochDay: Long): Flow<List<FoodLogEntity>>

    @Query(
        "SELECT dateEpochDay, SUM(caloriesPerServing * servings) AS kcal, COUNT(*) AS entries " +
            "FROM food_logs GROUP BY dateEpochDay ORDER BY dateEpochDay"
    )
    fun observeDayTotals(): Flow<List<DayTotalRow>>

    @Query(
        "SELECT f.* FROM foods f INNER JOIN " +
            "(SELECT foodId, MAX(loggedAt) AS lastAt FROM food_logs GROUP BY foodId " +
            "ORDER BY lastAt DESC LIMIT :limit) recent ON f.id = recent.foodId " +
            "ORDER BY recent.lastAt DESC"
    )
    fun observeRecentFoods(limit: Int = 8): Flow<List<FoodEntity>>

    @Insert
    suspend fun insert(log: FoodLogEntity): Long

    @Query("UPDATE food_logs SET servings = :servings, meal = :meal WHERE id = :id")
    suspend fun update(id: Long, servings: Double, meal: String)

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun delete(id: Long)
}
