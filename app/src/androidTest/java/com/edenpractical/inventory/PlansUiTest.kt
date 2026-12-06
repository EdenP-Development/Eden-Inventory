package com.edenpractical.inventory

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

@RunWith(AndroidJUnit4::class)
class PlansUiTest {
    private fun views(root: View): List<View> =
        listOf(root) + if (root is ViewGroup) (0 until root.childCount).flatMap { views(root.getChildAt(it)) } else emptyList()

    @Test fun savedPlanNavigationAndRecreation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("eden_inventory.db")
        InventoryDatabase(context).use { store ->
            val plans = SavedPlans(store.writableDatabase)
            val id = plans.create("Chicken run")
            plans.addMaterial(id, MaterialInput("Fence posts", 12))
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                fun click(name: String) {
                    views(activity.window.decorView).filterIsInstance<Button>()
                        .first { it.text.toString() == name }.performClick()
                }
                click("Plans")
                click("Chicken run")
                assertTrue(views(activity.window.decorView).filterIsInstance<TextView>()
                    .any { it.text.toString() == "Fence posts × 12" })
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val all = views(activity.window.decorView)
                assertTrue(all.filterIsInstance<TextView>().any { it.text.toString() == "Fence posts × 12" })
                all.filterIsInstance<Button>().first { it.text.toString() == "All plans" }.performClick()
                assertTrue(views(activity.window.decorView).filterIsInstance<Button>()
                    .any { it.text.toString() == "Chicken run" })
            }
        }
    }
}
