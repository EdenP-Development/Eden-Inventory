package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject

/** Validated in-memory representation of one versioned export. */
data class RestorePreview(val inventories: Int, val items: Int, val lists: Int, val entries: Int, val plans: Int = 0, val materials: Int = 0, val libraryNames: Int = 0, val suppliers: Int = 0, val products: Int = 0)
private data class InventoryRow(val id: Long, val name: String)
private data class ItemRow(val id: Long, val inventoryId: Long, val name: String, val quantity: Int, val minimum: Int, val productId: Long?)
private data class ListRow(val id: Long, val name: String)
private data class EntryRow(val id: Long, val listId: Long, val name: String, val checked: Int, val amount: Int, val itemId: Long?, val productId: Long?)
private data class ParsedSnapshot(
    val inventories: List<InventoryRow>,
    val items: List<ItemRow>,
    val lists: List<ListRow>,
    val entries: List<EntryRow>,
    val plans: List<SavedPlan>,
    val materials: List<PlanMaterial>,
    val libraryNames: List<String>,
    val suppliers: List<SavedSupplier>,
    val products: List<SavedProduct>,
    val preferences: Map<Long, ReferencePreference>
) {
    fun preview() = RestorePreview(inventories.size, items.size, lists.size, entries.size, plans.size, materials.size, libraryNames.size, suppliers.size, products.size)
}

/**
 * Version 1 through 9 snapshot restore.
 * Validation is completed before ANY writes. Replacement happens in one SQLite transaction,
 * with foreign keys enabled; a failure rolls back all changes.
 * Does NOT merge data and does NOT change database schema version.
 */
object InventoryRestore {
    const val MAX_CHARS = 4_000_000
    private const val MAX_ROWS = 20_000

    fun preview(json: String): RestorePreview = parse(json).preview()

    fun restore(db: SQLiteDatabase, json: String): RestorePreview {
        val data = parse(json) // Validate fully before starting a destructive replacement.
        require(db.isOpen && !db.isReadOnly) { "Writable database required" }
        require(db.isDatabaseIntegrityOk()) { "Database integrity check failed" }
        db.setForeignKeyConstraintsEnabled(true)
        db.beginTransaction()
        try {
            // Children before parents; use explicit IDs to preserve references.
            for (table in listOf("product_preferences", "plan_requirements", "shopping", "items", "products", "suppliers", "library_names", "plans", "shopping_lists", "inventories")) {
                db.delete(table, null, null)
            }
            for (inv in data.inventories) db.insertOrThrow("inventories", null, ContentValues().apply {
                put("id", inv.id); put("name", inv.name)
            })
            for (name in data.libraryNames) check(PersonalLibrary(db).save(name))
            for (supplier in data.suppliers) db.insertOrThrow("suppliers", null, ContentValues().apply {
                put("id", supplier.id)
                put("name", supplier.reference.name)
                put("name_key", LibraryName.key(supplier.reference.name))
                put("website", supplier.reference.website)
            })
            for (product in data.products) db.insertOrThrow("products", null, ContentValues().apply {
                put("id", product.id)
                put("name", product.reference.name)
                put("supplier_id", product.reference.supplierId)
                put("url", product.reference.url)
                put("sku", product.reference.sku)
                put("specifications", product.reference.specifications)
            })
            for ((id, preference) in data.preferences) db.insertOrThrow("product_preferences", null, ContentValues().apply {
                put("product_id", id)
                put("favorite", if (preference.favorite) 1 else 0)
                put("recent_order", preference.recentOrder)
            })
            for (item in data.items) db.insertOrThrow("items", null, ContentValues().apply {
                put("id", item.id); put("inventory_id", item.inventoryId); put("name", item.name)
                put("quantity", item.quantity); put("minimum", item.minimum)
                put("product_id", item.productId)
            })
            for (list in data.lists) db.insertOrThrow("shopping_lists", null, ContentValues().apply {
                put("id", list.id); put("name", list.name)
            })
            for (entry in data.entries) db.insertOrThrow("shopping", null, ContentValues().apply {
                put("id", entry.id); put("list_id", entry.listId); put("name", entry.name)
                put("checked", entry.checked); put("amount", entry.amount)
                if (entry.itemId != null) put("item_id", entry.itemId)
                put("product_id", entry.productId)
            })
            for (plan in data.plans) db.insertOrThrow("plans", null, ContentValues().apply {
                put("id", plan.id); put("name", plan.name)
            })
            for (material in data.materials) db.insertOrThrow("plan_requirements", null, ContentValues().apply {
                put("id", material.id); put("plan_id", material.planId); put("name", material.name)
                put("amount", material.amount)
                if (material.itemId != null) put("item_id", material.itemId)
                put("product_id", material.productId)
            })
            // Defensive FK verification (in addition to enabled FK enforcement).
            db.rawQuery("PRAGMA foreign_key_check", null).use {
                check(!it.moveToFirst()) { "Restored database contains invalid references" }
            }
            db.setTransactionSuccessful()
            return data.preview()
        } finally {
            db.endTransaction()
        }
    }

    private fun parse(text: String): ParsedSnapshot {
        require(text.isNotEmpty() && text.length <= MAX_CHARS) { "Invalid or oversized file" }
        val root = JSONObject(text)
        require(root.optString("format") == InventoryExport.FORMAT) { "Not an Eden Inventory export" }
        val version = number(root, "version", 1, InventoryExport.VERSION.toLong()).toInt()

        val inventories = array(root, "inventories").map { row ->
            InventoryRow(number(row, "id", 1, Long.MAX_VALUE), name(row))
        }
        val items = array(root, "items").map { row ->
            ItemRow(number(row, "id", 1, Long.MAX_VALUE), number(row, "inventory_id", 1, Long.MAX_VALUE),
                name(row), number(row, "quantity", 0, Int.MAX_VALUE.toLong()).toInt(),
                number(row, "minimum", 0, Int.MAX_VALUE.toLong()).toInt(),
                if (version < 7) null else {
                    require(row.has("product_id")) { "Missing product_id" }
                    if (row.isNull("product_id")) null else number(row, "product_id", 1, Long.MAX_VALUE)
                })
        }
        val lists = array(root, "shopping_lists").map { row ->
            ListRow(number(row, "id", 1, Long.MAX_VALUE), name(row))
        }
        val entries = array(root, "shopping").map { row ->
            EntryRow(number(row, "id", 1, Long.MAX_VALUE), number(row, "list_id", 1, Long.MAX_VALUE),
                name(row), number(row, "checked", 0, 1).toInt(),
                number(row, "amount", 1, Int.MAX_VALUE.toLong()).toInt(),
                if (row.isNull("item_id")) {
                    require(row.has("item_id")) { "Missing item_id" }
                    null
                } else number(row, "item_id", 1, Long.MAX_VALUE),
                if (version < 8) null else {
                    require(row.has("product_id")) { "Missing product_id" }
                    if (row.isNull("product_id")) null else number(row, "product_id", 1, Long.MAX_VALUE)
                })
        }

        require(inventories.isNotEmpty() && lists.isNotEmpty()) { "Export needs an inventory and shopping list" }
        fun unique(ids: List<Long>) = ids.size == ids.toSet().size
        require(unique(inventories.map { it.id }) && unique(items.map { it.id }) &&
            unique(lists.map { it.id }) && unique(entries.map { it.id })) { "Duplicate record IDs" }
        val inventoryIds = inventories.map { it.id }.toHashSet()
        val itemIds = items.map { it.id }.toHashSet()
        val listIds = lists.map { it.id }.toHashSet()
        require(items.all { it.inventoryId in inventoryIds }) { "Item references unknown inventory" }
        require(entries.all { it.listId in listIds && (it.itemId == null || it.itemId in itemIds) }) {
            "Shopping entry references missing item/list"
        }
        val plans = if (version == 1) emptyList() else array(root, "plans").map { row ->
            SavedPlan(number(row, "id", 1, Long.MAX_VALUE), name(row))
        }
        val materials = if (version == 1) emptyList() else array(root, "plan_requirements").map { row ->
            require(row.has("item_id")) { "Missing item_id" }
            PlanMaterial(number(row, "id", 1, Long.MAX_VALUE), number(row, "plan_id", 1, Long.MAX_VALUE),
                if (row.isNull("item_id")) null else number(row, "item_id", 1, Long.MAX_VALUE),
                name(row), number(row, "amount", 1, Int.MAX_VALUE.toLong()).toInt(),
                if (version < 6) null else {
                    require(row.has("product_id")) { "Missing product_id" }
                    if (row.isNull("product_id")) null else number(row, "product_id", 1, Long.MAX_VALUE)
                })
        }
        require(unique(plans.map { it.id }) && unique(materials.map { it.id })) { "Duplicate plan IDs" }
        val planIds = plans.map { it.id }.toHashSet()
        require(materials.all { it.planId in planIds && (it.itemId == null || it.itemId in itemIds) }) {
            "Material references missing plan/item"
        }
        val libraryNames = if (version < 3) emptyList() else array(root, "library_names").map { row ->
            LibraryName.display(name(row))
        }
        require(libraryNames.map(LibraryName::key).toSet().size == libraryNames.size) { "Duplicate reusable names" }
        val suppliers = if (version < 4) emptyList() else array(root, "suppliers").map { row ->
            require(row.has("website")) { "Missing website" }
            val website = if (row.isNull("website")) null else {
                val raw = row.get("website")
                require(raw is String) { "Invalid website type" }
                raw
            }
            SavedSupplier(number(row, "id", 1, Long.MAX_VALUE), SupplierReference.validated(name(row), website))
        }
        require(unique(suppliers.map { it.id })) { "Duplicate supplier IDs" }
        require(suppliers.map { LibraryName.key(it.reference.name) }.toSet().size == suppliers.size) { "Duplicate supplier names" }
        val products = if (version < 5) emptyList() else array(root, "products").map { row ->
            require(row.has("supplier_id")) { "Missing supplier_id" }
            val supplierId = if (row.isNull("supplier_id")) null else number(row, "supplier_id", 1, Long.MAX_VALUE)
            SavedProduct(number(row, "id", 1, Long.MAX_VALUE), ProductReference.validated(
                name(row), supplierId, optionalString(row, "url"), optionalString(row, "sku"),
                optionalString(row, "specifications")))
        }
        require(unique(products.map { it.id })) { "Duplicate product IDs" }
        val supplierIds = suppliers.map { it.id }.toHashSet()
        require(products.all { it.reference.supplierId == null || it.reference.supplierId in supplierIds }) {
            "Product references missing supplier"
        }
        val productIds = products.map { it.id }.toHashSet()
        require(entries.all { it.productId == null || it.productId in productIds }) { "Shopping entry references missing product" }
        require(items.all { it.productId == null || it.productId in productIds }) { "Item references missing product" }
        require(materials.all { it.productId == null || it.productId in productIds }) { "Material references missing product" }
        val preferenceRows = if (version < 9) emptyList() else array(root, "product_preferences").map { row ->
            val id = number(row, "product_id", 1, Long.MAX_VALUE)
            require(id in productIds) { "Preference references missing product" }
            require(row.has("recent_order")) { "Missing recent_order" }
            id to ReferencePreference(number(row, "favorite", 0, 1) == 1L,
                if (row.isNull("recent_order")) null else number(row, "recent_order", 1, Long.MAX_VALUE))
        }
        require(unique(preferenceRows.map { it.first })) { "Duplicate product preferences" }
        return ParsedSnapshot(inventories, items, lists, entries, plans, materials, libraryNames, suppliers, products, preferenceRows.toMap())
    }

    private fun optionalString(row: JSONObject, key: String): String? {
        require(row.has(key)) { "Missing $key" }
        if (row.isNull(key)) return null
        val value = row.get(key)
        require(value is String) { "Invalid $key type" }
        return value
    }

    private fun name(row: JSONObject): String {
        val value = row.opt("name")
        require(value is String && value.isNotBlank() && value.length <= 100) { "Invalid name" }
        return value
    }

    private fun array(root: JSONObject, key: String): List<JSONObject> {
        val arr: JSONArray = root.getJSONArray(key)
        require(arr.length() <= MAX_ROWS) { "Too many records" }
        return (0 until arr.length()).map { arr.getJSONObject(it) }
    }

    /** Reject floats, booleans and strings masquerading as integers. */
    private fun number(row: JSONObject, key: String, min: Long, max: Long): Long {
        require(row.has(key)) { "Missing $key" }
        val value = row.get(key)
        require(value is Number && value !is Double && value !is Float) { "Invalid $key type" }
        val parsed = value.toString().toLongOrNull()
        require(parsed != null && parsed in min..max) { "Out-of-range $key" }
        return parsed
    }
}
