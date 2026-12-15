package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

data class SavedProduct(val id: Long, val reference: ProductReference)

class SavedProducts(private val db: SQLiteDatabase) {
    private fun values(input: ProductReference): ContentValues {
        val ref = ProductReference.validated(input.name, input.supplierId, input.url, input.sku, input.specifications)
        return ContentValues().apply {
            put("name", ref.name)
            put("supplier_id", ref.supplierId)
            put("url", ref.url)
            put("sku", ref.sku)
            put("specifications", ref.specifications)
        }
    }

    fun add(reference: ProductReference): Long =
        db.insertOrThrow("products", null, values(reference))

    fun update(id: Long, reference: ProductReference): Boolean =
        db.update("products", values(reference), "id=?", arrayOf(id.toString())) == 1

    fun remove(id: Long): Boolean = db.delete("products", "id=?", arrayOf(id.toString())) == 1

    fun all(): List<SavedProduct> = db.rawQuery(
        "SELECT id,name,supplier_id,url,sku,specifications FROM products ORDER BY name COLLATE NOCASE,id", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(SavedProduct(cursor.getLong(0), ProductReference(
                cursor.getString(1), if (cursor.isNull(2)) null else cursor.getLong(2),
                cursor.getString(3), cursor.getString(4), cursor.getString(5))))
        }
    }
}
