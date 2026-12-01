package com.edenpractical.inventory

/** Pure stock arithmetic; a rejected adjustment must never silently change inventory. */
object QuantityRules {
    fun adjust(current: Int, delta: Int): Int? {
        if (current < 0) return null
        val next = current.toLong() + delta.toLong()
        return if (next in 0L..Int.MAX_VALUE.toLong()) next.toInt() else null
    }

    fun isLow(current: Int, minimum: Int): Boolean {
        require(current >= 0 && minimum >= 0)
        return current <= minimum
    }
}
