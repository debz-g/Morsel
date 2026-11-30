package dev.redfox.katori.domain.repository

import dev.redfox.katori.domain.model.DayTotal
import dev.redfox.katori.domain.model.Food
import dev.redfox.katori.domain.model.LogEntry
import dev.redfox.katori.domain.model.MealType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface LogRepository {
    fun observeForDate(date: LocalDate): Flow<List<LogEntry>>
    fun observeDayTotals(): Flow<List<DayTotal>>
    fun observeRecentFoods(): Flow<List<Food>>

    suspend fun add(food: Food, meal: MealType, servings: Double, date: LocalDate): Long
    suspend fun update(logId: Long, servings: Double, meal: MealType)
    suspend fun delete(logId: Long)
}
