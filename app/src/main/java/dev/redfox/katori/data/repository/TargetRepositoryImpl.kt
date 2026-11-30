package dev.redfox.katori.data.repository

import dev.redfox.katori.data.local.DailyTargetDao
import dev.redfox.katori.data.local.DailyTargetEntity
import dev.redfox.katori.data.local.toDomain
import dev.redfox.katori.domain.model.DailyTarget
import dev.redfox.katori.domain.repository.TargetRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TargetRepositoryImpl @Inject constructor(
    private val targetDao: DailyTargetDao,
) : TargetRepository {
    override fun observeTargets(): Flow<List<DailyTarget>> =
        targetDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun setTarget(date: LocalDate, kcal: Int) {
        targetDao.upsert(DailyTargetEntity(date.toEpochDay(), kcal))
    }
}
