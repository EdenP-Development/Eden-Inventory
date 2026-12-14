package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class LibraryNameTest {
    @Test fun caseAndUnicodeAreStable() {
        assertEquals("café", LibraryName.key(" CAFE\u0301 "))
        assertEquals(listOf("POST", "Post cap"), LibraryName.suggestions("po", listOf("Post", "POST", "Post cap", "Milk")))
    }

    @Test fun literalPrefixesAndLimits() {
        assertEquals(listOf("100% cotton"), LibraryName.suggestions("100%", listOf("100% cotton", "1000 bolts")))
        assertEquals(emptyList<String>(), LibraryName.suggestions("", listOf("Milk")))
        assertEquals(listOf("A"), LibraryName.suggestions("a", listOf("Ab", "A"), 1))
        assertEquals(emptyList<String>(), LibraryName.suggestions("x".repeat(101), listOf("X")))
    }

    @Test fun managementSearchMatchesLiteralSubstrings() {
        val names = listOf("Plywood", "Wood screws", "Milk", "100% cotton")
        assertEquals(listOf("Plywood", "Wood screws"), LibraryName.search("WOOD", names))
        assertEquals(names, LibraryName.search(" ", names))
        assertEquals(listOf("100% cotton"), LibraryName.search("%", names))
        assertTrue(LibraryName.search("fence", names).isEmpty())
    }

    @Test fun invalidNamesRejected() {
        assertTrue(runCatching { LibraryName.display(" ") }.isFailure)
        assertTrue(runCatching { LibraryName.display("a\nb") }.isFailure)
        assertTrue(runCatching { LibraryName.display("x".repeat(101)) }.isFailure)
    }
}
