package dev.redfox.morsel.data.remote

import dev.redfox.morsel.domain.model.BarcodeProduct
import dev.redfox.morsel.domain.repository.BarcodeSource
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Reads a packaged product's label data from Open Food Facts. This is the only network call in
 * Morsel, and it only runs after you deliberately scan or type a barcode.
 */
class OpenFoodFactsClient @Inject constructor() : BarcodeSource {

    override suspend fun lookup(barcode: String): BarcodeProduct? = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(barcode, Charsets.UTF_8.name())
        val fields = "product_name,brands,serving_size,serving_quantity,nutriments,code"
        val url = URL("https://world.openfoodfacts.org/api/v2/product/$encoded.json?fields=$fields")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Morsel/0.1 (personal Android calorie journal)")
        }
        try {
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    parse(body, barcode)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> null
                429 -> throw BarcodeLookupException("Open Food Facts is busy right now. Try again in a minute.")
                in 500..599 -> throw BarcodeLookupException("Open Food Facts is having a moment. Try again shortly.")
                else -> throw BarcodeLookupException("The lookup failed ($code). Check your connection and try again.")
            }
        } catch (timeout: SocketTimeoutException) {
            throw BarcodeLookupException("Open Food Facts took too long. Check your connection and try again.")
        } catch (io: IOException) {
            throw BarcodeLookupException("Couldn't reach Open Food Facts. Check your connection and try again.")
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(body: String, scannedBarcode: String): BarcodeProduct? {
        val root = JSONObject(body)
        if (root.optInt("status", 0) != 1) return null
        val product = root.optJSONObject("product") ?: return null
        val name = product.optString("product_name").trim()
        val brand = product.optString("brands").substringBefore(',').trim().takeIf { it.isNotEmpty() }
        if (name.isEmpty() && brand == null) return null
        val nutriments = product.optJSONObject("nutriments") ?: return null
        val kcal100 = nutriments.optDouble("energy-kcal_100g").takeIf { it.isFinite() && it > 0 }
            ?: nutriments.optDouble("energy-kj_100g").takeIf { it.isFinite() && it > 0 }?.div(4.184)
        val kcalServing = nutriments.optDouble("energy-kcal_serving").takeIf { it.isFinite() && it > 0 }
        val servingQuantity = nutriments.optDouble("serving_quantity", product.optDouble("serving_quantity"))
            .takeIf { it.isFinite() && it > 0 }
        val servingSize = product.optString("serving_size").trim()
        val servingLabel = servingSize.ifEmpty {
            servingQuantity?.let { "${trimNumber(it)} g" } ?: "100 g"
        }
        val kcal = when {
            kcalServing != null -> kcalServing
            kcal100 != null && servingQuantity != null -> kcal100 * servingQuantity / 100.0
            kcal100 != null -> kcal100
            else -> return null
        }.toInt().coerceAtLeast(1)
        return BarcodeProduct(
            barcode = product.optString("code").ifBlank { scannedBarcode },
            name = name.ifEmpty { "Packaged food" },
            brand = brand,
            servingLabel = servingLabel,
            kcal = kcal,
        )
    }

    private fun trimNumber(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
}

class BarcodeLookupException(message: String) : Exception(message)
