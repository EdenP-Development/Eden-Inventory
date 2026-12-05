package com.edenpractical.inventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Inventory(val id: Long, val name: String)
data class StockItem(val id: Long, val inventoryId: Long, val name: String, val quantity: Int, val minimum: Int)
data class ShoppingList(val id: Long, val name: String)
data class ShoppingEntry(val id: Long, val listId: Long, val name: String, val checked: Boolean, val amount: Int, val itemId: Long?)
data class SavedPlan(val id: Long, val inventoryId: Long, val name: String, val kind: String)
data class SavedPlanRequirement(val id: Long, val planId: Long, val itemId: Long?, val name: String, val amount: Int, val unit: String)

class InventoryDatabase(context: Context) : SQLiteOpenHelper(context, "eden_inventory.db", null, 4) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0))")
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) > 0), quantity INTEGER NOT NULL DEFAULT 0 CHECK(quantity >= 0), minimum INTEGER NOT NULL DEFAULT 0 CHECK(minimum >= 0))")
        db.execSQL("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0))")
        db.execSQL("INSERT INTO shopping_lists(id,name) VALUES (1, 'Shopping List')")
        db.execSQL("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) > 0), checked INTEGER NOT NULL DEFAULT 0 CHECK(checked IN (0,1)), amount INTEGER NOT NULL DEFAULT 1 CHECK(amount > 0), item_id INTEGER REFERENCES items(id) ON DELETE SET NULL)")
        db.execSQL("INSERT INTO inventories(name) VALUES ('My Inventory')")
        db.execSQL("CREATE TABLE plans (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100), kind TEXT NOT NULL CHECK(kind IN ('recipe','build','kit','plan')))")
        db.execSQL("CREATE TABLE plan_requirements (id INTEGER PRIMARY KEY AUTOINCREMENT, plan_id INTEGER NOT NULL REFERENCES plans(id) ON DELETE CASCADE, item_id INTEGER REFERENCES items(id) ON DELETE SET NULL, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100), amount INTEGER NOT NULL CHECK(amount > 0), unit TEXT NOT NULL CHECK(length(trim(unit)) BETWEEN 1 AND 20))")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 1 || oldVersion > 3 || newVersion != 4) throw IllegalStateException("Unsupported migration $oldVersion -> $newVersion")
        if (oldVersion == 1) {
            // SQLiteOpenHelper wraps onUpgrade in a transaction.
            db.execSQL("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0))")
            db.execSQL("INSERT INTO shopping_lists(id,name) VALUES (1, 'Shopping List')")
            db.execSQL("CREATE TABLE shopping_migrated (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) > 0), checked INTEGER NOT NULL DEFAULT 0 CHECK(checked IN (0,1)))")
            db.execSQL("INSERT INTO shopping_migrated(id,list_id,name,checked) SELECT id,1,name,checked FROM shopping")
            db.execSQL("DROP TABLE shopping")
            db.execSQL("ALTER TABLE shopping_migrated RENAME TO shopping")
        }
        if (oldVersion <= 2) {
            db.execSQL("ALTER TABLE shopping ADD COLUMN amount INTEGER NOT NULL DEFAULT 1 CHECK(amount > 0)")
            db.execSQL("ALTER TABLE shopping ADD COLUMN item_id INTEGER REFERENCES items(id) ON DELETE SET NULL")
        }
        if (oldVersion < 4) {
        db.execSQL("CREATE TABLE plans (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id) ON DELETE CASCADE, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100), kind TEXT NOT NULL CHECK(kind IN ('recipe','build','kit','plan')))")
        db.execSQL("CREATE TABLE plan_requirements (id INTEGER PRIMARY KEY AUTOINCREMENT, plan_id INTEGER NOT NULL REFERENCES plans(id) ON DELETE CASCADE, item_id INTEGER REFERENCES items(id) ON DELETE SET NULL, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100), amount INTEGER NOT NULL CHECK(amount > 0), unit TEXT NOT NULL CHECK(length(trim(unit)) BETWEEN 1 AND 20))")
        }
    }

    /** Plans are isolated to one inventory, but missing linked items remain named requirements. */
    fun plans(inventoryId: Long): List<SavedPlan> = readableDatabase.rawQuery(
        "SELECT id,inventory_id,name,kind FROM plans WHERE inventory_id=? ORDER BY id",
        arrayOf(inventoryId.toString())
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) {
            add(SavedPlan(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getString(3)))
        } }
    }

    fun addPlan(inventoryId: Long, name: String, kind: String): Long {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && kind in setOf("recipe", "build", "kit", "plan"))
        return writableDatabase.insertOrThrow("plans", null, ContentValues().apply {
            put("inventory_id", inventoryId); put("name", value); put("kind", kind)
        })
    }

    fun editPlan(planId: Long, inventoryId: Long, name: String, kind: String): Boolean {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && kind in setOf("recipe", "build", "kit", "plan"))
        return writableDatabase.update("plans", ContentValues().apply {
            put("name", value); put("kind", kind)
        }, "id=? AND inventory_id=?", arrayOf(planId.toString(), inventoryId.toString())) == 1
    }

    fun removePlan(planId: Long, inventoryId: Long): Boolean =
        writableDatabase.delete("plans", "id=? AND inventory_id=?",
            arrayOf(planId.toString(), inventoryId.toString())) == 1

    fun planRequirements(planId: Long): List<SavedPlanRequirement> = readableDatabase.rawQuery(
        "SELECT id,plan_id,item_id,name,amount,unit FROM plan_requirements WHERE plan_id=? ORDER BY id",
        arrayOf(planId.toString())
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) {
            add(SavedPlanRequirement(cursor.getLong(0), cursor.getLong(1),
                if (cursor.isNull(2)) null else cursor.getLong(2),
                cursor.getString(3), cursor.getInt(4), cursor.getString(5)))
        } }
    }

    fun addPlanRequirement(planId: Long, name: String, amount: Int, unit: String, itemId: Long? = null): Long {
        val cleanName = name.trim()
        val cleanUnit = unit.trim().lowercase()
        require(cleanName.isNotEmpty() && cleanName.length <= 100 && amount > 0)
        require(Regex("[a-z][a-z0-9_-]{0,19}").matches(cleanUnit)) { "Invalid requirement unit" }
        val db = writableDatabase
        // A plan must not link to an item outside its selected inventory.
        if (itemId != null) {
            val valid = db.rawQuery(
                "SELECT 1 FROM items i INNER JOIN plans p ON p.inventory_id=i.inventory_id WHERE i.id=? AND p.id=?",
                arrayOf(itemId.toString(), planId.toString())
            ).use { it.moveToFirst() }
            require(valid) { "Linked item is not part of this plan's inventory" }
        }
        return db.insertOrThrow("plan_requirements", null, ContentValues().apply {
            put("plan_id", planId); put("name", cleanName)
            put("amount", amount); put("unit", cleanUnit)
            if (itemId != null) put("item_id", itemId)
        })
    }

    fun removePlanRequirement(requirementId: Long, planId: Long): Boolean =
        writableDatabase.delete("plan_requirements", "id=? AND plan_id=?",
            arrayOf(requirementId.toString(), planId.toString())) == 1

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

    fun shoppingLists(): List<ShoppingList> = readableDatabase.rawQuery(
        "SELECT id,name FROM shopping_lists ORDER BY id", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ShoppingList(cursor.getLong(0), cursor.getString(1)))
        }
    }

    fun addShoppingList(name: String): Long {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100)
        return writableDatabase.insertOrThrow("shopping_lists", null, ContentValues().apply { put("name", value) })
    }

    /** Copy an existing list as a fresh trip; preserve descriptions/amounts, never completed state.
     * Deliberately omit inventory links to avoid accidentally restocking the wrong item. */
    fun copyShoppingList(sourceId: Long, newName: String): Long {
        val value = newName.trim()
        require(value.isNotEmpty() && value.length <= 100)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val exists = db.rawQuery("SELECT 1 FROM shopping_lists WHERE id=?",
                arrayOf(sourceId.toString())).use { it.moveToFirst() }
            require(exists) { "Source list does not exist" }
            val newId = db.insertOrThrow("shopping_lists", null, ContentValues().apply {
                put("name", value)
            })
            db.execSQL(
                "INSERT INTO shopping(list_id,name,checked,amount,item_id) " +
                    "SELECT ?,name,0,amount,NULL FROM shopping WHERE list_id=? ORDER BY id",
                arrayOf(newId, sourceId)
            )
            db.setTransactionSuccessful()
            return newId
        } finally { db.endTransaction() }
    }

    fun renameShoppingList(listId: Long, newName: String): Boolean {
        val value = newName.trim()
        require(value.isNotEmpty() && value.length <= 100)
        return writableDatabase.update("shopping_lists",
            ContentValues().apply { put("name", value) },
            "id=?", arrayOf(listId.toString())) == 1
    }

    /** Edit a shopping entry without changing its inventory link or checked state. */
    fun updateShoppingEntry(entryId: Long, listId: Long, newName: String, newAmount: Int): Boolean {
        val value = newName.trim()
        require(value.isNotEmpty() && value.length <= 100 && newAmount > 0)
        return writableDatabase.update("shopping",
            ContentValues().apply { put("name", value); put("amount", newAmount) },
            "id=? AND list_id=?", arrayOf(entryId.toString(), listId.toString())) == 1
    }

    fun shopping(listId: Long): List<ShoppingEntry> = readableDatabase.rawQuery(
        "SELECT id,list_id,name,checked,amount,item_id FROM shopping WHERE list_id=? ORDER BY checked ASC,id DESC",
        arrayOf(listId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ShoppingEntry(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getInt(3) == 1, cursor.getInt(4), if (cursor.isNull(5)) null else cursor.getLong(5)))
        }
    }

    fun addShopping(listId: Long, name: String, amount: Int = 1, itemId: Long? = null) {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && amount > 0)
        writableDatabase.insertOrThrow("shopping", null, ContentValues().apply {
            put("list_id", listId); put("name", value); put("amount", amount)
            if (itemId != null) put("item_id", itemId)
        })
    }

    /** Commit a purchase explicitly, exactly once. Checked items are not automatically restocked. */
    fun confirmRestock(entryId: Long, listId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val entry = db.rawQuery(
                "SELECT item_id,amount,checked FROM shopping WHERE id=? AND list_id=?",
                arrayOf(entryId.toString(), listId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst() || cursor.isNull(0)) null
                else Triple(cursor.getLong(0), cursor.getInt(1), cursor.getInt(2))
            } ?: return false
            // Only checked entries can be restocked. Unlink on success to avoid duplicate application.
            if (entry.third != 1 || entry.second <= 0) return false
            val oldCount = db.rawQuery("SELECT quantity FROM items WHERE id=?", arrayOf(entry.first.toString())).use {
                if (it.moveToFirst()) it.getInt(0) else null
            } ?: return false
            val updated = QuantityRules.adjust(oldCount, entry.second) ?: return false
            if (db.update("items", ContentValues().apply { put("quantity", updated) },
                    "id=? AND quantity=?", arrayOf(entry.first.toString(), oldCount.toString())) != 1) return false
            if (db.update("shopping", ContentValues().apply { putNull("item_id") },
                    "id=? AND list_id=? AND item_id=?", arrayOf(entryId.toString(), listId.toString(), entry.first.toString())) != 1) return false
            db.setTransactionSuccessful()
            return true
        } finally { db.endTransaction() }
    }

    fun setShoppingChecked(id: Long, checked: Boolean) {
        writableDatabase.update("shopping", ContentValues().apply { put("checked", if (checked) 1 else 0) },
            "id=?", arrayOf(id.toString()))
    }

    fun deleteShopping(id: Long) {
        writableDatabase.delete("shopping", "id=?", arrayOf(id.toString()))
    }
}
