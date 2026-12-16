package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryProductLinkTest {
    @Test fun upgradeV8AndRestoreIndependentLinks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                val inventory = store.inventories().single().id
                store.addItem(inventory, "Post", 4, 2)
                val item = store.items(inventory).single()
                val product = SavedProducts(db).add(ProductReference.validated("Post", sku = "A"))
                val plans = SavedPlans(db)
                plans.addMaterial(plans.create("Fence"), MaterialInput("Post", 8, item.id, product))
                db.execSQL("DROP TABLE product_preferences")
                db.execSQL("DROP INDEX shopping_product_id")
                db.execSQL("ALTER TABLE shopping DROP COLUMN product_id")
                db.execSQL("DROP INDEX items_product_id")
                db.execSQL("ALTER TABLE items DROP COLUMN product_id")
                db.version = 8
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                val inventory = store.inventories().single().id
                val original = store.items(inventory).single()
                val product = SavedProducts(db).all().single().id
                val plans = SavedPlans(db)
                val material = plans.materials(plans.list().single().id).single()
                assertEquals(product, material.productId)
                assertNull(original.productId)
                assertTrue(store.updateItem(original.id, inventory, original.name, 4, 2, product))
                assertTrue(store.adjustItem(original.id, 1))
                val linked = original.copy(quantity = 5, productId = product)
                assertEquals(linked, store.items(inventory).single())
                val backup = InventoryExport.create(db)
                SavedProducts(db).remove(product)
                assertEquals(linked.copy(productId = null), store.items(inventory).single())
                assertEquals(material.copy(productId = null), plans.materials(material.planId).single())
                InventoryRestore.restore(db, backup)
                assertEquals(linked, store.items(inventory).single())
                assertEquals(material, plans.materials(material.planId).single())
                val invalid = JSONObject(backup)
                invalid.getJSONArray("items").getJSONObject(0).put("product_id", Long.MAX_VALUE)
                assertTrue(runCatching { InventoryRestore.restore(db, invalid.toString()) }.isFailure)
                assertEquals(linked, store.items(inventory).single())
                val legacy = JSONObject(backup).put("version", 6)
                legacy.getJSONArray("items").getJSONObject(0).remove("product_id")
                InventoryRestore.restore(db, legacy.toString())
                assertEquals(linked.copy(productId = null), store.items(inventory).single())
                assertEquals(material, plans.materials(material.planId).single())
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
