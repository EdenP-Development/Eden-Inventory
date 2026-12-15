package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

data class SavedSupplier(val id: Long, val reference: SupplierReference)

class SavedSuppliers(private val db: SQLiteDatabase) {
    private fun values(name: String, website: String?): ContentValues {
        val ref = SupplierReference.validated(name, website)
        return ContentValues().apply {
            put("name", ref.name)
            put("name_key", LibraryName.key(ref.name))
            put("website", ref.website)
        }
    }

    fun add(name: String, website: String? = null): Long =
        db.insertOrThrow("suppliers", null, values(name, website))

    fun update(id: Long, name: String, website: String?): Boolean =
        db.update("suppliers", values(name, website), "id=?", arrayOf(id.toString())) == 1

    fun remove(id: Long): Boolean =
        db.delete("suppliers", "id=?", arrayOf(id.toString())) == 1

    fun all(): List<SavedSupplier> = db.rawQuery(
        "SELECT id,name,website FROM suppliers ORDER BY name_key", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(SavedSupplier(cursor.getLong(0),
                SupplierReference(cursor.getString(1), cursor.getString(2))))
        }
    }
}
