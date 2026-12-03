package com.edenpractical.inventory

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * First-use workflow on an Android emulator. Creates only fake data in the
 * instrumented test app; no screenshot or human usability assertions.
 */
@RunWith(AndroidJUnit4::class)
class FirstUseUiTest {
    @Test fun shoppingWorksWithoutTrackingInventory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withText("Eden Inventory")).check(matches(isDisplayed()))
            onView(withText("Shopping")).perform(click())
            onView(withText("+ Add to list")).perform(click())
            onView(withHint("What do you need?")).perform(replaceText("Bread"), closeSoftKeyboard())
            onView(withHint("Amount (default 1)")).perform(replaceText("2"), closeSoftKeyboard())
            onView(withText("Add")).perform(click())
            onView(withText("○ Bread × 2")).check(matches(isDisplayed()))
            onView(withText("Got it")).perform(click())
            onView(withText("✓ Bread × 2")).check(matches(isDisplayed()))
            onView(withText("Undo")).perform(click())
            onView(withText("○ Bread × 2")).check(matches(isDisplayed()))
            onView(withText("Inventory")).perform(click())
            onView(withText("No items yet. Add your first item.")).check(matches(isDisplayed()))
        }
        InventoryDatabase(context).use { db ->
            assertTrue(db.items(db.inventories().single().id).isEmpty())
            val entry = db.shopping(db.shoppingLists().single().id).single()
            assertEquals("Bread", entry.name)
            assertEquals(2, entry.amount)
            assertTrue(!entry.checked)
        }
    }

    @Test fun inventoryItemSurvivesActivityRecreation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withText("+ Add item")).perform(click())
            onView(withHint("Item name")).perform(replaceText("Milk"), closeSoftKeyboard())
            onView(withHint("Quantity (default 0)")).perform(replaceText("3"), closeSoftKeyboard())
            onView(withHint("Low stock at (default 0)")).perform(replaceText("1"), closeSoftKeyboard())
            onView(withText("Save")).perform(click())
            onView(withText("Milk · 3 on hand")).check(matches(isDisplayed()))
            scenario.recreate()
            onView(withText("Milk · 3 on hand")).check(matches(isDisplayed()))
        }
        InventoryDatabase(context).use { db ->
            assertEquals(3, db.items(db.inventories().single().id).single().quantity)
        }
    }
}
