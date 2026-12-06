package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryManagementTest {
    @Test fun renamePreservesReferencesAndDeleteProtectsStockAndLastInventory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val home = store.inventories().single()
            assertFalse(store.deleteEmptyInventory(home.id))
            val workshop = store.addInventory("Workshop")
            val empty = store.addInventory("Temporary")
            store.addItem(workshop, "Posts", 8, 1)
            val item = store.items(workshop).single()
            val plans = SavedPlans(store.writableDatabase)
            val plan = plans.create("Fence")
            plans.addMaterial(plan, MaterialInput("Posts", 12, item.id))
            val list = store.shoppingLists().single()
            store.addShopping(list.id, "Posts", 4, item.id)
            assertTrue(store.renameInventory(workshop, "Shed"))
            assertEquals("Shed", store.inventories().first { it.id == workshop }.name)
            assertFalse(store.deleteEmptyInventory(workshop))
            assertTrue(store.deleteEmptyInventory(empty))
            assertFalse(store.deleteEmptyInventory(empty))
            assertEquals(item.id, plans.materials(plan).single().itemId)
            assertEquals(item.id, store.shopping(list.id).single().itemId)
            assertEquals(8, store.items(workshop).single().quantity)
        }
    }
}
