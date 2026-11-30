package dev.redfox.morsel.domain.repository

import dev.redfox.morsel.domain.model.BarcodeLookupResult
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun observeAll(): Flow<List<Food>>
    fun observeRecent(): Flow<List<Food>>
    suspend fun addCustom(
        name: String,
        localName: String?,
        servingLabel: String,
        kcal: Int,
        barcode: String?,
        category: FoodCategory = FoodCategory.CUSTOM,
    ): Food
    suspend fun lookupBarcode(barcode: String): BarcodeLookupResult
}
