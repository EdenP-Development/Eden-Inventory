package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedPlansTest {
    @Test fun savedPlansRoundTripAndDeletedStockPreservesRequirement() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val home = store.inventories().single()
            store.addItem(home.id, "Posts", 8, 1)
            val item = store.items(home.id).single()
            val plans = SavedPlans(store.writableDatabase)
            val plan = plans.create("Chicken run")
            val material = plans.addMaterial(plan, MaterialInput("Posts", 12, item.id))
            plans.addMaterial(plan, MaterialInput("Gate", 1))
            assertEquals(8, store.items(home.id).single().quantity)
            val backup = InventoryExport.create(store.readableDatabase)
            assertEquals(1, InventoryRestore.preview(backup).plans)
            assertEquals(2, InventoryRestore.preview(backup).materials)
            assertTrue(plans.rename(plan, "Temporary"))
            InventoryRestore.restore(store.writableDatabase, backup)
            assertEquals(backup, InventoryExport.create(store.readableDatabase))
            assertEquals("Chicken run", plans.list().single().name)
            assertTrue(store.deleteItem(item.id, home.id))
            val retained = plans.materials(plan).first { it.id == material }
            assertNull(retained.itemId)
            assertEquals("Posts", retained.name)
            assertEquals(12, retained.amount)
        }
        InventoryDatabase(context).use { store ->
            val plans = SavedPlans(store.writableDatabase)
            val plan = plans.list().single()
            assertEquals(2, plans.materials(plan.id).size)
            assertTrue(plans.delete(plan.id))
            assertTrue(plans.materials(plan.id).isEmpty())
        }
    }

    @Test fun legacyBackupAndInvalidPlanReference() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val plans = SavedPlans(store.writableDatabase)
            val plan = plans.create("Workshop")
            plans.addMaterial(plan, MaterialInput("Boards", 4))
            val original = InventoryExport.create(store.readableDatabase)
            val invalid = JSONObject(original)
            invalid.getJSONArray("plan_requirements").getJSONObject(0).put("plan_id", 9999)
            try {
                InventoryRestore.restore(store.writableDatabase, invalid.toString())
                fail("Invalid reference accepted")
            } catch (_: IllegalArgumentException) { }
            assertEquals(original, InventoryExport.create(store.readableDatabase))
            val legacy = JSONObject(original).put("version", 1)
            legacy.remove("plans")
            legacy.remove("plan_requirements")
            InventoryRestore.restore(store.writableDatabase, legacy.toString())
            assertTrue(plans.list().isEmpty())
            assertEquals(1, store.inventories().size)
        }
    }
}
