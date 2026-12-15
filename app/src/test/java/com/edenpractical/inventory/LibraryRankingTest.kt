package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class LibraryRankingTest {
    private val a = SavedProduct(1, ProductReference("Post", sku = "A"))
    private val b = SavedProduct(2, ProductReference("Post", sku = "B"))
    private val c = SavedProduct(3, ProductReference("Board", specifications = "8 ft"))
    private val products = listOf(b, a, c)

    @Test fun favoritesPrecedeRecentThenAlphabetical() {
        val preferences = mapOf(1L to ReferencePreference(recentOrder = 10),
            2L to ReferencePreference(favorite = true),
            999L to ReferencePreference(favorite = true))
        assertEquals(listOf(b, a, c), LibraryRanking.products(products, preferences))
        assertEquals(listOf(c, a, b), LibraryRanking.products(products, emptyMap()))
    }

    @Test fun favoritesAreRankedByRecencyWithStableTieBreak() {
        assertEquals(listOf(b, a, c), LibraryRanking.products(products, mapOf(
            1L to ReferencePreference(true, 2), 2L to ReferencePreference(true, 3))))
        assertEquals(listOf(a, b, c), LibraryRanking.products(products, mapOf(
            1L to ReferencePreference(true, 3), 2L to ReferencePreference(true, 3))))
    }

    @Test fun searchRetainsDistinctProductsAndMatchesSpecifications() {
        assertEquals(listOf(a, b), LibraryRanking.products(products, emptyMap(), "POST"))
        assertEquals(listOf(c), LibraryRanking.products(products, emptyMap(), "8 ft"))
        assertTrue(LibraryRanking.products(products, emptyMap(), "%").isEmpty())
        assertTrue(LibraryRanking.products(products, emptyMap(), "x".repeat(101)).isEmpty())
    }

    @Test fun invalidRecencyIsRejected() {
        assertTrue(runCatching { ReferencePreference(recentOrder = 0) }.isFailure)
    }
}
