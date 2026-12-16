package com.edenpractical.inventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Inventory(val id: Long, val name: String)
data class StockItem(val id: Long, val inventoryId: Long, val name: String, val quantity: Int, val minimum: Int, val productId: Long? = null)
data class ShoppingList(val id: Long, val name: String)
data class ShoppingEntry(val id: Long, val listId: Long, val name: String, val checked: Boolean, val amount: Int, val itemId: Long?, val productId: Long? = null)

class InventoryDatabase(context: Context) : SQLiteOpenHelper(context, "eden_inventory.db", null, 11) {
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
        createPlanTables(db)
        createLibraryTable(db)
        createSupplierTable(db)
        createProductTable(db)
        addPlanProductLink(db)
        addInventoryProductLink(db)
        addShoppingProductLink(db)
        createProductPreferences(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 1 || oldVersion > 10 || newVersion != 11) throw IllegalStateException("Unsupported migration $oldVersion -> $newVersion")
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
        if (oldVersion <= 3) createPlanTables(db)
        if (oldVersion <= 4) createLibraryTable(db)
        if (oldVersion <= 5) createSupplierTable(db)
        if (oldVersion <= 6) createProductTable(db)
        if (oldVersion <= 7) addPlanProductLink(db)
        if (oldVersion <= 8) addInventoryProductLink(db)
        if (oldVersion <= 9) addShoppingProductLink(db)
        createProductPreferences(db)
    }

    private fun createPlanTables(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE plans (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100))")
        db.execSQL("CREATE TABLE plan_requirements (id INTEGER PRIMARY KEY AUTOINCREMENT, plan_id INTEGER NOT NULL REFERENCES plans(id) ON DELETE CASCADE, item_id INTEGER REFERENCES items(id) ON DELETE SET NULL, name TEXT NOT NULL CHECK(length(trim(name)) BETWEEN 1 AND 100), amount INTEGER NOT NULL CHECK(amount BETWEEN 1 AND 2147483647))")
        db.execSQL("CREATE INDEX plan_requirements_plan_id ON plan_requirements(plan_id)")
    }

    private fun createLibraryTable(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE library_names (name_key TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL CHECK(length(name) BETWEEN 1 AND 100))")
    }

    private fun createSupplierTable(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE suppliers (id INTEGER PRIMARY KEY AUTOINCREMENT, name_key TEXT NOT NULL UNIQUE, name TEXT NOT NULL CHECK(length(name) BETWEEN 1 AND 100), website TEXT CHECK(website IS NULL OR length(website) BETWEEN 1 AND 2048))")
    }

    private fun createProductTable(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(name) BETWEEN 1 AND 100), supplier_id INTEGER REFERENCES suppliers(id) ON DELETE SET NULL, url TEXT CHECK(url IS NULL OR length(url) BETWEEN 1 AND 2048), sku TEXT CHECK(sku IS NULL OR length(sku) BETWEEN 1 AND 100), specifications TEXT CHECK(specifications IS NULL OR length(specifications) BETWEEN 1 AND 500))")
        db.execSQL("CREATE INDEX products_supplier_id ON products(supplier_id)")
    }

    private fun addPlanProductLink(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE plan_requirements ADD COLUMN product_id INTEGER REFERENCES products(id) ON DELETE SET NULL")
        db.execSQL("CREATE INDEX plan_requirements_product_id ON plan_requirements(product_id)")
    }

    private fun addInventoryProductLink(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE items ADD COLUMN product_id INTEGER REFERENCES products(id) ON DELETE SET NULL")
        db.execSQL("CREATE INDEX items_product_id ON items(product_id)")
    }

    private fun addShoppingProductLink(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE shopping ADD COLUMN product_id INTEGER REFERENCES products(id) ON DELETE SET NULL")
        db.execSQL("CREATE INDEX shopping_product_id ON shopping(product_id)")
    }

    private fun createProductPreferences(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE product_preferences (product_id INTEGER PRIMARY KEY REFERENCES products(id) ON DELETE CASCADE, favorite INTEGER NOT NULL DEFAULT 0 CHECK(favorite IN (0,1)), recent_order INTEGER CHECK(recent_order IS NULL OR recent_order > 0))")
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

    fun renameInventory(id: Long, name: String): Boolean {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100)
        return writableDatabase.update("inventories", ContentValues().apply { put("name", value) },
            "id=?", arrayOf(id.toString())) == 1
    }

    /** Empty inventories only: never silently discard stock or detach material links.
     * The final inventory must remain so the home and restore flows have a valid selection. */
    fun deleteEmptyInventory(id: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val affected = db.delete("inventories",
                "id=? AND (SELECT COUNT(*) FROM inventories)>1 AND NOT EXISTS (SELECT 1 FROM items WHERE inventory_id=?)",
                arrayOf(id.toString(), id.toString()))
            db.setTransactionSuccessful()
            return affected == 1
        } finally { db.endTransaction() }
    }

    fun items(inventoryId: Long): List<StockItem> = readableDatabase.rawQuery(
        "SELECT id,inventory_id,name,quantity,minimum,product_id FROM items WHERE inventory_id=? ORDER BY name COLLATE NOCASE,id",
        arrayOf(inventoryId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(StockItem(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4), if (cursor.isNull(5)) null else cursor.getLong(5)))
        }
    }

    fun addItem(inventoryId: Long, name: String, quantity: Int, minimum: Int, productId: Long? = null) {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && quantity >= 0 && minimum >= 0 && (productId == null || productId > 0))
        writableDatabase.insertOrThrow("items", null, ContentValues().apply {
            put("inventory_id", inventoryId); put("name", value); put("quantity", quantity); put("minimum", minimum)
            put("product_id", productId)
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

    fun updateItem(id: Long, inventoryId: Long, name: String, quantity: Int, minimum: Int, productId: Long? = null): Boolean {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && quantity >= 0 && minimum >= 0 && (productId == null || productId > 0))
        val affected = writableDatabase.update("items", ContentValues().apply {
            put("name", value); put("quantity", quantity); put("minimum", minimum)
            put("product_id", productId)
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
                "INSERT INTO shopping(list_id,name,checked,amount,item_id,product_id) " +
                    "SELECT ?,name,0,amount,NULL,product_id FROM shopping WHERE list_id=? ORDER BY id",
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
    fun updateShoppingEntry(entryId: Long, listId: Long, newName: String, newAmount: Int, productId: Long? = null): Boolean {
        val value = newName.trim()
        require(value.isNotEmpty() && value.length <= 100 && newAmount > 0 && (productId == null || productId > 0))
        return writableDatabase.update("shopping",
            ContentValues().apply { put("name", value); put("amount", newAmount); put("product_id", productId) },
            "id=? AND list_id=?", arrayOf(entryId.toString(), listId.toString())) == 1
    }

    fun shopping(listId: Long): List<ShoppingEntry> = readableDatabase.rawQuery(
        "SELECT id,list_id,name,checked,amount,item_id,product_id FROM shopping WHERE list_id=? ORDER BY checked ASC,id DESC",
        arrayOf(listId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(ShoppingEntry(cursor.getLong(0), cursor.getLong(1), cursor.getString(2), cursor.getInt(3) == 1, cursor.getInt(4), if (cursor.isNull(5)) null else cursor.getLong(5), if (cursor.isNull(6)) null else cursor.getLong(6)))
        }
    }

    fun addShopping(listId: Long, name: String, amount: Int = 1, itemId: Long? = null, productId: Long? = null) {
        val value = name.trim()
        require(value.isNotEmpty() && value.length <= 100 && amount > 0 && (productId == null || productId > 0))
        writableDatabase.insertOrThrow("shopping", null, ContentValues().apply {
            put("list_id", listId); put("name", value); put("amount", amount)
            if (itemId != null) put("item_id", itemId)
            put("product_id", productId)
        })
    }

    /** Explicit replenishment from current stock identity. Never changes stock or checked entries.
     * When updating, only an unchecked entry linked to the same item in the chosen list is eligible. */
    fun transferStockToShopping(itemId: Long, listId: Long, amount: Int, replacePendingId: Long? = null, newListName: String? = null): Long {
        require(amount > 0)
        require(newListName == null || replacePendingId == null)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val source = db.rawQuery("SELECT name,product_id FROM items WHERE id=?", arrayOf(itemId.toString())).use {
                require(it.moveToFirst()) { "Inventory item no longer exists" }
                it.getString(0) to if (it.isNull(1)) null else it.getLong(1)
            }
            val destination = if (newListName != null) addShoppingList(newListName) else listId
            require(shoppingLists().any { it.id == destination }) { "Shopping list no longer exists" }
            if (replacePendingId == null) {
                addShopping(destination, source.first, amount, itemId, source.second)
            } else {
                check(db.update("shopping", ContentValues().apply { put("amount", amount) },
                    "id=? AND list_id=? AND item_id=? AND checked=0",
                    arrayOf(replacePendingId.toString(), destination.toString(), itemId.toString())) == 1) {
                    "Pending linked entry no longer exists"
                }
            }
            db.setTransactionSuccessful()
            return destination
        } finally { db.endTransaction() }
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
