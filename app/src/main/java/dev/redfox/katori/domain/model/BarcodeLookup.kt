package dev.redfox.katori.domain.model

data class BarcodeProduct(
    val barcode: String,
    val name: String,
    val brand: String?,
    val servingLabel: String,
    val kcal: Int,
    val source: String = "Open Food Facts",
)

sealed interface BarcodeLookupResult {
    data class Found(val food: Food, val cached: Boolean) : BarcodeLookupResult
    data object NotFound : BarcodeLookupResult
    data class Failed(val message: String) : BarcodeLookupResult
}
