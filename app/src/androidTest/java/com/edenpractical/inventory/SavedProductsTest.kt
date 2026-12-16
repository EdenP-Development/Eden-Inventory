package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedProductsTest {
    @Test fun upgradeV6AndRestoreProductRelationships() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            val supplierId = InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                val id = SavedSuppliers(db).add("Hardware")
                db.execSQL("DROP TABLE product_preferences")
                db.execSQL("DROP INDEX shopping_product_id")
                db.execSQL("ALTER TABLE shopping DROP COLUMN product_id")
                db.execSQL("DROP INDEX items_product_id")
                db.execSQL("ALTER TABLE items DROP COLUMN product_id")
                db.execSQL("DROP INDEX plan_requirements_product_id")
                db.execSQL("ALTER TABLE plan_requirements DROP COLUMN product_id")
                db.execSQL("DROP TABLE products")
                db.version = 6
                id
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                val suppliers = SavedSuppliers(db)
                assertEquals(supplierId, suppliers.all().single().id)
                val products = SavedProducts(db)
                val ref = ProductReference.validated("Post", supplierId, "https://example.com/post", "A", "8 ft")
                val id = products.add(ref)
                val other = products.add(ProductReference.validated("Post", sku = "B"))
                assertNotEquals(id, other)
                assertTrue(runCatching { products.add(ref.copy(supplierId = Long.MAX_VALUE)) }.isFailure)
                val backup = InventoryExport.create(db)
                assertEquals(2, InventoryRestore.preview(backup).products)
                suppliers.remove(supplierId)
                assertEquals(ref.copy(supplierId = null), products.all().first { it.id == id }.reference)
                InventoryRestore.restore(db, backup)
                assertEquals(ref, products.all().first { it.id == id }.reference)
                val malformed = JSONObject(backup)
                malformed.getJSONArray("products").getJSONObject(0).put("supplier_id", Long.MAX_VALUE)
                assertTrue(runCatching { InventoryRestore.restore(db, malformed.toString()) }.isFailure)
                assertEquals(2, products.all().size)
                val legacy = JSONObject(backup).put("version", 4)
                legacy.remove("products")
                InventoryRestore.restore(db, legacy.toString())
                assertTrue(products.all().isEmpty())
                assertEquals(supplierId, suppliers.all().single().id)
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
