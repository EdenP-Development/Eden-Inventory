package com.edenpractical.inventory

import java.text.Normalizer

/** Optional sourcing information. A reference is neither a stock record nor a price quote.
 * Distinct products may share a display name; selection must use a stable persisted ID.
 */
data class ProductReference(
    val name: String,
    val supplierId: Long? = null,
    val url: String? = null,
    val sku: String? = null,
    val specifications: String? = null
) {
    companion object {
        fun validated(
            name: String,
            supplierId: Long? = null,
            url: String? = null,
            sku: String? = null,
            specifications: String? = null
        ): ProductReference {
            require(supplierId == null || supplierId > 0) { "Invalid supplier ID" }
            return ProductReference(
                LibraryName.display(name), supplierId, ReferenceUrl.optional(url),
                optionalText(sku, 100), optionalText(specifications, 500)
            )
        }

        private fun optionalText(raw: String?, maxLength: Int): String? {
            val value = Normalizer.normalize(raw?.trim().orEmpty(), Normalizer.Form.NFC)
            if (value.isEmpty()) return null
            require(value.length <= maxLength && value.none { it.isISOControl() })
            return value
        }
    }
}
