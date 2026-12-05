package com.edenpractical.inventory

import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject

/**
 * Portable, human-readable snapshot (format v2).
 * Includes plans and requirements in addition to inventory and shopping data.
 * The file contains personal inventory data in PLAINTEXT.
 */
object InventoryExport {
    const val FORMAT = "eden.inventory.export"
    const val VERSION = 2

    fun create(db: SQLiteDatabase): String {
        db.beginTransaction()
        try {
            val root = JSONObject()
                .put("format", FORMAT)
                .put("version", VERSION)
                .put("inventories", rows(db, "SELECT id,name FROM inventories ORDER BY id",
                    arrayOf("id", "name")))
                .put("items", rows(db, "SELECT id,inventory_id,name,quantity,minimum FROM items ORDER BY id",
                    arrayOf("id", "inventory_id", "name", "quantity", "minimum")))
                .put("plans", rows(db, "SELECT id,inventory_id,name,kind FROM plans ORDER BY id",
                    arrayOf("id", "inventory_id", "name", "kind")))
                .put("plan_requirements", rows(db,
                    "SELECT id,plan_id,item_id,name,amount,unit FROM plan_requirements ORDER BY id",
                    arrayOf("id", "plan_id", "item_id", "name", "amount", "unit")))
                .put("shopping_lists", rows(db, "SELECT id,name FROM shopping_lists ORDER BY id",
                    arrayOf("id", "name")))
                .put("shopping", rows(db,
                    "SELECT id,list_id,name,checked,amount,item_id FROM shopping ORDER BY id",
                    arrayOf("id", "list_id", "name", "checked", "amount", "item_id")))
            db.setTransactionSuccessful()
            return root.toString(2)
        } finally {
            db.endTransaction()
        }
    }

    private fun rows(db: SQLiteDatabase, sql: String, columns: Array<String>): JSONArray {
        val output = JSONArray()
        db.rawQuery(sql, null).use { cursor ->
            while (cursor.moveToNext()) {
                val entry = JSONObject()
                for (index in columns.indices) {
                    val value: Any = when {
                        cursor.isNull(index) -> JSONObject.NULL
                        cursor.getType(index) == android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
                        else -> cursor.getString(index)
                    }
                    entry.put(columns[index], value)
                }
                output.put(entry)
            }
        }
        return output
    }
}
