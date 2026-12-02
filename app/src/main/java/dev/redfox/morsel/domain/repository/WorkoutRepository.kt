package dev.redfox.morsel.domain.repository

import dev.redfox.morsel.domain.model.WorkoutDay
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    fun observeDays(): Flow<List<WorkoutDay>>
    suspend fun addRounds(date: LocalDate, delta: Int)
    suspend fun addWalkMinutes(date: LocalDate, delta: Int)
}
