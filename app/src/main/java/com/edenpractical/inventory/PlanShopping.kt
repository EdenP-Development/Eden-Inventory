package com.edenpractical.inventory

import android.database.sqlite.SQLiteDatabase
import android.content.ContentValues

data class PlanPurchase(val itemId: Long, val name: String, val amount: Int)

/** Explicit transfer of confirmed shortages only. Existing unchecked linked entries
 * count toward the target so repeating a transfer does not duplicate the same demand.
 * Checked entries and unlinked entries are never treated as available stock. */
class PlanShopping(private val db: SQLiteDatabase) {
    fun addMissing(listId: Long, planId: Long, outputs: Int): Int {
        db.beginTransaction()
        try {
            require(db.rawQuery("SELECT 1 FROM shopping_lists WHERE id=?", arrayOf(listId.toString())).use { it.moveToFirst() })
            val materials = SavedPlans(db).materials(planId)
            if (materials.isEmpty()) return 0
            val stock = db.rawQuery("SELECT id,quantity FROM items", null).use { c ->
                buildMap<Long, Int> { while (c.moveToNext()) put(c.getLong(0), c.getInt(1)) }
            }
            val comparison = PlanStockComparison.compare(materials, stock, outputs)
            var inserted = 0
            for ((key, shortage) in comparison.assessment.shortages) {
                val itemId = key.removePrefix("stock:").toLongOrNull() ?: continue
                val material = materials.first { it.itemId == itemId }
                val pending = db.rawQuery("SELECT COALESCE(SUM(amount),0) FROM shopping WHERE list_id=? AND item_id=? AND checked=0",
                    arrayOf(listId.toString(), itemId.toString())).use { c -> c.moveToFirst(); c.getLong(0) }
                val needed = (shortage.toLong() - pending).coerceAtLeast(0).toInt()
                if (needed == 0) continue
                db.insertOrThrow("shopping", null, ContentValues().apply {
                    put("list_id", listId); put("name", material.name); put("amount", needed)
                    put("item_id", itemId); put("checked", 0)
                })
                inserted++
            }
            db.setTransactionSuccessful()
            return inserted
        } finally { db.endTransaction() }
    }
}
