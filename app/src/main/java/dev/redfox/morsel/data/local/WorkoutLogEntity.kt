package dev.redfox.morsel.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.redfox.morsel.domain.model.WorkoutDay
import java.time.LocalDate

/** One row per day: circuit rounds finished and minutes walked. */
@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey val dateEpochDay: Long,
    val rounds: Int,
    val walkMinutes: Int,
)

fun WorkoutLogEntity.toDomain(): WorkoutDay =
    WorkoutDay(LocalDate.ofEpochDay(dateEpochDay), rounds, walkMinutes)
