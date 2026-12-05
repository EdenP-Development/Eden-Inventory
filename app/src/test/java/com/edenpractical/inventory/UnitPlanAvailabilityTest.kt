package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class UnitPlanAvailabilityTest {
    @Test fun compatibleUnitsProduceReadyAndPossibleOutputs() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("bread", 2, "each"), UnitRequirement("cheese", 1, "slice")),
            listOf(UnitStock("bread", 8, "each"), UnitStock("cheese", 3, "slice"))
        )
        assertEquals(AvailabilityState.READY, result.assessment.status)
        assertEquals(3, result.assessment.possibleBuilds)
        assertTrue(result.incompatibleUnits.isEmpty())
    }

    @Test fun unknownStockDoesNotPretendToBeZero() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("wood", 2, "board")),
            listOf(UnitStock("wood", null, "board"))
        )
        assertEquals(AvailabilityState.UNKNOWN, result.assessment.status)
        assertTrue(result.assessment.unknownItems.contains("wood"))
        assertNull(result.assessment.possibleBuilds)
    }

    @Test fun mismatchedUnitIsUnknownNotZeroOrReady() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("flour", 500, "g")),
            listOf(UnitStock("flour", 1, "kg"))
        )
        assertEquals(AvailabilityState.UNKNOWN, result.assessment.status)
        assertTrue(result.incompatibleUnits.contains("flour"))
        assertTrue(result.assessment.shortages.isEmpty())
        assertNull(result.assessment.possibleBuilds)
    }

    @Test fun unknownUnitIsExplicitlyUnverified() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("oil", 3, "ml")),
            listOf(UnitStock("oil", 100, null))
        )
        assertEquals(AvailabilityState.UNKNOWN, result.assessment.status)
        assertTrue(result.incompatibleUnits.contains("oil"))
    }

    @Test fun shortfallPreservesUnitsAndExactCounts() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("screws", 8, "each"), UnitRequirement("screws", 4, "each")),
            listOf(UnitStock("screws", 9, "each"))
        )
        assertEquals(AvailabilityState.NEEDS_SUPPLIES, result.assessment.status)
        assertEquals(3, result.assessment.shortages["screws"])
        assertEquals(0, result.assessment.possibleBuilds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun conflictingUnitRequirementsRejected() {
        UnitPlanAvailability.assess(
            listOf(UnitRequirement("flour", 10, "g"), UnitRequirement("flour", 1, "kg")),
            listOf(UnitStock("flour", 100, "g"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateStockRowsRejected() {
        UnitPlanAvailability.assess(
            listOf(UnitRequirement("wood", 1, "board")),
            listOf(UnitStock("wood", 2, "board"), UnitStock("wood", 3, "board"))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidZeroRequirementRejected() {
        UnitPlanAvailability.assess(listOf(UnitRequirement("wood", 0, "board")), emptyList())
    }

    @Test fun unitLabelsIgnoreCaseAndOuterSpacesOnly() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("milk", 2, " L ")),
            listOf(UnitStock("milk", 3, "l"))
        )
        assertEquals(AvailabilityState.READY, result.assessment.status)
    }

    @Test fun unknownAndShortageNeverShowFalseReady() {
        val result = UnitPlanAvailability.assess(
            listOf(UnitRequirement("milk", 2, "l"), UnitRequirement("bread", 2, "each")),
            listOf(UnitStock("milk", 1, "l"))
        )
        assertEquals(AvailabilityState.UNKNOWN, result.assessment.status)
        assertEquals(1, result.assessment.shortages["milk"])
        assertTrue(result.assessment.unknownItems.contains("bread"))
    }
}
