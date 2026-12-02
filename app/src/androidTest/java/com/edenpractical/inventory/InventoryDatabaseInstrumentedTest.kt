package com.edenpractical.inventory

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Run on an emulator/device; source-only checks do not prove these behaviors. */
@RunWith(AndroidJUnit4::class)
class InventoryDatabaseInstrumentedTest {
    private lateinit var context: Context

    @Before fun prepare() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase("eden_inventory.db")
    }

    @After fun cleanup() {
        context.deleteDatabase("eden_inventory.db")
    }

    @Test fun freshInstallAndConfirmedRestockAreSingleUse() {
        InventoryDatabase(context).use { db ->
            val inventory = db.inventories().single()
            db.addItem(inventory.id, "Diapers", 1, 2)
            val item = db.items(inventory.id).single()
            val listId = db.shoppingLists().single().id
            db.addShopping(listId, "Diapers", 3, item.id)
            val entry = db.shopping(listId).single()
            assertFalse(db.confirmRestock(entry.id, listId))
            assertEquals(1, db.items(inventory.id).single().quantity)
            db.setShoppingChecked(entry.id, true)
            assertTrue(db.confirmRestock(entry.id, listId))
            assertEquals(4, db.items(inventory.id).single().quantity)
            assertFalse(db.confirmRestock(entry.id, listId))
            assertEquals(4, db.items(inventory.id).single().quantity)
            assertNull(db.shopping(listId).single().itemId)
        }
    }

    @Test fun copiedListPreservesOriginalAndResetsCheckmarks() {
        InventoryDatabase(context).use { db ->
            val original = db.shoppingLists().single().id
            db.addShopping(original, "Eggs", 2)
            val entry = db.shopping(original).single()
            db.setShoppingChecked(entry.id, true)
            val fresh = db.copyShoppingList(original, "Next Week")
            assertTrue(db.shopping(original).single().checked)
            assertFalse(db.shopping(fresh).single().checked)
            assertEquals(2, db.shopping(fresh).single().amount)
        }
    }

    @Test fun schemaTwoUpgradePreservesExistingShoppingEntries() {
        val legacy = context.openOrCreateDatabase("eden_inventory.db", Context.MODE_PRIVATE, null)
        legacy.execSQL("CREATE TABLE inventories(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        legacy.execSQL("CREATE TABLE items(id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL, name TEXT NOT NULL, quantity INTEGER NOT NULL, minimum INTEGER NOT NULL)")
        legacy.execSQL("INSERT INTO inventories(id,name) VALUES(1,'Home')")
        legacy.execSQL("INSERT INTO items(id,inventory_id,name,quantity,minimum) VALUES(1,1,'Milk',2,1)")
        legacy.execSQL("CREATE TABLE shopping_lists(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        legacy.execSQL("INSERT INTO shopping_lists(id,name) VALUES(1,'Shopping List')")
        legacy.execSQL("CREATE TABLE shopping(id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL)")
        legacy.execSQL("INSERT INTO shopping(id,list_id,name,checked) VALUES(7,1,'Milk',1)")
        legacy.version = 2
        legacy.close()
        InventoryDatabase(context).use { db ->
            val old = db.shopping(1).single()
            assertEquals(7L, old.id)
            assertEquals("Milk", old.name)
            assertTrue(old.checked)
            assertEquals(1, old.amount)
            assertNull(old.itemId)
            assertEquals(2, db.items(1).single().quantity)
        }
    }

    @Test fun schemaOneUpgradePreservesExistingShoppingEntries() {
        val legacy = context.openOrCreateDatabase("eden_inventory.db", Context.MODE_PRIVATE, null)
        legacy.execSQL("CREATE TABLE inventories(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        legacy.execSQL("CREATE TABLE items(id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL, name TEXT NOT NULL, quantity INTEGER NOT NULL, minimum INTEGER NOT NULL)")
        legacy.execSQL("INSERT INTO inventories(id,name) VALUES(1,'Home')")
        legacy.execSQL("INSERT INTO items(id,inventory_id,name,quantity,minimum) VALUES(1,1,'Bread',5,1)")
        legacy.execSQL("CREATE TABLE shopping(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, checked INTEGER NOT NULL)")
        legacy.execSQL("INSERT INTO shopping(id,name,checked) VALUES(9,'Bread',0)")
        legacy.version = 1
        legacy.close()
        InventoryDatabase(context).use { db ->
            val old = db.shopping(1).single()
            assertEquals(9L, old.id)
            assertEquals("Bread", old.name)
            assertFalse(old.checked)
            assertEquals(1, old.amount)
            assertEquals(5, db.items(1).single().quantity)
        }
    }
    @Test fun rejectedRestockLeavesBothStockAndLinkUnchanged() {
        InventoryDatabase(context).use { db ->
            val inventoryId = db.inventories().single().id
            db.addItem(inventoryId, "Bolts", Int.MAX_VALUE, 1)
            val itemId = db.items(inventoryId).single().id
            val listId = db.shoppingLists().single().id
            db.addShopping(listId, "Bolts", 2, itemId)
            val entryId = db.shopping(listId).single().id
            db.setShoppingChecked(entryId, true)
            assertFalse(db.confirmRestock(entryId, listId))
            assertEquals(Int.MAX_VALUE, db.items(inventoryId).single().quantity)
            assertEquals(itemId, db.shopping(listId).single().itemId)
        }
    }

    @Test fun deletingLinkedStockDoesNotDeleteShoppingEntry() {
        InventoryDatabase(context).use { db ->
            val inventoryId = db.inventories().single().id
            db.addItem(inventoryId, "Screws", 20, 5)
            val itemId = db.items(inventoryId).single().id
            val listId = db.shoppingLists().single().id
            db.addShopping(listId, "Screws", 8, itemId)
            assertTrue(db.deleteItem(itemId, inventoryId))
            val entry = db.shopping(listId).single()
            assertEquals("Screws", entry.name)
            assertEquals(8, entry.amount)
            assertNull(entry.itemId)
        }
    }

    @Test fun exportedSnapshotContainsAllInventoriesAndShoppingLists() {
        InventoryDatabase(context).use { db ->
            val home = db.inventories().single()
            val workshop = db.addInventory("Workshop")
            db.addItem(home.id, "Milk", 2, 1)
            db.addItem(workshop, "Screws", 30, 10)
            val listId = db.addShoppingList("Hardware Run")
            db.addShopping(listId, "Screws", 8, db.items(workshop).single().id)
            val snapshot = org.json.JSONObject(InventoryExport.create(db.readableDatabase))
            assertEquals(InventoryExport.FORMAT, snapshot.getString("format"))
            assertEquals(InventoryExport.VERSION, snapshot.getInt("version"))
            assertEquals(2, snapshot.getJSONArray("inventories").length())
            assertEquals(2, snapshot.getJSONArray("items").length())
            assertEquals(2, snapshot.getJSONArray("shopping_lists").length())
            val entry = snapshot.getJSONArray("shopping").getJSONObject(0)
            assertEquals("Screws", entry.getString("name"))
            assertEquals(8, entry.getInt("amount"))
            assertTrue(entry.has("item_id"))
        }
    }

    @Test fun exportRestoreRoundTripPreservesMultipleInventoriesAndLinkedEntries() {
        InventoryDatabase(context).use { db ->
            val home = db.inventories().single()
            val shop = db.addInventory("Woodshop")
            db.addItem(home.id, "Eggs", 6, 2)
            db.addItem(shop, "Brackets", 14, 4)
            val bracketId = db.items(shop).single().id
            val list = db.addShoppingList("Workshop Supplies")
            db.addShopping(list, "Brackets", 3, bracketId)
            val entryId = db.shopping(list).single().id
            db.setShoppingChecked(entryId, true)
            val snapshot = InventoryExport.create(db.readableDatabase)
            val preview = InventoryRestore.preview(snapshot)
            assertEquals(2, preview.inventories)
            assertEquals(2, preview.items)
            assertEquals(2, preview.lists)
            assertEquals(1, preview.entries)

            db.addInventory("Temporary")
            db.addShopping(list, "Temporary purchase", 7)
            InventoryRestore.restore(db.writableDatabase, snapshot)
            assertEquals(2, db.inventories().size)
            assertEquals(listOf("Eggs"), db.items(home.id).map { it.name })
            assertEquals(14, db.items(shop).single().quantity)
            val restored = db.shopping(list).single()
            assertEquals(entryId, restored.id)
            assertEquals(bracketId, restored.itemId)
            assertTrue(restored.checked)
            assertEquals(3, restored.amount)
        }
    }

    @Test fun invalidReferenceIsRejectedBeforeExistingDataIsChanged() {
        InventoryDatabase(context).use { db ->
            db.addItem(db.inventories().single().id, "Saved Item", 7, 1)
            val original = InventoryExport.create(db.readableDatabase)
            val damaged = org.json.JSONObject(original)
            damaged.getJSONArray("items").getJSONObject(0).put("inventory_id", 99999)
            try {
                InventoryRestore.restore(db.writableDatabase, damaged.toString())
                fail("Invalid reference must be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(original, InventoryExport.create(db.readableDatabase))
        }
    }

    @Test fun duplicateIdsAndUnsupportedFormatCannotOverwriteRecords() {
        InventoryDatabase(context).use { db ->
            val inventoryId = db.inventories().single().id
            db.addItem(inventoryId, "Never lose this", 1, 0)
            val original = InventoryExport.create(db.readableDatabase)
            val damaged = org.json.JSONObject(original)
            damaged.put("version", 999)
            try {
                InventoryRestore.restore(db.writableDatabase, damaged.toString())
                fail("Unsupported version must be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(original, InventoryExport.create(db.readableDatabase))

            val duplicate = org.json.JSONObject(original)
            val inventories = duplicate.getJSONArray("inventories")
            inventories.put(org.json.JSONObject(inventories.getJSONObject(0).toString()))
            try {
                InventoryRestore.restore(db.writableDatabase, duplicate.toString())
                fail("Duplicate IDs must be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(original, InventoryExport.create(db.readableDatabase))
        }
    }

    @Test fun writeFailureRollsBackEntireReplacement() {
        InventoryDatabase(context).use { db ->
            val homeId = db.inventories().single().id
            db.addItem(homeId, "Existing Item", 2, 0)
            val original = InventoryExport.create(db.readableDatabase)
            val replacement = org.json.JSONObject(original)
            replacement.getJSONArray("items").getJSONObject(0).put("name", "Replacement Item")
            // Force a database error *after* restore deletes old records.
            db.writableDatabase.execSQL(
                "CREATE TRIGGER reject_replacement BEFORE INSERT ON items " +
                    "WHEN NEW.name='Replacement Item' BEGIN SELECT RAISE(ABORT,'test rollback'); END"
            )
            try {
                InventoryRestore.restore(db.writableDatabase, replacement.toString())
                fail("Injected write failure must abort restore")
            } catch (_: android.database.SQLException) { }
            assertEquals(original, InventoryExport.create(db.readableDatabase))
        }
    }

    @Test fun overlyLongWhitespacePaddedNameIsRejectedWithoutDataLoss() {
        InventoryDatabase(context).use { db ->
            val inventoryId = db.inventories().single().id
            db.addItem(inventoryId, "Keep me", 4, 1)
            val original = InventoryExport.create(db.readableDatabase)
            val modified = org.json.JSONObject(original)
            modified.getJSONArray("inventories").getJSONObject(0)
                .put("name", " ".repeat(150) + "Home")
            try {
                InventoryRestore.restore(db.writableDatabase, modified.toString())
                fail("Name over 100 characters must be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(original, InventoryExport.create(db.readableDatabase))
        }
    }

}
