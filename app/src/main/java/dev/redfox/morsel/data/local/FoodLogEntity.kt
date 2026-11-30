package dev.redfox.morsel.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.redfox.morsel.domain.model.LogEntry
import dev.redfox.morsel.domain.model.MealType
import java.time.LocalDate

@Entity(
    tableName = "food_logs",
    indices = [Index(value = ["dateEpochDay"]), Index(value = ["foodId"])],
)
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: Long,
    val foodName: String,
    val localName: String?,
    val servingLabel: String,
    val meal: String,
    val servings: Double,
    val caloriesPerServing: Int,
    val dateEpochDay: Long,
    val loggedAt: Long,
)

fun FoodLogEntity.toDomain(): LogEntry = LogEntry(
    id = id,
    foodId = foodId,
    foodName = foodName,
    localName = localName,
    servingLabel = servingLabel,
    meal = MealType.fromKey(meal),
    servings = servings,
    caloriesPerServing = caloriesPerServing,
    date = LocalDate.ofEpochDay(dateEpochDay),
    loggedAt = loggedAt,
)
