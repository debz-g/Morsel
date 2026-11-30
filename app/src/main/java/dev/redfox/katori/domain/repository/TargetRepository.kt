package dev.redfox.katori.domain.repository

import dev.redfox.katori.domain.model.DailyTarget
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TargetRepository {
    fun observeTargets(): Flow<List<DailyTarget>>
    suspend fun setTarget(date: LocalDate, kcal: Int)
}
