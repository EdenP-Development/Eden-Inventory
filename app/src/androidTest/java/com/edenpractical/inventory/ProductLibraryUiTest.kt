package com.edenpractical.inventory

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Exercise real Activity menu callbacks; physical touch and keyboard acceptance remain separate. */
@RunWith(AndroidJUnit4::class)
class ProductLibraryUiTest {
    private fun views(root: View): Sequence<View> = sequence {
        yield(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) yieldAll(views(root.getChildAt(i)))
    }

    private fun press(activity: MainActivity, label: String) {
        val button = views(activity.window.decorView).filterIsInstance<Button>()
            .first { it.text.toString() == label }
        assertTrue(button.isEnabled)
        assertTrue(button.performClick())
    }

    private fun choices(activity: MainActivity): List<String> {
        val dialog = checkNotNull(activity.activeMenuDialog)
        assertTrue(dialog.isShowing)
        val adapter = dialog.listView.adapter
        return (0 until adapter.count).map { adapter.getItem(it).toString() }
    }

    private fun choose(activity: MainActivity, label: String) {
        val list = checkNotNull(activity.activeMenuDialog).listView
        val index = choices(activity).indexOf(label)
        assertTrue("Missing menu entry: " + label, index >= 0)
        assertTrue(list.performItemClick(list.adapter.getView(index, null, list), index, list.adapter.getItemId(index)))
    }

    @Test fun favoriteToggleReordersProductsWithoutChangingStock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        try {
            val ids = InventoryDatabase(context).use { store ->
                val products = SavedProducts(store.writableDatabase)
                val a = products.add(ProductReference.validated("Board", sku = "A"))
                val b = products.add(ProductReference.validated("Post", sku = "B"))
                store.addItem(store.inventories().single().id, "Post", 4, 1, b)
                a to b
            }
            val board = "Board · A · #${ids.first}"
            val post = "Post · B · #${ids.second}"
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { activity ->
                    press(activity, "Menu")
                    choose(activity, "Personal library")
                    choose(activity, "Products")
                    assertEquals(listOf(board, post), choices(activity))
                    choose(activity, post)
                    choose(activity, "Add favorite")
                    assertEquals(listOf("★ " + post, board), choices(activity))
                    choose(activity, "★ " + post)
                    choose(activity, "Remove favorite")
                    assertEquals(listOf(board, post), choices(activity))
                    activity.activeMenuDialog?.dismiss()
                    assertFalse(views(activity.window.decorView).filterIsInstance<Button>()
                        .any { it.text.toString() == "Product: Post" })
                    press(activity, "Options")
                    assertEquals(listOf("Edit item", "Product: Post"), choices(activity))
                    choose(activity, "Product: Post")
                }
            }
            InventoryDatabase(context).use { store ->
                assertFalse(ProductPreferences(store.readableDatabase).all()[ids.second]?.favorite == true)
                assertNull(ProductPreferences(store.readableDatabase).all()[ids.second]?.recentOrder)
                val item = store.items(store.inventories().single().id).single()
                assertEquals(4, item.quantity)
                assertEquals(ids.second, item.productId)
            }
        } finally {
            context.deleteDatabase("eden_inventory.db")
        }
    }
}
