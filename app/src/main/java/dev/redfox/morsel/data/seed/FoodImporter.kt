package dev.redfox.morsel.data.seed

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.redfox.morsel.data.local.FoodDao
import dev.redfox.morsel.data.local.FoodEntity
import dev.redfox.morsel.data.local.MorselDatabase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Adds the large bundled library to an existing install without touching the user's log. The
 * import is keyed by [FoodAsset.VERSION] and every row has a stable `sourceKey`, so an interrupted
 * import can safely run again and an app update never duplicates rows.
 */
@Singleton
class FoodImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MorselDatabase,
    private val foodDao: FoodDao,
) {
    suspend fun ensureImported() = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getInt(KEY_VERSION, 0) >= FoodAsset.VERSION) return@withContext
        var imported = 0
        try {
            database.withTransaction {
                context.assets.open(FoodAsset.FILE).bufferedReader().useLines { lines ->
                    lines.forEach { line ->
                        val food = FoodAsset.parse(line) ?: return@forEach
                        foodDao.insert(food.toEntity())
                        imported++
                    }
                }
            }
            prefs.edit { putInt(KEY_VERSION, FoodAsset.VERSION) }
            Log.i(TAG, "Imported $imported library rows (v${FoodAsset.VERSION})")
        } catch (error: Exception) {
            Log.e(TAG, "Food import failed; it will retry next launch", error)
        }
    }

    private fun ImportedFood.toEntity() = FoodEntity(
        name = name,
        localName = localName,
        category = category.name,
        servingLabel = servingLabel,
        kcal = kcal,
        source = source,
        isEstimate = isEstimate,
        barcode = barcode,
        sourceKey = sourceKey,
        isCustom = false,
        searchTerms = searchTerms,
        createdAt = System.currentTimeMillis(),
    )

    companion object {
        private const val PREFS = "food_import"
        private const val KEY_VERSION = "version"
        private const val TAG = "MorselFoodImport"
    }
}
