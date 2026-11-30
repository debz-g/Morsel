package dev.redfox.katori.domain.repository

import dev.redfox.katori.domain.model.BarcodeProduct

/** A product database lookup. Failures are thrown and translated into UI states by the repository. */
interface BarcodeSource {
    suspend fun lookup(barcode: String): BarcodeProduct?
}
