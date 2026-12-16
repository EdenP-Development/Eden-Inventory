package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryReplenishmentTest {
    @Test fun transferToAnyListPreservesStockAndExplicitRestock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val inventory = store.inventories().single().id
                val original = store.shoppingLists().single().id
                val product = SavedProducts(store.writableDatabase).add(ProductReference.validated("Milk"))
                store.addItem(inventory, "Milk", 5, 1, product)
                val item = store.items(inventory).single()
                val other = store.addShoppingList("Groceries")
                assertEquals(other, store.transferStockToShopping(item.id, other, 2))
                assertTrue(store.shopping(original).isEmpty())
                val entry = store.shopping(other).single()
                assertEquals(item.id, entry.itemId)
                assertEquals(product, entry.productId)
                assertFalse(entry.checked)
                assertEquals(5, store.items(inventory).single().quantity)
                store.transferStockToShopping(item.id, other, 3, entry.id)
                assertEquals(3, store.shopping(other).single().amount)
                val created = store.transferStockToShopping(item.id, 0L, 1, newListName = "Bulk")
                assertEquals("Bulk", store.shoppingLists().first { it.id == created }.name)
                assertEquals(1, store.shopping(created).single().amount)
                assertFalse(store.confirmRestock(entry.id, other))
                assertEquals(5, store.items(inventory).single().quantity)
            }
        } finally { context.deleteDatabase("eden_inventory.db") }
    }

    @Test fun invalidTransferDoesNotCreateListOrChangePendingEntry() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            InventoryDatabase(context).use { store ->
                val inventory = store.inventories().single().id
                val list = store.shoppingLists().single().id
                store.addItem(inventory, "Milk", 0, 1)
                val item = store.items(inventory).single()
                store.transferStockToShopping(item.id, list, 2)
                val entry = store.shopping(list).single()
                assertTrue(runCatching { store.transferStockToShopping(item.id, list, 0) }.isFailure)
                assertTrue(runCatching { store.transferStockToShopping(Long.MAX_VALUE, 0L, 1, newListName = "Invalid") }.isFailure)
                assertTrue(runCatching { store.transferStockToShopping(item.id, list, 4, Long.MAX_VALUE) }.isFailure)
                assertEquals(1, store.shoppingLists().size)
                assertEquals(entry, store.shopping(list).single())
                assertEquals(0, store.items(inventory).single().quantity)
            }
        } finally { context.deleteDatabase("eden_inventory.db") }
    }
}
