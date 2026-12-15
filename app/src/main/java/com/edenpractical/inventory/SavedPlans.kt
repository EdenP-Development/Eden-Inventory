package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

data class SavedPlan(val id: Long, val name: String)
data class PlanMaterial(val id: Long, val planId: Long, val itemId: Long?, val name: String, val amount: Int, val productId: Long? = null)
data class MaterialInput(val name: String, val amount: Int, val itemId: Long? = null, val productId: Long? = null)

/** Local plan storage. Never changes inventory quantities or shopping lists. */
class SavedPlans(private val db: SQLiteDatabase) {
    fun list(): List<SavedPlan> = db.rawQuery("SELECT id,name FROM plans ORDER BY id", null).use { c ->
        buildList { while (c.moveToNext()) add(SavedPlan(c.getLong(0), c.getString(1))) }
    }

    fun materials(planId: Long): List<PlanMaterial> = db.rawQuery(
        "SELECT id,plan_id,item_id,name,amount,product_id FROM plan_requirements WHERE plan_id=? ORDER BY id",
        arrayOf(planId.toString())
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(PlanMaterial(c.getLong(0), c.getLong(1),
                if (c.isNull(2)) null else c.getLong(2), c.getString(3), c.getInt(4), if (c.isNull(5)) null else c.getLong(5)))
        }
    }

    /** A named empty plan is valid; materials can be added later. */
    fun create(name: String): Long = db.insertOrThrow("plans", null,
        ContentValues().apply { put("name", validatedName(name)) })

    fun rename(id: Long, name: String): Boolean = db.update("plans",
        ContentValues().apply { put("name", validatedName(name)) },
        "id=?", arrayOf(id.toString())) == 1

    fun addMaterial(planId: Long, input: MaterialInput): Long =
        db.insertOrThrow("plan_requirements", null, values(input).apply { put("plan_id", planId) })

    fun updateMaterial(planId: Long, id: Long, input: MaterialInput): Boolean =
        db.update("plan_requirements", values(input), "id=? AND plan_id=?",
            arrayOf(id.toString(), planId.toString())) == 1

    fun removeMaterial(planId: Long, id: Long): Boolean =
        db.delete("plan_requirements", "id=? AND plan_id=?", arrayOf(id.toString(), planId.toString())) == 1

    fun delete(id: Long): Boolean = db.delete("plans", "id=?", arrayOf(id.toString())) == 1

    private fun validatedName(name: String): String = name.trim().also {
        require(it.isNotEmpty() && it.length <= 100) { "Invalid name" }
    }

    private fun values(input: MaterialInput): ContentValues {
        require(input.amount > 0 && (input.itemId == null || input.itemId > 0) && (input.productId == null || input.productId > 0))
        return ContentValues().apply {
            put("name", validatedName(input.name)); put("amount", input.amount)
            if (input.itemId == null) putNull("item_id") else put("item_id", input.itemId)
            put("product_id", input.productId)
        }
    }
}
