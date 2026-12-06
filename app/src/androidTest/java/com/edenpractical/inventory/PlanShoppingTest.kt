package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanShoppingTest {
    @Test fun confirmedShortageTransferIsRepeatSafeAndDoesNotConsumeStock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val inv = store.inventories().single()
            store.addItem(inv.id, "Posts", 8, 0)
            val item = store.items(inv.id).single()
            val plans = SavedPlans(store.writableDatabase)
            val plan = plans.create("Fence")
            plans.addMaterial(plan, MaterialInput("Posts", 12, item.id))
            plans.addMaterial(plan, MaterialInput("Gate", 1))
            val list = store.shoppingLists().single()
            store.addShopping(list.id, "Posts", 2, item.id)
            store.addShopping(list.id, "Posts", 9)
            val transfer = PlanShopping(store.writableDatabase)
            assertEquals(1, transfer.addMissing(list.id, plan, 1))
            assertEquals(0, transfer.addMissing(list.id, plan, 1))
            assertEquals(4, store.shopping(list.id).filter { it.itemId == item.id }.sumOf { it.amount })
            assertFalse(store.shopping(list.id).any { it.name == "Gate" })
            assertEquals(8, store.items(inv.id).single().quantity)
            assertEquals(12, plans.materials(plan).first().amount)
            assertEquals(1, transfer.addMissing(list.id, plan, 2))
            assertEquals(16, store.shopping(list.id).filter { it.itemId == item.id }.sumOf { it.amount })
        }
    }
}
