package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingProductLinkTest {
    @Test fun upgradeV9AndPreserveShoppingSourcingIndependentlyOfRestock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                val product = SavedProducts(db).add(ProductReference.validated("Post", sku = "A"))
                val inventory = store.inventories().single().id
                store.addItem(inventory, "Post", 4, 2, product)
                val item = store.items(inventory).single()
                store.addShopping(store.shoppingLists().single().id, "Post", 3, item.id)
                db.execSQL("DROP TABLE product_preferences")
                db.execSQL("DROP INDEX shopping_product_id")
                db.execSQL("ALTER TABLE shopping DROP COLUMN product_id")
                db.version = 9
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                val list = store.shoppingLists().single().id
                val entry = store.shopping(list).single()
                val product = SavedProducts(db).all().single().id
                val inventory = store.inventories().single().id
                assertEquals(product, store.items(inventory).single().productId)
                assertNull(entry.productId)
                assertTrue(store.updateShoppingEntry(entry.id, list, entry.name, entry.amount, product))
                store.setShoppingChecked(entry.id, true)
                assertEquals(4, store.items(inventory).single().quantity)
                val copy = store.copyShoppingList(list, "Next trip")
                val copied = store.shopping(copy).single()
                assertEquals(product, copied.productId)
                assertNull(copied.itemId)
                assertFalse(copied.checked)
                assertTrue(store.confirmRestock(entry.id, list))
                assertFalse(store.confirmRestock(entry.id, list))
                assertEquals(7, store.items(inventory).single().quantity)
                val linked = store.shopping(list).single()
                assertEquals(product, linked.productId)
                assertNull(linked.itemId)
                val backup = InventoryExport.create(db)
                SavedProducts(db).remove(product)
                assertEquals(linked.copy(productId = null), store.shopping(list).single())
                InventoryRestore.restore(db, backup)
                assertEquals(linked, store.shopping(list).single())
                val invalid = JSONObject(backup)
                invalid.getJSONArray("shopping").getJSONObject(0).put("product_id", Long.MAX_VALUE)
                assertTrue(runCatching { InventoryRestore.restore(db, invalid.toString()) }.isFailure)
                assertEquals(linked, store.shopping(list).single())
                val legacy = JSONObject(backup).put("version", 7)
                val rows = legacy.getJSONArray("shopping")
                for (i in 0 until rows.length()) rows.getJSONObject(i).remove("product_id")
                InventoryRestore.restore(db, legacy.toString())
                assertEquals(linked.copy(productId = null), store.shopping(list).single())
                assertEquals(product, store.items(inventory).single().productId)
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
