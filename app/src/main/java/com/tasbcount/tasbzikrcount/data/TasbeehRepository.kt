
package com.tasbcount.tasbzikrcount.data

interface TasbeehRepository {
    fun loadCount(): Int
    fun saveCount(count: Int)

    fun loadDhikr(): Dhikr
    fun saveDhikr(dhikr: Dhikr)

    fun loadRounds(): Int
    fun saveRounds(rounds: Int)

    fun loadDarkMode(): Boolean
    fun saveDarkMode(enabled: Boolean)
}
