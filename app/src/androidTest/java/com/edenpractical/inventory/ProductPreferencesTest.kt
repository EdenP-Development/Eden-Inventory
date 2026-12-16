package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductPreferencesTest {
    @Test fun upgradePersistRestoreAndDelete() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                val id = SavedProducts(db).add(ProductReference.validated("Post"))
                store.addItem(store.inventories().single().id, "Post", 4, 1, id)
                db.execSQL("DROP TABLE product_preferences")
                db.version = 10
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                val a = SavedProducts(db).all().single().id
                val b = SavedProducts(db).add(ProductReference.validated("Board"))
                val prefs = ProductPreferences(db)
                assertTrue(prefs.all().isEmpty())
                prefs.setFavorite(a, true)
                prefs.markUsed(a)
                prefs.markUsed(b)
                prefs.setFavorite(a, false)
                assertEquals(ReferencePreference(false, 1), prefs.all()[a])
                assertEquals(ReferencePreference(false, 2), prefs.all()[b])
                prefs.setFavorite(a, true)
            }
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                val a = SavedProducts(db).all().first { it.reference.name == "Post" }.id
                val b = SavedProducts(db).all().first { it.reference.name == "Board" }.id
                val prefs = ProductPreferences(db)
                assertEquals(ReferencePreference(true, 1), prefs.all()[a])
                prefs.markUsed(a)
                assertEquals(ReferencePreference(true, 3), prefs.all()[a])
                val expected = prefs.all()
                val backup = InventoryExport.create(db)
                SavedProducts(db).remove(a)
                assertFalse(prefs.all().containsKey(a))
                assertEquals(4, store.items(store.inventories().single().id).single().quantity)
                InventoryRestore.restore(db, backup)
                assertEquals(expected, prefs.all())
                val invalid = JSONObject(backup)
                invalid.getJSONArray("product_preferences").getJSONObject(0).put("product_id", Long.MAX_VALUE)
                assertTrue(runCatching { InventoryRestore.restore(db, invalid.toString()) }.isFailure)
                assertEquals(expected, prefs.all())
                val overflow = JSONObject(backup)
                overflow.getJSONArray("product_preferences").getJSONObject(0).put("recent_order", Long.MAX_VALUE)
                InventoryRestore.restore(db, overflow.toString())
                prefs.markUsed(b)
                assertEquals(3L, prefs.all()[b]?.recentOrder)
                val legacy = JSONObject(backup).put("version", 8)
                legacy.remove("product_preferences")
                InventoryRestore.restore(db, legacy.toString())
                assertTrue(prefs.all().isEmpty())
                assertEquals(a, store.items(store.inventories().single().id).single().productId)
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
