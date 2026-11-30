package dev.redfox.morsel.domain.repository

import dev.redfox.morsel.domain.model.BarcodeProduct

/** A product database lookup. Failures are thrown and translated into UI states by the repository. */
interface BarcodeSource {
    suspend fun lookup(barcode: String): BarcodeProduct?
}
