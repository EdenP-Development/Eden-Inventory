package com.edenpractical.inventory

import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject

/**
 * Portable, human-readable snapshot (format v9).
 * Includes saved plans and materials.
 * The file contains personal inventory data in PLAINTEXT.
 */
object InventoryExport {
    const val FORMAT = "eden.inventory.export"
    const val VERSION = 9

    fun create(db: SQLiteDatabase): String {
        db.beginTransaction()
        try {
            val root = JSONObject()
                .put("format", FORMAT)
                .put("version", VERSION)
                .put("inventories", rows(db, "SELECT id,name FROM inventories ORDER BY id",
                    arrayOf("id", "name")))
                .put("items", rows(db, "SELECT id,inventory_id,name,quantity,minimum,product_id FROM items ORDER BY id",
                    arrayOf("id", "inventory_id", "name", "quantity", "minimum", "product_id")))
                .put("shopping_lists", rows(db, "SELECT id,name FROM shopping_lists ORDER BY id",
                    arrayOf("id", "name")))
                .put("shopping", rows(db,
                    "SELECT id,list_id,name,checked,amount,item_id,product_id FROM shopping ORDER BY id",
                    arrayOf("id", "list_id", "name", "checked", "amount", "item_id", "product_id")))
                .put("plans", rows(db, "SELECT id,name FROM plans ORDER BY id", arrayOf("id", "name")))
                .put("plan_requirements", rows(db, "SELECT id,plan_id,item_id,name,amount,product_id FROM plan_requirements ORDER BY id",
                    arrayOf("id", "plan_id", "item_id", "name", "amount", "product_id")))
            root.put("library_names", rows(db, "SELECT name FROM library_names ORDER BY name_key", arrayOf("name")))
            root.put("suppliers", rows(db, "SELECT id,name,website FROM suppliers ORDER BY id", arrayOf("id", "name", "website")))
            root.put("products", rows(db, "SELECT id,name,supplier_id,url,sku,specifications FROM products ORDER BY id", arrayOf("id", "name", "supplier_id", "url", "sku", "specifications")))
            root.put("product_preferences", rows(db, "SELECT product_id,favorite,recent_order FROM product_preferences ORDER BY product_id", arrayOf("product_id", "favorite", "recent_order")))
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
