package dev.redfox.morsel

import dev.redfox.morsel.data.seed.FoodAsset
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodLibraryAssetTest {
    @Test
    fun bundledLibraryIsLargeAndEveryLineParses() {
        val file = File("src/main/assets/food_import.tsv")
        assertTrue("asset missing at ${file.absolutePath}", file.exists())
        var rows = 0
        file.forEachLine { line ->
            if (line.isNotBlank()) {
                val parsed = FoodAsset.parse(line)
                assertTrue("unparseable asset row: ${line.take(120)}", parsed != null)
                rows++
            }
        }
        assertTrue("only $rows imported rows", rows >= 1_200)
    }
}
