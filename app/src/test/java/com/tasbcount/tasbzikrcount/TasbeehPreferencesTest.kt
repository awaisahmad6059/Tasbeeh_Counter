package com.tasbcount.tasbzikrcount

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehPreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class TasbeehPreferencesTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        rawPreferences().edit().clear().commit()
    }

    private fun rawPreferences() =
        context.getSharedPreferences(TasbeehPreferences.PREFS_NAME, Context.MODE_PRIVATE)

    @Test
    fun `empty preferences return safe defaults`() {
        val repository = TasbeehPreferences(context)

        assertEquals(0, repository.loadCount())
        assertEquals(Dhikr.SUBHAN_ALLAH, repository.loadDhikr())
    }

    @Test
    fun `count and dhikr survive a new repository instance`() {
        TasbeehPreferences(context).run {
            saveCount(27)
            saveDhikr(Dhikr.ASTAGHFIRULLAH)
        }

        val restored = TasbeehPreferences(context)

        assertEquals(27, restored.loadCount())
        assertEquals(Dhikr.ASTAGHFIRULLAH, restored.loadDhikr())
    }

    @Test
    fun `stored keys are stable`() {
        TasbeehPreferences(context).run {
            saveCount(5)
            saveDhikr(Dhikr.DUROOD_SHARIF)
        }

        assertEquals(5, rawPreferences().getInt(TasbeehPreferences.KEY_COUNT, -1))
        assertEquals(
            Dhikr.DUROOD_SHARIF.storageKey,
            rawPreferences().getString(TasbeehPreferences.KEY_DHIKR, null),
        )
    }

    @Test
    fun `unknown dhikr key falls back to first option`() {
        rawPreferences().edit().putString(TasbeehPreferences.KEY_DHIKR, "not_a_dhikr").commit()

        assertEquals(Dhikr.SUBHAN_ALLAH, TasbeehPreferences(context).loadDhikr())
    }

    @Test
    fun `corrupt negative count is treated as zero`() {
        rawPreferences().edit().putInt(TasbeehPreferences.KEY_COUNT, -12).commit()

        assertEquals(0, TasbeehPreferences(context).loadCount())
    }

    @Test
    fun `saving negative count is clamped to zero`() {
        val repository = TasbeehPreferences(context)

        repository.saveCount(-4)

        assertEquals(0, repository.loadCount())
    }

    @Test
    fun `all dhikr options round trip through preferences`() {
        val repository = TasbeehPreferences(context)

        for (dhikr in Dhikr.entries) {
            repository.saveDhikr(dhikr)
            assertEquals(dhikr, TasbeehPreferences(context).loadDhikr())
        }
    }
}
