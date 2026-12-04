package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Exercises the real SQLite export/restore engine, not the Android document picker. */
@RunWith(AndroidJUnit4::class)
class ExportRestoreRoundTripTest {
    @Test fun exportedStockAndShoppingSurviveReplacementAndInvalidInputChangesNothing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")

        InventoryDatabase(context).use { db ->
            val home = db.inventories().single()
            val workshop = db.addInventory("Workshop")
            db.addItem(home.id, "Milk", 7, 2)
            db.addItem(workshop, "Screws", 23, 5)
            val milk = db.items(home.id).single()
            val weekly = db.addShoppingList("Weekly")
            db.addShopping(weekly, "Milk", 3, milk.id)
            val checkedEntry = db.shopping(weekly).single()
            db.setShoppingChecked(checkedEntry.id, true)

            val snapshot = InventoryExport.create(db.readableDatabase)
            val counts = InventoryRestore.preview(snapshot)
            assertEquals(2, counts.inventories)
            assertEquals(2, counts.items)
            assertEquals(2, counts.lists)
            assertEquals(1, counts.entries)

            // A failed restore must not change even the intentionally modified DB.
            db.addItem(home.id, "Temporary item", 99, 1)
            val beforeInvalid = InventoryExport.create(db.readableDatabase)
            try {
                InventoryRestore.restore(db.writableDatabase, "{}")
                fail("Invalid backup must be rejected")
            } catch (_: IllegalArgumentException) {
                // Correct: all validation precedes writes.
            }
            assertEquals(beforeInvalid, InventoryExport.create(db.readableDatabase))

            val restored = InventoryRestore.restore(db.writableDatabase, snapshot)
            assertEquals(counts, restored)
            assertEquals(snapshot, InventoryExport.create(db.readableDatabase))
            assertEquals(listOf("My Inventory", "Workshop"), db.inventories().map { it.name })
            val preservedMilk = db.items(home.id).single()
            assertEquals("Milk", preservedMilk.name)
            assertEquals(7, preservedMilk.quantity)
            assertEquals(2, preservedMilk.minimum)
            assertEquals(23, db.items(workshop).single().quantity)
            val entry = db.shopping(weekly).single()
            assertEquals("Milk", entry.name)
            assertEquals(3, entry.amount)
            assertTrue(entry.checked)
            assertEquals(preservedMilk.id, entry.itemId)
            assertFalse(db.items(home.id).any { it.name == "Temporary item" })
        }

        // Reopen on-disk database and validate again, not just one open connection.
        InventoryDatabase(context).use { db ->
            assertEquals(2, db.inventories().size)
            assertEquals(2, db.inventories().sumOf { db.items(it.id).size })
            assertTrue(db.shoppingLists().flatMap { db.shopping(it.id) }.single().checked)
        }
    }
}
