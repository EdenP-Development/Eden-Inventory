package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class SupplierReferenceTest {
    @Test fun inPersonSupplierNeedsNoWebsite() {
        assertEquals(SupplierReference("Local hardware store"), SupplierReference.validated(" Local hardware store ", " "))
    }
    @Test fun validLinksPreservePathQueryAndFragment() {
        val url = "https://example.com/products/post?size=8#details"
        assertEquals(url, SupplierReference.validated("Hardware", " $url ").website)
        assertEquals("http://example.com", ReferenceUrl.optional("http://example.com"))
    }
    @Test fun unsafeOrMalformedLinksRejected() {
        for (url in listOf("javascript:alert(1)", "file:///tmp/test", "content://provider/file",
            "https://", "//example.com", "https://user:pass@example.com",
            "https://example.com:99999", "https://example.com/a b", "https://example.com/\n",
            "https://example.com/" + "x".repeat(2048))) {
            // Outer whitespace is deliberately trimmed; embedded controls are not.
            val candidate = if (url.endsWith("\n")) url + "x" else url
            assertTrue(candidate, runCatching { ReferenceUrl.optional(candidate) }.isFailure)
        }
    }
    @Test fun namesUseExistingLibraryNormalization() {
        assertEquals("Café", SupplierReference.validated(" Cafe\u0301 ").name)
        assertTrue(runCatching { SupplierReference.validated(" ") }.isFailure)
    }
}
