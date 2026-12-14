package com.edenpractical.inventory

import java.text.Normalizer
import java.util.Locale

/** A reusable label is not an inventory identity or a stock allocation. */
object LibraryName {
    fun display(raw: String): String {
        val value = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
        require(value.isNotBlank() && value.length <= 100)
        require(value.none { it.isISOControl() })
        return value
    }

    fun key(raw: String): String = display(raw).lowercase(Locale.ROOT)

    /** Management search is literal substring matching; blank shows all saved names. */
    fun search(raw: String, names: List<String>): List<String> {
        if (raw.isBlank()) return names
        val term = runCatching { key(raw) }.getOrNull() ?: return emptyList()
        return names.filter { key(it).contains(term) }
    }

    /** Match literal prefixes, not SQL wildcards or fuzzy stock identities. */
    fun suggestions(raw: String, names: Iterable<String>, limit: Int = 12): List<String> {
        require(limit in 1..50)
        if (raw.isBlank()) return emptyList()
        val prefix = runCatching { key(raw) }.getOrNull() ?: return emptyList()
        return names.mapNotNull { runCatching { display(it) }.getOrNull() }
            .filter { key(it).startsWith(prefix) }
            .sortedWith(compareBy<String> { key(it) }.thenBy { it })
            .distinctBy { key(it) }.take(limit)
    }
}
