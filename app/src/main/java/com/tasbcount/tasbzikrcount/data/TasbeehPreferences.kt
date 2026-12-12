
package com.tasbcount.tasbzikrcount.data

import android.content.Context
import androidx.core.content.edit

class TasbeehPreferences(context: Context) : TasbeehRepository {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadCount(): Int =
        preferences.getInt(KEY_COUNT, 0).coerceAtLeast(0)

    override fun saveCount(count: Int) {
        preferences.edit {
            putInt(KEY_COUNT, count.coerceAtLeast(0))
        }
    }

    override fun loadDhikr(): Dhikr =
        Dhikr.fromKey(preferences.getString(KEY_DHIKR, null))

    override fun saveDhikr(dhikr: Dhikr) {
        preferences.edit {
            putString(KEY_DHIKR, dhikr.storageKey)
        }
    }

    override fun loadRounds(): Int =
        preferences.getInt(KEY_ROUNDS, 0).coerceAtLeast(0)

    override fun saveRounds(rounds: Int) {
        preferences.edit {
            putInt(KEY_ROUNDS, rounds.coerceAtLeast(0))
        }
    }

    override fun loadDarkMode(): Boolean =
        preferences.getBoolean(KEY_DARK_MODE, false)

    override fun saveDarkMode(enabled: Boolean) {
        preferences.edit {
            putBoolean(KEY_DARK_MODE, enabled)
        }
    }

    companion object {
        const val PREFS_NAME = "tasbeeh_preferences"
        const val KEY_COUNT = "counter_value"
        const val KEY_DHIKR = "selected_dhikr"
        const val KEY_ROUNDS = "completed_rounds"
        const val KEY_DARK_MODE = "dark_mode_enabled"
    }
}
