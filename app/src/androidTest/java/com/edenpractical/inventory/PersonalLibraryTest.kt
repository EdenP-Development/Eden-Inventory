package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonalLibraryTest {
    @Test fun libraryRoundTripAndLegacyReplacement() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val db = store.writableDatabase
            val library = PersonalLibrary(db)
            store.addItem(store.inventories().single().id, "Milk", 4, 0)
            assertTrue(library.save(" Milk "))
            assertFalse(library.save("MILK"))
            assertTrue(library.save("Fence posts"))
            assertEquals(listOf("Fence posts"), library.suggestions("fen"))
            val backup = InventoryExport.create(db)
            assertEquals(2, InventoryRestore.preview(backup).libraryNames)
            assertTrue(library.remove("milk"))
            InventoryRestore.restore(db, backup)
            assertEquals(listOf("Fence posts", "Milk"), library.names())
            val invalid = JSONObject(backup)
            invalid.getJSONArray("library_names").put(JSONObject().put("name", "MILK"))
            assertTrue(runCatching { InventoryRestore.restore(db, invalid.toString()) }.isFailure)
            assertEquals(2, library.names().size)
            val legacy = JSONObject(backup).put("version", 2)
            legacy.remove("library_names")
            InventoryRestore.restore(db, legacy.toString())
            assertTrue(library.names().isEmpty())
            assertEquals(4, store.items(store.inventories().single().id).single().quantity)
        }
    }
}
