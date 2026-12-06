package com.edenpractical.inventory

/** Quantity-aware calculation shared by recipes, workshop builds and future kits. */
data class Requirement(val itemId: String, val amount: Int)
data class AvailableStock(val itemId: String, val amount: Int?)
enum class AvailabilityState { READY, ALMOST, NEEDS_SUPPLIES, UNKNOWN }
data class PlanAssessment(
    val status: AvailabilityState,
    val shortages: Map<String, Int>,
    val unknownItems: Set<String>,
    val possibleBuilds: Int?
)

object PlanAvailability {
    /** Requirements and stock use the same validated base unit. Null means unknown.
     * Shortages/status describe requestedBuilds; possibleBuilds is total complete single outputs.
     * This calculation never changes stock. */
    fun assess(requirements: List<Requirement>, stock: List<AvailableStock>, requestedBuilds: Int = 1): PlanAssessment {
        require(requestedBuilds > 0) { "Requested builds must be positive" }
        require(requirements.isNotEmpty())
        require(requirements.all { it.itemId.isNotBlank() && it.amount > 0 })
        require(stock.all { it.itemId.isNotBlank() && (it.amount == null || it.amount >= 0) })
        val known = stock.associateBy { it.itemId }
        require(known.size == stock.size) { "Duplicate stock IDs" }
        val grouped = requirements.groupBy { it.itemId }
            .mapValues { (_, rows) -> rows.fold(0L) { total, r -> total + r.amount }.also { require(it <= Int.MAX_VALUE) }.toInt() }
        val scaled = grouped.mapValues { (_, amount) ->
            (amount.toLong() * requestedBuilds).also { require(it <= Int.MAX_VALUE) { "Required quantity exceeds supported range" } }.toInt()
        }
        val shortages = mutableMapOf<String, Int>()
        val unknown = mutableSetOf<String>()
        var possible = Int.MAX_VALUE
        for ((id, amount) in grouped) {
            val available = known[id]?.amount
            if (available == null) { unknown.add(id); continue }
            val required = scaled.getValue(id)
            if (available < required) shortages[id] = required - available
            possible = minOf(possible, available / amount)
        }
        val status = when {
            unknown.isNotEmpty() -> AvailabilityState.UNKNOWN
            shortages.isEmpty() -> AvailabilityState.READY
            shortages.size < grouped.size -> AvailabilityState.ALMOST
            else -> AvailabilityState.NEEDS_SUPPLIES
        }
        return PlanAssessment(status, shortages, unknown, if (unknown.isEmpty()) possible else null)
    }
}
