package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

/** Local presentation metadata. No stock, purchase or supplier mutations. */
class ProductPreferences(private val db: SQLiteDatabase) {
    fun all(): Map<Long, ReferencePreference> = db.rawQuery(
        "SELECT product_id,favorite,recent_order FROM product_preferences", null
    ).use { cursor ->
        buildMap {
            while (cursor.moveToNext()) put(cursor.getLong(0), ReferencePreference(
                cursor.getInt(1) == 1, if (cursor.isNull(2)) null else cursor.getLong(2)))
        }
    }

    fun setFavorite(productId: Long, favorite: Boolean) = mutate(productId) {
        put("favorite", if (favorite) 1 else 0)
    }

    /** Invoke only following successful explicit record use, not selection previews. */
    fun markUsed(productId: Long) = mutate(productId) {
        val maximum = db.rawQuery("SELECT COALESCE(MAX(recent_order),0) FROM product_preferences", null).use {
            it.moveToFirst(); it.getLong(0)
        }
        // A restored ordinal may be Long.MAX_VALUE. Compact existing order safely.
        val next = if (maximum == Long.MAX_VALUE) {
            val ids = db.rawQuery("SELECT product_id FROM product_preferences WHERE recent_order IS NOT NULL ORDER BY recent_order,product_id", null).use {
                buildList<Long> { while (it.moveToNext()) add(it.getLong(0)) }
            }
            for ((index, id) in ids.withIndex()) db.update("product_preferences",
                ContentValues().apply { put("recent_order", index.toLong() + 1) },
                "product_id=?", arrayOf(id.toString()))
            ids.size.toLong() + 1
        } else maximum + 1
        put("recent_order", next)
    }

    private fun mutate(productId: Long, change: ContentValues.() -> Unit) {
        require(productId > 0)
        db.beginTransaction()
        try {
            require(db.rawQuery("SELECT 1 FROM products WHERE id=?", arrayOf(productId.toString())).use { it.moveToFirst() })
            db.insertWithOnConflict("product_preferences", null,
                ContentValues().apply { put("product_id", productId) }, SQLiteDatabase.CONFLICT_IGNORE)
            check(db.update("product_preferences", ContentValues().apply(change),
                "product_id=?", arrayOf(productId.toString())) == 1)
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
}
