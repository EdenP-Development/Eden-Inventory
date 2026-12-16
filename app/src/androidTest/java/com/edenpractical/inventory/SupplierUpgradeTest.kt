package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SupplierUpgradeTest {
    @Test fun actualV5UpgradeCreatesSupplierTableAndPreservesNames() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            // Reconstruct v5 from the additive schema: remove v7 and v6 tables.
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                PersonalLibrary(db).save("Fence posts")
                store.addItem(store.inventories().single().id, "Milk", 4, 0)
                db.execSQL("DROP TABLE product_preferences")
                db.execSQL("DROP INDEX shopping_product_id")
                db.execSQL("ALTER TABLE shopping DROP COLUMN product_id")
                db.execSQL("DROP INDEX items_product_id")
                db.execSQL("ALTER TABLE items DROP COLUMN product_id")
                db.execSQL("DROP INDEX plan_requirements_product_id")
                db.execSQL("ALTER TABLE plan_requirements DROP COLUMN product_id")
                db.execSQL("DROP TABLE products")
                db.execSQL("DROP TABLE suppliers")
                db.version = 5
            }
            // Reopen through SQLiteOpenHelper, not a simulated sequence of SQL.
            InventoryDatabase(context).use { store ->
                val db = store.writableDatabase
                assertEquals(11, db.version)
                assertEquals(listOf("Fence posts"), PersonalLibrary(db).names())
                assertEquals(4, store.items(store.inventories().single().id).single().quantity)
                val suppliers = SavedSuppliers(db)
                val id = suppliers.add("Hardware")
                assertEquals(id, suppliers.all().single().id)
                db.rawQuery("PRAGMA foreign_key_check", null).use { assertFalse(it.moveToFirst()) }
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
