package com.edenpractical.inventory

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * First-use Android view-tree smoke tests. They click the actual Activity
 * buttons on the main thread without requiring emulator window focus.
 * Data-entry/dialog interactions still need manual testing on a real device.
 */
@RunWith(AndroidJUnit4::class)
class FirstUseUiTest {
    private fun views(root: View): Sequence<View> = sequence {
        yield(root)
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) yieldAll(views(root.getChildAt(i)))
        }
    }

    private fun text(activity: Activity, label: String): TextView =
        views(activity.window.decorView).filterIsInstance<TextView>()
            .firstOrNull { it.text.toString() == label }
            ?: throw AssertionError("Missing UI label: $label")

    private fun press(activity: Activity, label: String) {
        val button = text(activity, label)
        assertTrue("Not a button: $label", button is Button)
        assertTrue("Button not enabled: $label", button.isEnabled)
        assertTrue("Click did not dispatch: $label", button.performClick())
    }

    @Test fun shoppingTabIsAvailableWithoutInventorySetup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals("Eden Inventory", text(activity, "Eden Inventory").text.toString())
                press(activity, "Shopping")
                assertTrue(text(activity, "Shopping").isSelected)
                assertFalse(text(activity, "Inventory").isSelected)
                text(activity, "+ Add to list")
                text(activity, "Your list is empty. Add milk, bread, or anything else.")
                press(activity, "Inventory")
                assertTrue(text(activity, "Inventory").isSelected)
                assertFalse(text(activity, "Shopping").isSelected)
                text(activity, "No items yet. Add your first item.")
            }
        }
        InventoryDatabase(context).use { db ->
            assertTrue(db.items(db.inventories().single().id).isEmpty())
            assertTrue(db.shopping(db.shoppingLists().single().id).isEmpty())
        }
    }

    @Test fun stockQuantityIsVisibleAfterActivityRecreationAndTabSwitching() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            val inv = db.inventories().single()
            db.addItem(inv.id, "Milk", 3, 1)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                text(activity, "Milk · 3 on hand")
                press(activity, "Shopping")
                press(activity, "Inventory")
                text(activity, "Milk · 3 on hand")
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                text(activity, "Milk · 3 on hand")
            }
        }
        InventoryDatabase(context).use { db ->
            assertEquals(3, db.items(db.inventories().single().id).single().quantity)
        }
    }
}
