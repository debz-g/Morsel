package dev.redfox.morsel.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory

@Entity(
    tableName = "foods",
    indices = [
        Index(value = ["barcode"], unique = true),
        Index(value = ["sourceKey"], unique = true),
        Index(value = ["category"]),
    ],
)
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val localName: String?,
    val category: String,
    val servingLabel: String,
    val kcal: Int,
    val source: String,
    val isEstimate: Boolean,
    val barcode: String?,
    val sourceKey: String?,
    val isCustom: Boolean,
    val searchTerms: String,
    val createdAt: Long,
)

fun FoodEntity.toDomain(): Food = Food(
    id = id,
    name = name,
    localName = localName,
    category = FoodCategory.fromKey(category),
    servingLabel = servingLabel,
    kcal = kcal,
    source = source,
    isEstimate = isEstimate,
    barcode = barcode,
    isCustom = isCustom,
    searchTerms = searchTerms,
)
