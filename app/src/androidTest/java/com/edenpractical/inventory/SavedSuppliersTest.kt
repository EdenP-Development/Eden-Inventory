package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedSuppliersTest {
    @Test fun stableIdsAndAtomicRecovery() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val db = store.writableDatabase
            val suppliers = SavedSuppliers(db)
            val id = suppliers.add("Hardware", "https://example.com")
            assertTrue(runCatching { suppliers.add(" HARDWARE ") }.isFailure)
            assertTrue(suppliers.update(id, "Local hardware", null))
            assertEquals(id, suppliers.all().single().id)
            assertNull(suppliers.all().single().reference.website)
            PersonalLibrary(db).save("Fence posts")
            val backup = InventoryExport.create(db)
            assertEquals(1, InventoryRestore.preview(backup).suppliers)
            assertTrue(suppliers.remove(id))
            InventoryRestore.restore(db, backup)
            assertEquals(SavedSupplier(id, SupplierReference("Local hardware")), suppliers.all().single())
            val malformed = JSONObject(backup)
            malformed.getJSONArray("suppliers").getJSONObject(0).put("website", "file:///tmp/private")
            assertTrue(runCatching { InventoryRestore.restore(db, malformed.toString()) }.isFailure)
            assertEquals(id, suppliers.all().single().id)
            val legacy = JSONObject(backup).put("version", 3)
            legacy.remove("suppliers")
            InventoryRestore.restore(db, legacy.toString())
            assertTrue(suppliers.all().isEmpty())
            assertEquals(listOf("Fence posts"), PersonalLibrary(db).names())
        }
    }
}
