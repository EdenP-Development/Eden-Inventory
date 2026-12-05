package com.edenpractical.inventory

/** A unit is deliberately a normalized label, not a conversion promise. */
data class UnitRequirement(val itemId: String, val amount: Int, val unit: String = "each")
data class UnitStock(val itemId: String, val amount: Int?, val unit: String? = "each")
data class UnitPlanAssessment(
    val assessment: PlanAssessment,
    /** A matching item exists but its unit differs or isn't known. */
    val incompatibleUnits: Set<String>
)

/**
 * Conservative adapter for recipes, builds and kits using the existing
 * quantity engine. Never infer that a bag equals a piece or kg equals g.
 * A unit mismatch becomes UNKNOWN rather than a false shortage or READY.
 */
object UnitPlanAvailability {
    private val unitPattern = Regex("[a-z][a-z0-9_-]{0,19}")

    private fun normalized(unit: String): String = unit.trim().lowercase()

    fun assess(requirements: List<UnitRequirement>, stock: List<UnitStock>): UnitPlanAssessment {
        require(requirements.isNotEmpty()) { "At least one material is required" }
        require(requirements.all {
            it.itemId.isNotBlank() && it.amount > 0 && unitPattern.matches(normalized(it.unit))
        }) { "Each requirement needs a valid item, positive amount and unit" }
        require(stock.all {
            it.itemId.isNotBlank() && (it.amount == null || it.amount >= 0) &&
                (it.unit == null || unitPattern.matches(normalized(it.unit)))
        }) { "Invalid stock or unit" }

        val requiredUnits = requirements.groupBy { it.itemId }
            .mapValues { (_, rows) ->
                val values = rows.map { normalized(it.unit) }.toSet()
                require(values.size == 1) { "One item cannot have conflicting requirement units" }
                values.single()
            }
        val byId = stock.associateBy { it.itemId }
        require(byId.size == stock.size) { "Duplicate stock IDs" }

        val incompatible = requiredUnits.filter { (itemId, unit) ->
            val actual = byId[itemId] ?: return@filter false
            actual.unit == null || normalized(actual.unit) != unit
        }.keys
        val converted = stock.map { row ->
            AvailableStock(row.itemId, if (row.itemId in incompatible) null else row.amount)
        }
        val result = PlanAvailability.assess(
            requirements.map { Requirement(it.itemId, it.amount) }, converted
        )
        return UnitPlanAssessment(result, incompatible)
    }
}
