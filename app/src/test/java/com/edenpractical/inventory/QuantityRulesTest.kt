package com.edenpractical.inventory

import org.junit.Assert.*
import org.junit.Test

class QuantityRulesTest {
    @Test fun incrementAndDecrement() {
        assertEquals(3, QuantityRules.adjust(2, 1))
        assertEquals(1, QuantityRules.adjust(2, -1))
    }
    @Test fun belowZeroRejected() {
        assertNull(QuantityRules.adjust(0, -1))
        assertNull(QuantityRules.adjust(2, -3))
    }
    @Test fun overflowRejected() {
        assertNull(QuantityRules.adjust(Int.MAX_VALUE, 1))
        assertEquals(Int.MAX_VALUE, QuantityRules.adjust(Int.MAX_VALUE - 1, 1))
    }
    @Test fun invalidSourceRejected() {
        assertNull(QuantityRules.adjust(-1, 2))
    }
    @Test fun lowStockThresholdInclusive() {
        assertTrue(QuantityRules.isLow(2, 2))
        assertFalse(QuantityRules.isLow(3, 2))
        assertTrue(QuantityRules.isLow(0, 0))
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidThresholdRejected() {
        QuantityRules.isLow(1, -1)
    }
}
