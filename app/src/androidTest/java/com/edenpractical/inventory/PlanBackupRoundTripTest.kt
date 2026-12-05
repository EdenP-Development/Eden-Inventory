package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** JSON v2 must preserve every Plan and requirement before Plans UI is exposed. */
@RunWith(AndroidJUnit4::class)
class PlanBackupRoundTripTest {
    @Test fun v2ExportRestoreKeepsPlanRequirementsLinksAndInventory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            val pantry = db.inventories().single()
            val workshop = db.addInventory("Workshop")
            db.addItem(pantry.id, "Bread", 8, 2)
            db.addItem(workshop, "Brackets", 30, 5)
            val bread = db.items(pantry.id).single()
            val plan = db.addPlan(pantry.id, "Lunch", "recipe")
            db.addPlanRequirement(plan, "Bread", 2, "each", bread.id)
            db.addPlanRequirement(plan, "Cheese", 1, "slice")

            val snapshot = InventoryExport.create(db.readableDatabase)
            val preview = InventoryRestore.preview(snapshot)
            assertEquals(2, preview.sourceVersion)
            assertEquals(1, preview.plans)
            assertEquals(2, preview.requirements)
            assertTrue(JSONObject(snapshot).has("plan_requirements"))
            db.addPlan(workshop, "Temporary plan", "build")
            db.addItem(workshop, "Temporary material", 50, 10)

            assertEquals(preview, InventoryRestore.restore(db.writableDatabase, snapshot))
            assertEquals(snapshot, InventoryExport.create(db.readableDatabase))
            assertEquals("Lunch", db.plans(pantry.id).single().name)
            assertEquals(2, db.planRequirements(plan).size)
            assertEquals(bread.id, db.planRequirements(plan).first().itemId)
            assertNull(db.planRequirements(plan).last().itemId)
            assertTrue(db.plans(workshop).isEmpty())
            assertFalse(db.items(workshop).any { it.name == "Temporary material" })
        }
        InventoryDatabase(context).use { db ->
            val pantry = db.inventories().single { it.name == "My Inventory" }
            assertEquals(1, db.plans(pantry.id).size)
            assertEquals(2, db.planRequirements(db.plans(pantry.id).single().id).size)
        }
    }

    @Test fun invalidV2CrossInventoryRequirementDoesNotMutateData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            val pantry = db.inventories().single()
            val workshop = db.addInventory("Workshop")
            db.addItem(workshop, "Brackets", 30, 5)
            val wrong = db.items(workshop).single().id
            val plan = db.addPlan(pantry.id, "Lunch", "recipe")
            db.addPlanRequirement(plan, "Bread", 2, "each")
            val before = InventoryExport.create(db.readableDatabase)
            val malicious = JSONObject(before)
            malicious.getJSONArray("plan_requirements").getJSONObject(0).put("item_id", wrong)
            try {
                InventoryRestore.restore(db.writableDatabase, malicious.toString())
                fail("Cross-inventory references must not restore")
            } catch (_: IllegalArgumentException) { }
            assertEquals(before, InventoryExport.create(db.readableDatabase))
            assertNull(db.planRequirements(plan).single().itemId)
        }
    }

    @Test fun legacyV1RestoresWithoutPlansAndPreviewWarns() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            val pantry = db.inventories().single()
            db.addPlan(pantry.id, "Unexported plan", "plan")
            val old = JSONObject(InventoryExport.create(db.readableDatabase))
                .put("version", 1).apply {
                    remove("plans")
                    remove("plan_requirements")
                }.toString()
            val preview = InventoryRestore.preview(old)
            assertEquals(1, preview.sourceVersion)
            assertEquals(0, preview.plans)
            assertEquals(0, preview.requirements)
            val result = InventoryRestore.restore(db.writableDatabase, old)
            assertEquals(preview, result)
            assertTrue("Legacy full replacement intentionally carries no Plans", db.plans(pantry.id).isEmpty())
        }
    }

    @Test fun malformedV2RequirementDoesNotDeleteExistingRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            val pantry = db.inventories().single()
            val plan = db.addPlan(pantry.id, "Shelf", "build")
            db.addPlanRequirement(plan, "Brackets", 3, "each")
            val before = InventoryExport.create(db.readableDatabase)
            val malformed = JSONObject(before)
            malformed.getJSONArray("plan_requirements").getJSONObject(0).put("amount", -1)
            try {
                InventoryRestore.restore(db.writableDatabase, malformed.toString())
                fail("Negative requirement amount must be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(before, InventoryExport.create(db.readableDatabase))
        }
    }
}
