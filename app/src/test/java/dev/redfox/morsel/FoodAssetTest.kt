package dev.redfox.morsel

import dev.redfox.morsel.data.seed.FoodAsset
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FoodAssetTest {
    @Test
    fun parsesAnImportedPackagedRow() {
        val row = FoodAsset.parse(
            "off:8901234567890\tCadbury 5 Star\tCadbury\tPACKAGED\t1 bar (40 g)\t178\tOpen Food Facts\t0\t8901234567890\tcadbury 5 star chocolate"
        )
        assertNotNull(row)
        assertEquals("Cadbury 5 Star", row!!.name)
        assertEquals(FoodCategory.PACKAGED, row.category)
        assertEquals(178, row.kcal)
        assertEquals("8901234567890", row.barcode)
    }

    @Test
    fun rejectsMalformedRows() {
        assertNull(FoodAsset.parse("bad\trow"))
        assertNull(FoodAsset.parse("off:x\tFood\tBrand\tPACKAGED\t1 piece\tnot-a-number\tOpen Food Facts\t0\t\tfood"))
    }

    @Test
    fun sourceTagsDistinguishLabLabelAndEstimate() {
        assertEquals("Lab", food("IFCT 2017", false).sourceTag)
        assertEquals("Label", food("Open Food Facts", false).sourceTag)
        assertEquals("Estimate", food("Recipe estimate", true).sourceTag)
    }

    private fun food(source: String, estimate: Boolean) = Food(
        id = 1,
        name = "Test",
        category = FoodCategory.BASICS,
        servingLabel = "100 g",
        kcal = 100,
        source = source,
        isEstimate = estimate,
    )
}
