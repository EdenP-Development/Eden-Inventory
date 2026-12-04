package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Invoked in two separate instrumentation processes around an adb install -r.
 * Ordinary test runs skip these stages unless invoked with the explicit
 * edenUpgradeStage argument; the separate rehearsal invokes them by name.
 */
@RunWith(AndroidJUnit4::class)
class UpgradePreservationTest {
    @Test fun seedForUpgrade() {
        assumeTrue("Only run in controlled upgrade rehearsal",
            InstrumentationRegistry.getArguments().getString("edenUpgradeStage") == "seed")
        val context = ApplicationProvider.getApplicationContext<Context>()
        // This only runs against a disposable emulator in the upgrade rehearsal.
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val original = store.inventories().single()
            store.addItem(original.id, "Upgrade Milk", 7, 2)
            val workshop = store.addInventory("Upgrade Workshop")
            store.addItem(workshop, "Upgrade Screws", 23, 5)
            val list = store.shoppingLists().single()
            store.addShopping(list.id, "Upgrade Bread", 3)
            val entry = store.shopping(list.id).single()
            store.setShoppingChecked(entry.id, true)
            assertTrue(store.shopping(list.id).single().checked)
        }
    }

    @Test fun verifyAfterUpgrade() {
        assumeTrue("Only run in controlled upgrade rehearsal",
            InstrumentationRegistry.getArguments().getString("edenUpgradeStage") == "verify")
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Never create test records here: missing DB is a failure.
        val dbFile = context.getDatabasePath("eden_inventory.db")
        assertTrue("Installed app database unexpectedly disappeared", dbFile.exists())
        InventoryDatabase(context).use { store ->
            val inventories = store.inventories()
            assertEquals(2, inventories.size)
            val kitchen = inventories.single { it.name == "My Inventory" }
            val workshop = inventories.single { it.name == "Upgrade Workshop" }
            val milk = store.items(kitchen.id).single()
            assertEquals("Upgrade Milk", milk.name)
            assertEquals(7, milk.quantity)
            assertEquals(2, milk.minimum)
            val screws = store.items(workshop.id).single()
            assertEquals("Upgrade Screws", screws.name)
            assertEquals(23, screws.quantity)
            assertEquals(5, screws.minimum)
            val shopping = store.shopping(store.shoppingLists().single().id).single()
            assertEquals("Upgrade Bread", shopping.name)
            assertEquals(3, shopping.amount)
            assertTrue("Checked shopping state lost after APK upgrade", shopping.checked)
        }
    }
}
