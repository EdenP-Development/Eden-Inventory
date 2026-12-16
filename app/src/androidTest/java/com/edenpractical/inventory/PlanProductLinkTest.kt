package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanProductLinkTest {
    @Test fun upgradeAndRoundtripPreserveIndependentStockAndProductLinks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                store.addItem(store.inventories().single().id, "Post", 4, 0)
                val item = store.items(store.inventories().single().id).single()
                val product = SavedProducts(db).add(ProductReference.validated("Post", sku = "A"))
                val plans = SavedPlans(db)
                val plan = plans.create("Fence")
                plans.addMaterial(plan, MaterialInput("Custom post", 2, item.id))
                db.execSQL("DROP TABLE product_preferences")
                db.execSQL("DROP INDEX shopping_product_id")
                db.execSQL("ALTER TABLE shopping DROP COLUMN product_id")
                db.execSQL("DROP INDEX items_product_id")
                db.execSQL("ALTER TABLE items DROP COLUMN product_id")
                db.execSQL("DROP INDEX plan_requirements_product_id")
                db.execSQL("ALTER TABLE plan_requirements DROP COLUMN product_id")
                db.version = 7
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                val plans = SavedPlans(db)
                val plan = plans.list().single().id
                val original = plans.materials(plan).single()
                val product = SavedProducts(db).all().single().id
                assertNull(original.productId)
                assertTrue(plans.updateMaterial(plan, original.id, MaterialInput(original.name, original.amount, original.itemId, product)))
                val linked = original.copy(productId = product)
                assertEquals(linked, plans.materials(plan).single())
                val backup = InventoryExport.create(db)
                SavedProducts(db).remove(product)
                assertEquals(original, plans.materials(plan).single())
                InventoryRestore.restore(db, backup)
                assertEquals(linked, plans.materials(plan).single())
                val invalid = JSONObject(backup)
                invalid.getJSONArray("plan_requirements").getJSONObject(0).put("product_id", Long.MAX_VALUE)
                assertTrue(runCatching { InventoryRestore.restore(db, invalid.toString()) }.isFailure)
                assertEquals(linked, plans.materials(plan).single())
                val legacy = JSONObject(backup).put("version", 5)
                legacy.getJSONArray("plan_requirements").getJSONObject(0).remove("product_id")
                InventoryRestore.restore(db, legacy.toString())
                assertEquals(original, plans.materials(plan).single())
                assertEquals(4, store.items(store.inventories().single().id).single().quantity)
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
