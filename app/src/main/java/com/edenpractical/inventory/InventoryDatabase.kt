package com.edenpractical.inventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Inventory(val id: Long, val name: String)
data class StockItem(val id: Long, val inventoryId: Long, val name: String, val quantity: Int, val minimum: Int)
data class ShoppingEntry(val id: Long, val name: String, val checked: Boolean)

class InventoryDatabase(context: Context) : SQLiteOpenHelper(context, "eden_inventory.db", null, 1) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0))")
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) > 0), quantity INTEGER NOT NULL DEFAULT 0 CHECK(quantity >= 0), minimum INTEGER NOT NULL DEFAULT 0 CHECK(minimum >= 0))")
        db.execSQL("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0), checked INTEGER NOT NULL DEFAULT 0 CHECK(checked IN (0,1)))")
        db.execSQL("INSERT INTO inventories(name) VALUES ('My Inventory')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations must preserve records. Never drop tables on upgrade.
        throw IllegalStateException("No migration defined from schema version " + oldVersion)
    }

    fun inventories(): List<Inventory> = readableDatabase.rawQuery(
        "SELECT id,name FROM inventories ORDER BY id", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(Inventory(cursor.getLong(0), cursor.getString(1)))
        }
    }

    fun addInventory(name: String): Long {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100)
        return writableDatabase.insertOrThrow("inventories", null, ContentValues().apply { put("name", value) })
    }

    fun items(inventoryId: Long): List<StockItem> = readableDatabase.rawQuery(
        "SELECT id,inventory_id,name,quantity,minimum FROM items WHERE inventory_id=? ORDER BY name COLLATE NOCASE,id",
        arrayOf(inventoryId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(StockItem(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4)))
        }
    }

    fun addItem(inventoryId: Long, name: String, quantity: Int, minimum: Int) {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && quantity >= 0 && minimum >= 0)
        writableDatabase.insertOrThrow("items", null, ContentValues().apply {
            put("inventory_id", inventoryId); put("name", value); put("quantity", quantity); put("minimum", minimum)
        })
    }

    /** Returns false if the item does not exist or the change would overflow/underflow. */
    fun adjustItem(id: Long, delta: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val existing = db.rawQuery("SELECT quantity FROM items WHERE id=?", arrayOf(id.toString())).use {
                if (it.moveToFirst()) it.getInt(0) else null
            } ?: return false
            val changed = QuantityRules.adjust(existing, delta) ?: return false
            val affected = db.update("items", ContentValues().apply { put("quantity", changed) },
                "id=? AND quantity=?", arrayOf(id.toString(), existing.toString()))
            if (affected != 1) return false
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun updateItem(id: Long, inventoryId: Long, name: String, quantity: Int, minimum: Int): Boolean {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && quantity >= 0 && minimum >= 0)
        val affected = writableDatabase.update("items", ContentValues().apply {
            put("name", value); put("quantity", quantity); put("minimum", minimum)
        }, "id=? AND inventory_id=?", arrayOf(id.toString(), inventoryId.toString()))
        return affected == 1
    }

    fun deleteItem(id: Long, inventoryId: Long): Boolean =
        writableDatabase.delete("items", "id=? AND inventory_id=?",
            arrayOf(id.toString(), inventoryId.toString())) == 1

    fun shopping(): List<ShoppingEntry> = readableDatabase.rawQuery(
        "SELECT id,name,checked FROM shopping ORDER BY checked ASC,id DESC", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ShoppingEntry(cursor.getLong(0), cursor.getString(1), cursor.getInt(2) == 1))
        }
    }

    fun addShopping(name: String) {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100)
        writableDatabase.insertOrThrow("shopping", null, ContentValues().apply { put("name", value) })
    }

    fun setShoppingChecked(id: Long, checked: Boolean) {
        writableDatabase.update("shopping", ContentValues().apply { put("checked", if (checked) 1 else 0) },
            "id=?", arrayOf(id.toString()))
    }

    fun deleteShopping(id: Long) {
        writableDatabase.delete("shopping", "id=?", arrayOf(id.toString()))
    }
}
