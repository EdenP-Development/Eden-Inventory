package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class ProductSelectionTest {
    private val a = SavedProduct(1L, ProductReference("Fence post", sku = "A"))
    private val b = SavedProduct(2L, ProductReference("Fence post", sku = "B"))

    @Test fun blankNamePrefillsButExistingNameIsPreserved() {
        assertEquals(ProductSelection("Fence post", 1L), ProductSelection("").select(a))
        assertEquals(ProductSelection("Custom label", 1L), ProductSelection("Custom label").select(a))
        assertEquals(ProductSelection("Fence post", 1L), ProductSelection("Custom label").select(a, true))
    }

    @Test fun sameNameProductsUseDifferentIds() {
        val first = ProductSelection("").select(a)
        val second = first.select(b)
        assertEquals(first.name, second.name)
        assertEquals(1L, first.productId)
        assertEquals(2L, second.productId)
    }

    @Test fun unlinkRetainsUserNameAndOriginalDraftIsUnchanged() {
        val original = ProductSelection("Custom", 1L)
        assertEquals(ProductSelection("Custom"), original.unlink())
        assertEquals(ProductSelection("Custom", 1L), original)
        assertEquals(1L, original.productId)
    }

    @Test fun invalidIdsAreRejected() {
        assertTrue(runCatching { ProductSelection("Name", 0L) }.isFailure)
        assertTrue(runCatching { ProductSelection("").select(a.copy(id = -1L)) }.isFailure)
    }
}
