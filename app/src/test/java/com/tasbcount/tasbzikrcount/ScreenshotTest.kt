package com.tasbcount.tasbzikrcount

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehPreferences
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the real XML screen into PNGs so layout and visual details can be
 * reviewed without an emulator. These are layout renders, not device screenshots.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class ScreenshotTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun seedState() {
        context.getSharedPreferences(TasbeehPreferences.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(TasbeehPreferences.KEY_COUNT, 33)
            .putString(TasbeehPreferences.KEY_DHIKR, Dhikr.ALHAMDULILLAH.storageKey)
            .commit()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun phone() = capture("phone-360x800")

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
    fun largePhone() = capture("phone-411x891")

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h568dp-xhdpi")
    fun smallPhone() = capture("phone-small-320x568")

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h1280dp-mdpi")
    fun tablet() = capture("tablet-800x1280")

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h360dp-xhdpi")
    fun landscape() = capture("phone-landscape-800x360")

    private fun capture(name: String) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                shadowOf(Looper.getMainLooper()).idle()
                val content = activity.findViewById<View>(android.R.id.content)
                val width = activity.resources.displayMetrics.widthPixels
                val height = activity.resources.displayMetrics.heightPixels

                content.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
                )
                content.layout(0, 0, width, height)
                shadowOf(Looper.getMainLooper()).idle()

                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                content.draw(Canvas(bitmap))

                val outputDir = File(
                    System.getProperty("tasbeeh.screenshotDir")
                        ?: "build/reports/screenshots",
                ).apply { mkdirs() }
                FileOutputStream(File(outputDir, "$name.png")).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                bitmap.recycle()
            }
        }
    }
}
