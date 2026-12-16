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

    @Test fun navigationFitsNarrowWidth() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val tabs = views(activity.window.decorView).filterIsInstance<Button>()
                    .filter { it.contentDescription?.toString()?.contains(" tab") == true }
                assertEquals(3, tabs.size)
                val density = activity.resources.displayMetrics.density
                val narrow = (90 * density).toInt()
                tabs.forEach { button ->
                    button.measure(View.MeasureSpec.makeMeasureSpec(narrow, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec((52 * density + 0.5f).toInt(), View.MeasureSpec.EXACTLY))
                    button.layout(0, 0, button.measuredWidth, button.measuredHeight)
                    assertEquals(1, button.lineCount)
                    assertFalse(button.isAllCaps)
                    assertTrue(button.measuredHeight >= (48 * density).toInt())
                    val layout = button.layout
                    assertNotNull(layout)
                    assertEquals(0, layout.getEllipsisCount(0))
                    assertTrue(layout.getLineWidth(0) <= button.width - button.totalPaddingLeft - button.totalPaddingRight)
                }
            }
        }
    }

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
                val detail = views(activity.window.decorView)
                assertTrue(detail.filterIsInstance<TextView>().any { it.text.toString() == "0 ready · 0 short · 1 unknown" })
                assertTrue(detail.filterIsInstance<Button>().any { it.text.toString() == "Availability details" })
                assertTrue(detail.filterIsInstance<Button>().any { it.text.toString() == "Options" })
                assertFalse(detail.filterIsInstance<Button>().any { it.text.toString() == "Delete plan" })
                assertTrue(views(activity.window.decorView).filterIsInstance<TextView>()
                    .any { it.text.toString() == "Fence posts × 12" })
                assertTrue(detail.filterIsInstance<TextView>().any { it.text.toString() == "Not linked to stock" })
                assertFalse(detail.filterIsInstance<Button>().any { it.text.toString() in listOf("Edit", "Remove") })
                click("Material options")
                val options = checkNotNull(activity.activeMenuDialog)
                assertTrue(options.isShowing)
                val adapter = options.listView.adapter
                assertEquals(listOf("Edit material", "Remove material"),
                    (0 until adapter.count).map { adapter.getItem(it).toString() })
                options.dismiss()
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
