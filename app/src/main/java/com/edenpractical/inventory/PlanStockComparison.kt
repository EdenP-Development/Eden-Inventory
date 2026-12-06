package com.edenpractical.inventory

/** Maps persistent material IDs to the shared availability engine without guessing name matches. */
data class MaterialAvailability(val name: String, val required: Int, val available: Int?, val missing: Int?)
data class SavedPlanComparison(val assessment: PlanAssessment, val materials: List<MaterialAvailability>)

object PlanStockComparison {
    fun compare(materials: List<PlanMaterial>, stock: Map<Long, Int>, outputs: Int = 1): SavedPlanComparison {
        fun key(material: PlanMaterial) = material.itemId?.let { "stock:$it" } ?: "material:${material.id}"
        val requirements = materials.map { Requirement(key(it), it.amount) }
        val available = materials.distinctBy { key(it) }.map {
            AvailableStock(key(it), it.itemId?.let { id -> stock[id] })
        }
        val assessment = PlanAvailability.assess(requirements, available, outputs)
        val rows = materials.groupBy { key(it) }.map { (id, group) ->
            val count = group.sumOf { it.amount.toLong() } * outputs
            val quantity = group.first().itemId?.let { stock[it] }
            MaterialAvailability(group.first().name, count.toInt(), quantity,
                if (id in assessment.unknownItems) null else assessment.shortages[id] ?: 0)
        }
        return SavedPlanComparison(assessment, rows)
    }
}
