package com.edenpractical.inventory

import java.net.URI

/** Local reference only; never a purchase, stock identity or live price. */
data class SupplierReference(val name: String, val website: String? = null) {
    companion object {
        fun validated(name: String, website: String? = null): SupplierReference =
            SupplierReference(LibraryName.display(name), ReferenceUrl.optional(website))
    }
}

/** Validate before persistence or explicit browser launch; never fetch automatically. */
object ReferenceUrl {
    fun optional(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        require(value.length <= 2048 && value.none { it.isISOControl() || it.isWhitespace() })
        val uri = try { URI(value) } catch (e: java.net.URISyntaxException) {
            throw IllegalArgumentException("Invalid website address", e)
        }
        require(uri.scheme.equals("https", true) || uri.scheme.equals("http", true))
        require(!uri.host.isNullOrBlank() && uri.rawUserInfo == null)
        require(uri.port == -1 || uri.port in 1..65535)
        return value
    }
}
