package dev.redfox.morsel.data.repository

import androidx.room.withTransaction
import dev.redfox.morsel.data.local.MorselDatabase
import dev.redfox.morsel.data.local.WorkoutLogDao
import dev.redfox.morsel.data.local.toDomain
import dev.redfox.morsel.domain.model.WorkoutDay
import dev.redfox.morsel.domain.repository.WorkoutRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutRepositoryImpl @Inject constructor(
    private val database: MorselDatabase,
    private val dao: WorkoutLogDao,
) : WorkoutRepository {
    override fun observeDays(): Flow<List<WorkoutDay>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addRounds(date: LocalDate, delta: Int) = database.withTransaction {
        dao.ensure(date.toEpochDay())
        dao.addRounds(date.toEpochDay(), delta)
    }

    override suspend fun addWalkMinutes(date: LocalDate, delta: Int) = database.withTransaction {
        dao.ensure(date.toEpochDay())
        dao.addWalk(date.toEpochDay(), delta)
    }
}
