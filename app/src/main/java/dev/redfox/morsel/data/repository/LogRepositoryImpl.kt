package dev.redfox.morsel.data.repository

import dev.redfox.morsel.data.local.DayTotalRow
import dev.redfox.morsel.data.local.FoodLogDao
import dev.redfox.morsel.data.local.FoodLogEntity
import dev.redfox.morsel.data.local.toDomain
import dev.redfox.morsel.domain.model.DayTotal
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.LogEntry
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.domain.repository.LogRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LogRepositoryImpl @Inject constructor(
    private val logDao: FoodLogDao,
) : LogRepository {

    override fun observeForDate(date: LocalDate): Flow<List<LogEntry>> =
        logDao.observeForDate(date.toEpochDay()).map { rows -> rows.map { it.toDomain() } }

    override fun observeDayTotals(): Flow<List<DayTotal>> =
        logDao.observeDayTotals().map { rows -> rows.map { it.toDomain() } }

    override fun observeRecentFoods(): Flow<List<Food>> =
        logDao.observeRecentFoods().map { rows -> rows.map { it.toDomain() } }

    override suspend fun add(food: Food, meal: MealType, servings: Double, date: LocalDate): Long {
        require(servings > 0) { "Choose at least half a portion." }
        return logDao.insert(
            FoodLogEntity(
                foodId = food.id,
                foodName = food.name,
                localName = food.localName,
                servingLabel = food.servingLabel,
                meal = meal.name,
                servings = servings,
                caloriesPerServing = food.kcal,
                dateEpochDay = date.toEpochDay(),
                loggedAt = System.currentTimeMillis(),
            )
        )
    }

    override suspend fun update(logId: Long, servings: Double, meal: MealType) {
        require(servings > 0) { "Choose at least half a portion." }
        logDao.update(logId, servings, meal.name)
    }

    override suspend fun delete(logId: Long) {
        logDao.delete(logId)
    }
}

private fun DayTotalRow.toDomain(): DayTotal = DayTotal(
    date = LocalDate.ofEpochDay(dateEpochDay),
    kcal = kcal,
    entries = entries,
)
