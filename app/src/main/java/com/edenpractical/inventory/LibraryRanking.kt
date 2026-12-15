package com.edenpractical.inventory

/** Ranking is presentation only. Stable IDs, not display names, identify products.
 * Recency is a local ordinal, not a wall-clock timestamp; null means never used.
 */
data class ReferencePreference(val favorite: Boolean = false, val recentOrder: Long? = null) {
    init { require(recentOrder == null || recentOrder > 0) }
}

object LibraryRanking {
    fun products(
        records: List<SavedProduct>,
        preferences: Map<Long, ReferencePreference>,
        query: String = ""
    ): List<SavedProduct> {
        val term = if (query.isBlank()) "" else
            runCatching { LibraryName.key(query) }.getOrNull() ?: return emptyList()
        return records.filter { product ->
            term.isEmpty() || listOfNotNull(product.reference.name, product.reference.sku,
                product.reference.specifications).any { field ->
                field.lowercase(java.util.Locale.ROOT).contains(term)
            }
        }.sortedWith(
            compareByDescending<SavedProduct> { preferences[it.id]?.favorite == true }
                .thenByDescending { preferences[it.id]?.recentOrder ?: 0L }
                .thenBy { LibraryName.key(it.reference.name) }
                .thenBy { it.id }
        )
    }
}
