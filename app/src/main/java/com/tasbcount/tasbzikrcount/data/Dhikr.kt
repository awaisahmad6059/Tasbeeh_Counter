package com.tasbcount.tasbzikrcount.data

import androidx.annotation.StringRes
import com.tasbcount.tasbzikrcount.R

/**
 * The fixed set of dhikr a user can choose from. The stable [storageKey] is what
 * gets persisted, so display names can change without losing saved selections.
 */
enum class Dhikr(
    val storageKey: String,
    @param:StringRes val nameRes: Int,
    @param:StringRes val arabicRes: Int,
) {
    SUBHAN_ALLAH(
        storageKey = "subhan_allah",
        nameRes = R.string.dhikr_subhanallah,
        arabicRes = R.string.dhikr_subhanallah_arabic,
    ),
    ALHAMDULILLAH(
        storageKey = "alhamdulillah",
        nameRes = R.string.dhikr_alhamdulillah,
        arabicRes = R.string.dhikr_alhamdulillah_arabic,
    ),
    ALLAHU_AKBAR(
        storageKey = "allahu_akbar",
        nameRes = R.string.dhikr_allahuakbar,
        arabicRes = R.string.dhikr_allahuakbar_arabic,
    ),
    ASTAGHFIRULLAH(
        storageKey = "astaghfirullah",
        nameRes = R.string.dhikr_astaghfirullah,
        arabicRes = R.string.dhikr_astaghfirullah_arabic,
    ),
    DUROOD_SHARIF(
        storageKey = "durood_sharif",
        nameRes = R.string.dhikr_durood,
        arabicRes = R.string.dhikr_durood_arabic,
    ),
    ;

    companion object {
        /** Falls back to the first dhikr when stored data is missing or unknown. */
        fun fromKey(key: String?): Dhikr =
            entries.firstOrNull { it.storageKey == key } ?: entries.first()
    }
}
