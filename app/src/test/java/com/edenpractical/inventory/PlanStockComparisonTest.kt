package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class PlanStockComparisonTest {
    @Test fun sharedStockIsCountedOnceAndScaled() {
        val rows = listOf(PlanMaterial(1, 1, 8, "Posts", 3), PlanMaterial(2, 1, 8, "Posts", 2))
        val result = PlanStockComparison.compare(rows, mapOf(8L to 7), 2)
        assertEquals(1, result.materials.size)
        assertEquals(MaterialAvailability("Posts", 10, 7, 3), result.materials.single())
        assertEquals(1, result.assessment.possibleBuilds)
    }

    @Test fun unknownDoesNotHideKnownShortageOrGuessByName() {
        val rows = listOf(PlanMaterial(1, 1, null, "Posts", 2), PlanMaterial(2, 1, 8, "Posts", 4),
            PlanMaterial(3, 1, 9, "Gate", 1))
        val result = PlanStockComparison.compare(rows, mapOf(8L to 0))
        assertEquals(AvailabilityState.UNKNOWN, result.assessment.status)
        assertNull(result.assessment.possibleBuilds)
        assertNull(result.materials[0].missing)
        assertEquals(4, result.materials[1].missing)
        assertNull(result.materials[2].available)
    }

    @Test(expected = IllegalArgumentException::class)
    fun overflowRejected() {
        PlanStockComparison.compare(listOf(PlanMaterial(1, 1, 8, "Posts", Int.MAX_VALUE)), mapOf(8L to 1), 2)
    }
}
