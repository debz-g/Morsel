package dev.redfox.morsel.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.redfox.morsel.domain.model.DailyTarget
import java.time.LocalDate

/** The target that applied on a day, so changing it never rewrites past calendar colours. */
@Entity(tableName = "daily_targets")
data class DailyTargetEntity(
    @PrimaryKey val dateEpochDay: Long,
    val targetKcal: Int,
)

fun DailyTargetEntity.toDomain(): DailyTarget = DailyTarget(
    date = LocalDate.ofEpochDay(dateEpochDay),
    kcal = targetKcal,
)
