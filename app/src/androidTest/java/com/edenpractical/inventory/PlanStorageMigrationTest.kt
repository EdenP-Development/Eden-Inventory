package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** v4 plans are stored locally; no Plans UI is exposed before backup support lands. */
@RunWith(AndroidJUnit4::class)
class PlanStorageMigrationTest {
    @Test fun plansRequirementsLinkageAndCascadeRespectInventory() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.deleteDatabase("eden_inventory.db")
        InventoryDatabase(ctx).use { db ->
            val kitchen = db.inventories().single()
            val workshop = db.addInventory("Workshop")
            db.addItem(kitchen.id, "Bread", 8, 2)
            db.addItem(workshop, "Screws", 30, 5)
            val bread = db.items(kitchen.id).single()

            val recipe = db.addPlan(kitchen.id, "Toast", "recipe")
            assertTrue(db.editPlan(recipe, kitchen.id, "Cheese Toast", "recipe"))
            db.addPlanRequirement(recipe, "Bread", 2, "each", bread.id)
            db.addPlanRequirement(recipe, "Cheese", 1, "slice")
            assertEquals("Cheese Toast", db.plans(kitchen.id).single().name)
            assertTrue(db.plans(workshop).isEmpty())
            val reqs = db.planRequirements(recipe)
            assertEquals(2, reqs.size)
            assertEquals(bread.id, reqs.first().itemId)
            assertNull(reqs.last().itemId)

            try {
                db.addPlanRequirement(recipe, "Screws", 10, "each", db.items(workshop).single().id)
                fail("Cross-inventory item link should be rejected")
            } catch (_: IllegalArgumentException) { }
            assertEquals(2, db.planRequirements(recipe).size)

            assertTrue(db.deleteItem(bread.id, kitchen.id))
            val unlinked = db.planRequirements(recipe).first()
            assertNull("Deleting an item must not erase its plan requirement", unlinked.itemId)
            assertEquals("Bread", unlinked.name)
            assertTrue(db.removePlan(recipe, kitchen.id))
            assertTrue(db.planRequirements(recipe).isEmpty())
        }
    }

    @Test fun upgradeFromV3PreservesExistingStockAndShopping() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.deleteDatabase("eden_inventory.db")
        ctx.openOrCreateDatabase("eden_inventory.db", Context.MODE_PRIVATE, null).use { old ->
            old.execSQL("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
            old.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id) ON DELETE CASCADE, name TEXT NOT NULL, quantity INTEGER NOT NULL, minimum INTEGER NOT NULL)")
            old.execSQL("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
            old.execSQL("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id) ON DELETE CASCADE, name TEXT NOT NULL, checked INTEGER NOT NULL, amount INTEGER NOT NULL, item_id INTEGER REFERENCES items(id) ON DELETE SET NULL)")
            old.execSQL("INSERT INTO inventories(id,name) VALUES (1,'My Inventory')")
            old.execSQL("INSERT INTO items(id,inventory_id,name,quantity,minimum) VALUES (7,1,'Milk',4,2)")
            old.execSQL("INSERT INTO shopping_lists(id,name) VALUES (1,'Shopping List')")
            old.execSQL("INSERT INTO shopping(id,list_id,name,checked,amount,item_id) VALUES (3,1,'Milk',1,2,7)")
            old.version = 3
        }
        InventoryDatabase(ctx).use { migrated ->
            val pantry = migrated.inventories().single()
            assertEquals("My Inventory", pantry.name)
            assertEquals(4, migrated.items(pantry.id).single().quantity)
            val entry = migrated.shopping(migrated.shoppingLists().single().id).single()
            assertEquals(7L, entry.itemId)
            assertTrue(entry.checked)
            val plan = migrated.addPlan(pantry.id, "Milkshake", "recipe")
            migrated.addPlanRequirement(plan, "Milk", 1, "each", 7L)
            assertEquals(1, migrated.planRequirements(plan).size)
            assertEquals(4, migrated.readableDatabase.version)
        }
    }

    @Test fun planAndRequirementPersistAfterReopen() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.deleteDatabase("eden_inventory.db")
        val savedId = InventoryDatabase(ctx).use { db ->
            val id = db.addPlan(db.inventories().single().id, "Shelf", "build")
            db.addPlanRequirement(id, "Brackets", 4, "each")
            id
        }
        InventoryDatabase(ctx).use { db ->
            val saved = db.plans(db.inventories().single().id).single()
            assertEquals(savedId, saved.id)
            assertEquals("build", saved.kind)
            assertEquals(4, db.planRequirements(saved.id).single().amount)
        }
    }
}
