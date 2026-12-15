package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class ProductReferenceTest {
    @Test fun nameOnlyWorksForInPersonPurchases() {
        assertEquals(ProductReference("Fence post"),
            ProductReference.validated(" Fence post ", url = " ", sku = "", specifications = " "))
    }

    @Test fun optionalSourcingDetailsArePreserved() {
        val url = "https://example.com/post?size=8#details"
        assertEquals(ProductReference("Fence post", 7L, url, "0042-A", "4 × 4 × 8 ft"),
            ProductReference.validated("Fence post", 7L, url, " 0042-A ", " 4 × 4 × 8 ft "))
    }

    @Test fun sameNameCanDescribeDifferentProducts() {
        val a = ProductReference.validated("Fence post", 1L, sku = "A")
        val b = ProductReference.validated("Fence post", 2L, sku = "B")
        assertEquals(a.name, b.name)
        assertNotEquals(a, b)
    }

    @Test fun invalidReferencesAreRejected() {
        val invalid = listOf<() -> ProductReference>(
            { ProductReference.validated(" ") },
            { ProductReference.validated("Post", 0L) },
            { ProductReference.validated("Post", -1L) },
            { ProductReference.validated("Post", url = "file:///private") },
            { ProductReference.validated("Post", sku = "x".repeat(101)) },
            { ProductReference.validated("Post", specifications = "x".repeat(501)) },
            { ProductReference.validated("Post", sku = "a\nb") }
        )
        invalid.forEach { assertTrue(runCatching(it).isFailure) }
    }

    @Test fun unicodeTextIsNormalizedWithoutChangingSkuCase() {
        val ref = ProductReference.validated(" Cafe\u0301 ", sku = "aB-01", specifications = "Cafe\u0301")
        assertEquals("Café", ref.name)
        assertEquals("aB-01", ref.sku)
        assertEquals("Café", ref.specifications)
    }
}
