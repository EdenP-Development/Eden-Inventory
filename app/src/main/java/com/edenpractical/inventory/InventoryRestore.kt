package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject

/** Validated in-memory representation of one versioned export. */
data class RestorePreview(
    val inventories: Int, val items: Int, val lists: Int, val entries: Int,
    val plans: Int = 0, val requirements: Int = 0, val sourceVersion: Int = 2
)
private data class InventoryRow(val id: Long, val name: String)
private data class ItemRow(val id: Long, val inventoryId: Long, val name: String, val quantity: Int, val minimum: Int)
private data class ListRow(val id: Long, val name: String)
private data class EntryRow(val id: Long, val listId: Long, val name: String, val checked: Int, val amount: Int, val itemId: Long?)
private data class PlanRow(val id: Long, val inventoryId: Long, val name: String, val kind: String)
private data class PlanRequirementRow(val id: Long, val planId: Long, val itemId: Long?, val name: String, val amount: Int, val unit: String)
private data class ParsedSnapshot(
    val inventories: List<InventoryRow>,
    val items: List<ItemRow>,
    val lists: List<ListRow>,
    val entries: List<EntryRow>,
    val plans: List<PlanRow>,
    val requirements: List<PlanRequirementRow>,
    val sourceVersion: Int
) {
    fun preview() = RestorePreview(inventories.size, items.size, lists.size, entries.size,
        plans.size, requirements.size, sourceVersion)
}

/**
 * Version 1/2 snapshot restore (v1 imports no plans; v2 preserves them).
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
            for (table in listOf("plan_requirements", "plans", "shopping", "items", "shopping_lists", "inventories")) {
                db.delete(table, null, null)
            }
            for (inv in data.inventories) db.insertOrThrow("inventories", null, ContentValues().apply {
                put("id", inv.id); put("name", inv.name)
            })
            for (item in data.items) db.insertOrThrow("items", null, ContentValues().apply {
                put("id", item.id); put("inventory_id", item.inventoryId); put("name", item.name)
                put("quantity", item.quantity); put("minimum", item.minimum)
            })
            for (list in data.lists) db.insertOrThrow("shopping_lists", null, ContentValues().apply {
                put("id", list.id); put("name", list.name)
            })
            for (entry in data.entries) db.insertOrThrow("shopping", null, ContentValues().apply {
                put("id", entry.id); put("list_id", entry.listId); put("name", entry.name)
                put("checked", entry.checked); put("amount", entry.amount)
                if (entry.itemId != null) put("item_id", entry.itemId)
            })
            for (plan in data.plans) db.insertOrThrow("plans", null, ContentValues().apply {
                put("id", plan.id); put("inventory_id", plan.inventoryId)
                put("name", plan.name); put("kind", plan.kind)
            })
            for (req in data.requirements) db.insertOrThrow("plan_requirements", null, ContentValues().apply {
                put("id", req.id); put("plan_id", req.planId); put("name", req.name)
                put("amount", req.amount); put("unit", req.unit)
                if (req.itemId != null) put("item_id", req.itemId)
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
        require(root.has("version")) { "Missing export version" }
        val version = number(root, "version", 1, InventoryExport.VERSION.toLong()).toInt()

        val inventories = array(root, "inventories").map { row ->
            InventoryRow(number(row, "id", 1, Long.MAX_VALUE), name(row))
        }
        val items = array(root, "items").map { row ->
            ItemRow(number(row, "id", 1, Long.MAX_VALUE), number(row, "inventory_id", 1, Long.MAX_VALUE),
                name(row), number(row, "quantity", 0, Int.MAX_VALUE.toLong()).toInt(),
                number(row, "minimum", 0, Int.MAX_VALUE.toLong()).toInt())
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
                } else number(row, "item_id", 1, Long.MAX_VALUE))
        }

        val plans = if (version == 2) array(root, "plans").map { row ->
            val kind = row.opt("kind")
            require(kind is String && kind in setOf("recipe", "build", "kit", "plan")) { "Invalid plan kind" }
            PlanRow(number(row, "id", 1, Long.MAX_VALUE),
                number(row, "inventory_id", 1, Long.MAX_VALUE), name(row), kind)
        } else emptyList()
        val requirements = if (version == 2) array(root, "plan_requirements").map { row ->
            val unit = row.opt("unit")
            require(unit is String && Regex("[a-z][a-z0-9_-]{0,19}").matches(unit)) { "Invalid requirement unit" }
            val linked = if (row.isNull("item_id")) {
                require(row.has("item_id")) { "Missing plan item_id" }
                null
            } else number(row, "item_id", 1, Long.MAX_VALUE)
            PlanRequirementRow(number(row, "id", 1, Long.MAX_VALUE),
                number(row, "plan_id", 1, Long.MAX_VALUE), linked, name(row),
                number(row, "amount", 1, Int.MAX_VALUE.toLong()).toInt(), unit)
        } else emptyList()

        require(inventories.isNotEmpty() && lists.isNotEmpty()) { "Export needs an inventory and shopping list" }
        fun unique(ids: List<Long>) = ids.size == ids.toSet().size
        require(unique(inventories.map { it.id }) && unique(items.map { it.id }) &&
            unique(lists.map { it.id }) && unique(entries.map { it.id }) &&
            unique(plans.map { it.id }) && unique(requirements.map { it.id })) { "Duplicate record IDs" }
        val inventoryIds = inventories.map { it.id }.toHashSet()
        val itemIds = items.map { it.id }.toHashSet()
        val listIds = lists.map { it.id }.toHashSet()
        require(items.all { it.inventoryId in inventoryIds }) { "Item references unknown inventory" }
        require(entries.all { it.listId in listIds && (it.itemId == null || it.itemId in itemIds) }) {
            "Shopping entry references missing item/list"
        }
        val plansById = plans.associateBy { it.id }
        val itemsById = items.associateBy { it.id }
        require(plans.all { it.inventoryId in inventoryIds }) { "Plan references unknown inventory" }
        require(requirements.all { req ->
            val plan = plansById[req.planId] ?: return@all false
            val item = if (req.itemId == null) null else itemsById[req.itemId]
            req.itemId == null || (item != null && item.inventoryId == plan.inventoryId)
        }) { "Requirement references invalid plan or cross-inventory item" }
        return ParsedSnapshot(inventories, items, lists, entries, plans, requirements, version)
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
