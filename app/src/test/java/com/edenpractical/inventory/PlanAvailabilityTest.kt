package com.edenpractical.inventory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanAvailabilityTest {
    @Test fun allPresentComputesCompleteBuilds() {
        val result = PlanAvailability.assess(
            listOf(Requirement("bread", 2), Requirement("cheese", 1)),
            listOf(AvailableStock("bread", 8), AvailableStock("cheese", 3))
        )
        assertEquals(AvailabilityState.READY, result.status)
        assertEquals(3, result.possibleBuilds)
    }
    @Test fun missingOneIdentifiesExactShortage() {
        val result = PlanAvailability.assess(
            listOf(Requirement("boards", 2), Requirement("brackets", 4)),
            listOf(AvailableStock("boards", 3), AvailableStock("brackets", 1))
        )
        assertEquals(AvailabilityState.ALMOST, result.status)
        assertEquals(3, result.shortages["brackets"])
        assertEquals(0, result.possibleBuilds)
    }
    @Test fun missingEveryItemNeedsSupplies() {
        val result = PlanAvailability.assess(
            listOf(Requirement("a", 1), Requirement("b", 3)),
            listOf(AvailableStock("a", 0), AvailableStock("b", 0))
        )
        assertEquals(AvailabilityState.NEEDS_SUPPLIES, result.status)
    }
    @Test fun absentRecordRemainsUnknownNotZero() {
        val result = PlanAvailability.assess(
            listOf(Requirement("flour", 5), Requirement("eggs", 2)),
            listOf(AvailableStock("eggs", 4))
        )
        assertEquals(AvailabilityState.UNKNOWN, result.status)
        assertTrue(result.unknownItems.contains("flour"))
        assertNull(result.possibleBuilds)
    }
    @Test fun duplicateRequirementsAggregate() {
        val result = PlanAvailability.assess(
            listOf(Requirement("screws", 4), Requirement("screws", 4)),
            listOf(AvailableStock("screws", 10))
        )
        assertEquals(1, result.possibleBuilds)
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidRequirementsRejected() {
        PlanAvailability.assess(listOf(Requirement("wood", 0)), emptyList())
    }
    @Test(expected = IllegalArgumentException::class)
    fun duplicateStockRejected() {
        PlanAvailability.assess(
            listOf(Requirement("wood", 1)),
            listOf(AvailableStock("wood", 2), AvailableStock("wood", 3))
        )
    }

    @Test fun requestedMultipleOutputsReportsScaledShortages() {
        val stock = listOf(AvailableStock("bread", 5), AvailableStock("cheese", 4))
        val result = PlanAvailability.assess(
            listOf(Requirement("bread", 2), Requirement("cheese", 1)), stock, 3
        )
        assertEquals(AvailabilityState.ALMOST, result.status)
        assertEquals(mapOf("bread" to 1), result.shortages)
        assertEquals(2, result.possibleBuilds)
        assertEquals(5, stock.first().amount)
    }
    @Test fun duplicateRequirementsScaleAfterAggregation() {
        val result = PlanAvailability.assess(
            listOf(Requirement("screws", 2), Requirement("screws", 3)),
            listOf(AvailableStock("screws", 10)), 2
        )
        assertEquals(AvailabilityState.READY, result.status)
        assertTrue(result.shortages.isEmpty())
        assertEquals(2, result.possibleBuilds)
    }
    @Test fun unknownStockDoesNotHideKnownScaledShortages() {
        val result = PlanAvailability.assess(
            listOf(Requirement("a", 2), Requirement("b", 1)),
            listOf(AvailableStock("a", 1), AvailableStock("b", null)), 2
        )
        assertEquals(AvailabilityState.UNKNOWN, result.status)
        assertEquals(mapOf("a" to 3), result.shortages)
        assertEquals(setOf("b"), result.unknownItems)
        assertNull(result.possibleBuilds)
    }
    @Test(expected = IllegalArgumentException::class)
    fun zeroRequestedOutputsRejected() {
        PlanAvailability.assess(listOf(Requirement("a", 1)), emptyList(), 0)
    }
    @Test(expected = IllegalArgumentException::class)
    fun scaledOverflowRejectedEvenWithUnknownStock() {
        PlanAvailability.assess(listOf(Requirement("a", Int.MAX_VALUE)), emptyList(), 2)
    }
    @Test(expected = IllegalArgumentException::class)
    fun aggregateOverflowRejected() {
        PlanAvailability.assess(
            listOf(Requirement("a", Int.MAX_VALUE), Requirement("a", 1)), emptyList()
        )
    }
}
