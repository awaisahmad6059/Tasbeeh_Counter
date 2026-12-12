package com.tasbcount.tasbzikrcount

import android.content.Context
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MainActivityTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun clearSavedState() {
        preferences().edit().clear().commit()
    }

    private fun preferences() =
        context.getSharedPreferences(TasbeehPreferences.PREFS_NAME, Context.MODE_PRIVATE)

    private fun idleMainLooper() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun ActivityScenario<MainActivity>.clickCounter(times: Int = 1) {
        onActivity { activity ->
            repeat(times) { activity.findViewById<View>(R.id.counterButton).performClick() }
        }
        idleMainLooper()
    }

    private fun ActivityScenario<MainActivity>.assertCount(expected: Int) {
        onActivity { activity ->
            assertEquals(
                expected.toString(),
                activity.findViewById<TextView>(R.id.countText).text.toString(),
            )
        }
    }

    private fun ActivityScenario<MainActivity>.openResetDialog(): AlertDialog {
        onActivity { activity -> activity.findViewById<View>(R.id.resetButton).performClick() }
        idleMainLooper()
        return ShadowDialog.getLatestDialog() as AlertDialog
    }

    @Test
    fun `tapping the counter increments and saves immediately`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.clickCounter(3)

            scenario.assertCount(3)
            assertEquals(3, preferences().getInt(TasbeehPreferences.KEY_COUNT, -1))
        }
    }

    @Test
    fun `saved count and dhikr are restored after app relaunch`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.clickCounter(2)
            scenario.onActivity { activity ->
                activity.findViewById<View>(R.id.dhikrCard).performClick()
            }
            idleMainLooper()
            val dialog = ShadowDialog.getLatestDialog() as AlertDialog
            val list = dialog.listView
            list.performItemClick(list, 2, list.adapter.getItemId(2))
            idleMainLooper()
        }

        assertNotNull(preferences().getString(TasbeehPreferences.KEY_DHIKR, null))

        ActivityScenario.launch(MainActivity::class.java).use { relaunched ->
            relaunched.assertCount(2)
            relaunched.onActivity { activity ->
                assertEquals(
                    activity.getString(R.string.dhikr_allahuakbar),
                    activity.findViewById<TextView>(R.id.dhikrName).text.toString(),
                )
            }
        }
    }

    @Test
    fun `reset dialog cancel keeps the current count`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.clickCounter(4)

            val dialog = scenario.openResetDialog()
            assertTrue(dialog.isShowing)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
            idleMainLooper()

            scenario.assertCount(4)
            assertEquals(4, preferences().getInt(TasbeehPreferences.KEY_COUNT, -1))
        }
    }

    @Test
    fun `reset dialog confirmation clears count and persists zero`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.clickCounter(5)

            val dialog = scenario.openResetDialog()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
            idleMainLooper()

            scenario.assertCount(0)
            assertEquals(0, preferences().getInt(TasbeehPreferences.KEY_COUNT, -1))
        }
    }

    @Test
    fun `dhikr picker shows five options and saves the choice`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.findViewById<View>(R.id.dhikrCard).performClick()
            }
            idleMainLooper()

            val dialog = ShadowDialog.getLatestDialog() as AlertDialog
            val list = dialog.listView
            assertEquals(5, list.adapter.count)

            list.performItemClick(list, 3, list.adapter.getItemId(3))
            idleMainLooper()

            scenario.onActivity { activity ->
                assertEquals(
                    activity.getString(R.string.dhikr_astaghfirullah),
                    activity.findViewById<TextView>(R.id.dhikrName).text.toString(),
                )
            }
            assertEquals(
                Dhikr.ASTAGHFIRULLAH.storageKey,
                preferences().getString(TasbeehPreferences.KEY_DHIKR, null),
            )
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h480dp-xhdpi")
    fun `layout fits a small phone without horizontal overflow or overlap`() {
        assertLayoutFitsScreen()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
    fun `layout fits a modern phone`() {
        assertLayoutFitsScreen()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h1280dp-mdpi")
    fun `layout fits a tablet`() {
        assertLayoutFitsScreen()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h360dp-xhdpi")
    fun `layout fits landscape orientation`() {
        assertLayoutFitsScreen(assertCounterAndResetVisible = true)
    }

    private fun assertLayoutFitsScreen(assertCounterAndResetVisible: Boolean = false) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                idleMainLooper()
                val root = activity.findViewById<ViewGroup>(R.id.rootScroll)
                val width = activity.resources.displayMetrics.widthPixels
                val height = activity.resources.displayMetrics.heightPixels

                root.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
                )
                root.layout(0, 0, width, height)

                val card = activity.findViewById<View>(R.id.dhikrCard)
                val counter = activity.findViewById<View>(R.id.counterButton)
                val reset = activity.findViewById<View>(R.id.resetButton)

                // Compare every view in the same coordinate space (the scroll root).
                val cardRect = Rect().also { root.offsetDescendantRectToMyCoords(card, it) }
                val counterRect = Rect().also { root.offsetDescendantRectToMyCoords(counter, it) }
                val resetRect = Rect().also { root.offsetDescendantRectToMyCoords(reset, it) }

                assertTrue("Counter must fit screen width", counterRect.width() <= width)
                assertTrue("Card must fit screen width", cardRect.right <= width)
                assertTrue("Reset must fit screen width", resetRect.right <= width)
                assertTrue("Reset must be laid out", reset.width > 0)

                val cardDoesNotCoverCounter =
                    cardRect.bottom <= counterRect.top || cardRect.right <= counterRect.left
                assertTrue(
                    "Dhikr card must not overlap the counter",
                    cardDoesNotCoverCounter,
                )

                val counterDoesNotCoverReset =
                    counterRect.bottom <= resetRect.top || counterRect.right <= resetRect.left
                assertTrue("Counter must not overlap reset", counterDoesNotCoverReset)

                if (assertCounterAndResetVisible) {
                    assertTrue(
                        "Landscape should show the whole counter without scrolling",
                        counterRect.bottom <= height,
                    )
                    assertTrue(
                        "Landscape should show the reset button without scrolling",
                        resetRect.bottom <= height,
                    )
                }
            }
        }
    }
}
