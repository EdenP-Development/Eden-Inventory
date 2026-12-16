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
    @Test fun shoppingEntryActionsStayTogetherAndCheckOffPersists() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { db ->
            db.addShopping(db.shoppingLists().single().id, "Bread", 2, null)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                press(activity, "Shopping")
                text(activity, "○ Bread × 2")
                assertSame("Frequent and secondary actions should share a row",
                    text(activity, "Got it").parent, text(activity, "Options").parent)
                assertFalse(views(activity.window.decorView).filterIsInstance<Button>()
                    .any { it.text.toString() in listOf("Edit", "Remove") })
                press(activity, "Options")
                val options = checkNotNull(activity.activeMenuDialog)
                assertTrue(options.isShowing)
                val adapter = options.listView.adapter
                assertEquals(listOf("Edit", "Remove"), (0 until adapter.count).map { adapter.getItem(it).toString() })
                options.dismiss()
                press(activity, "Got it")
                text(activity, "✓ Bread × 2")
                press(activity, "Undo")
                text(activity, "○ Bread × 2")
            }
        }
        InventoryDatabase(context).use { db ->
            val entry = db.shopping(db.shoppingLists().single().id).single()
            assertEquals("Bread", entry.name)
            assertEquals(2, entry.amount)
            assertFalse(entry.checked)
        }
    }

    @Test fun backupActionsRemainDiscoverableWithoutTakingTwoHeaderButtons() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val header = text(activity, "Menu")
                assertTrue("Menu should be an enabled button", header is Button && header.isEnabled)
                assertFalse("Export should not occupy primary header",
                    views(activity.window.decorView).filterIsInstance<Button>()
                        .any { it.text.toString() == "Export data" })
                assertFalse("Restore should not occupy primary header",
                    views(activity.window.decorView).filterIsInstance<Button>()
                        .any { it.text.toString() == "Restore data" })
                assertFalse("Backup should not occupy primary header",
                    views(activity.window.decorView).filterIsInstance<Button>()
                        .any { it.text.toString() == "Data & backup" })
                press(activity, "Menu")
                val menu = checkNotNull(activity.activeMenuDialog)
                assertTrue(menu.isShowing)
                val choices = menu.listView
                val index = (0 until choices.adapter.count).first {
                    choices.adapter.getItem(it).toString() == "Data & backup"
                }
                assertTrue(choices.performItemClick(
                    choices.adapter.getView(index, null, choices), index, choices.adapter.getItemId(index)))
                val backup = checkNotNull(activity.activeMenuDialog)
                assertNotSame(menu, backup)
                assertTrue(backup.isShowing)
                val actions = backup.listView.adapter
                assertEquals(listOf("Export data", "Restore data"),
                    (0 until actions.count).map { actions.getItem(it).toString() })
                backup.dismiss()
            }
        }
    }

}
