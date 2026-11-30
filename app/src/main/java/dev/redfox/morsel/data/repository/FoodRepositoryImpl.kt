package dev.redfox.morsel.data.repository

import android.util.Log
import dev.redfox.morsel.data.local.FoodDao
import dev.redfox.morsel.data.local.FoodEntity
import dev.redfox.morsel.data.local.FoodLogDao
import dev.redfox.morsel.data.local.toDomain
import dev.redfox.morsel.domain.model.BarcodeLookupResult
import dev.redfox.morsel.domain.model.BarcodeProduct
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import dev.redfox.morsel.domain.repository.BarcodeSource
import dev.redfox.morsel.domain.repository.FoodRepository
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodRepositoryImpl @Inject constructor(
    private val foodDao: FoodDao,
    private val logDao: FoodLogDao,
    private val barcodeSource: BarcodeSource,
) : FoodRepository {

    override fun observeAll(): Flow<List<Food>> =
        foodDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeRecent(): Flow<List<Food>> =
        logDao.observeRecentFoods().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addCustom(
        name: String,
        localName: String?,
        servingLabel: String,
        kcal: Int,
        barcode: String?,
        category: FoodCategory,
    ): Food {
        require(name.isNotBlank()) { "A food needs a name." }
        require(servingLabel.isNotBlank()) { "A food needs a portion." }
        require(kcal > 0) { "Calories must be greater than zero." }
        val cleanBarcode = barcode?.trim()?.takeIf { it.isNotEmpty() }
        val entity = FoodEntity(
            name = name.trim(),
            localName = localName?.trim()?.takeIf { it.isNotEmpty() },
            category = category.name,
            servingLabel = servingLabel.trim(),
            kcal = kcal,
            source = "Your entry",
            isEstimate = false,
            barcode = cleanBarcode,
            sourceKey = null,
            isCustom = true,
            searchTerms = buildString {
                append(name.lowercase(Locale.ROOT))
                localName?.let { append(' ').append(it.lowercase(Locale.ROOT)) }
                append(' ').append(servingLabel.lowercase(Locale.ROOT))
                cleanBarcode?.let { append(' ').append(it) }
            },
            createdAt = System.currentTimeMillis(),
        )
        val id = foodDao.insert(entity)
        if (id != -1L) return entity.copy(id = id).toDomain()
        // A barcode is a natural key: if it already exists, that row is the food.
        return cleanBarcode?.let { foodDao.byBarcode(it) }?.toDomain()
            ?: error("Could not save this food.")
    }

    override suspend fun lookupBarcode(barcode: String): BarcodeLookupResult {
        val clean = barcode.trim()
        if (clean.isEmpty()) return BarcodeLookupResult.NotFound
        foodDao.byBarcode(clean)?.let { return BarcodeLookupResult.Found(it.toDomain(), cached = true) }
        return try {
            val product = barcodeSource.lookup(clean) ?: return BarcodeLookupResult.NotFound
            val entity = product.toEntity()
            val id = foodDao.insert(entity)
            val saved = if (id != -1L) entity.copy(id = id) else foodDao.byBarcode(clean)
            if (saved == null) {
                BarcodeLookupResult.Failed("The product came back, but it could not be saved.")
            } else {
                BarcodeLookupResult.Found(saved.toDomain(), cached = false)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.w("MorselBarcode", "Lookup failed for $clean", error)
            BarcodeLookupResult.Failed(
                error.message?.takeIf { it.isNotBlank() }
                    ?: "Open Food Facts could not be reached. Check your connection and try again."
            )
        }
    }
}

private fun BarcodeProduct.toEntity(): FoodEntity {
    val displayName = name.trim().ifBlank { "Packaged food" }
    return FoodEntity(
        name = displayName,
        localName = brand?.trim()?.takeIf { it.isNotEmpty() },
        category = FoodCategory.PACKAGED.name,
        servingLabel = servingLabel,
        kcal = kcal,
        source = source,
        isEstimate = false,
        barcode = barcode,
        sourceKey = if (barcode != null) "off:$barcode" else null,
        isCustom = false,
        searchTerms = listOfNotNull(displayName, brand, barcode).joinToString(" ").lowercase(Locale.ROOT),
        createdAt = System.currentTimeMillis(),
    )
}
