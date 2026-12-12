package com.tasbcount.tasbzikrcount

import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehRepository
import com.tasbcount.tasbzikrcount.ui.TasbeehViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TasbeehViewModelTest {

    private class FakeRepository(
        var storedCount: Int = 0,
        var storedDhikr: Dhikr = Dhikr.SUBHAN_ALLAH,
    ) : TasbeehRepository {
        var countWrites = 0
        var dhikrWrites = 0

        override fun loadCount(): Int = storedCount

        override fun saveCount(count: Int) {
            storedCount = count
            countWrites++
        }

        override fun loadDhikr(): Dhikr = storedDhikr

        override fun saveDhikr(dhikr: Dhikr) {
            storedDhikr = dhikr
            dhikrWrites++
        }
    }

    @Test
    fun `initial state is loaded from repository`() {
        val repository = FakeRepository(17, Dhikr.ALHAMDULILLAH)

        val viewModel = TasbeehViewModel(repository)

        assertEquals(17, viewModel.uiState.value.count)
        assertEquals(Dhikr.ALHAMDULILLAH, viewModel.uiState.value.dhikr)
    }

    @Test
    fun `increment adds one and persists every tap`() {
        val repository = FakeRepository(0)
        val viewModel = TasbeehViewModel(repository)

        viewModel.increment()
        viewModel.increment()
        viewModel.increment()

        assertEquals(3, viewModel.uiState.value.count)
        assertEquals(3, repository.storedCount)
        assertEquals(3, repository.countWrites)
    }

    @Test
    fun `increment never overflows past max value`() {
        val repository = FakeRepository(Int.MAX_VALUE)
        val viewModel = TasbeehViewModel(repository)

        viewModel.increment()

        assertEquals(Int.MAX_VALUE, viewModel.uiState.value.count)
        assertEquals(0, repository.countWrites)
    }

    @Test
    fun `reset sets count to zero and persists it`() {
        val repository = FakeRepository(42)
        val viewModel = TasbeehViewModel(repository)

        viewModel.reset()

        assertEquals(0, viewModel.uiState.value.count)
        assertEquals(0, repository.storedCount)
        assertEquals(1, repository.countWrites)
    }

    @Test
    fun `reset at zero does not write again`() {
        val repository = FakeRepository(0)
        val viewModel = TasbeehViewModel(repository)

        viewModel.reset()

        assertEquals(0, repository.countWrites)
    }

    @Test
    fun `selecting a dhikr updates state and persists`() {
        val repository = FakeRepository(9)
        val viewModel = TasbeehViewModel(repository)

        viewModel.selectDhikr(Dhikr.DUROOD_SHARIF)

        assertEquals(Dhikr.DUROOD_SHARIF, viewModel.uiState.value.dhikr)
        assertEquals(Dhikr.DUROOD_SHARIF, repository.storedDhikr)
        assertEquals(1, repository.dhikrWrites)
        assertEquals(9, viewModel.uiState.value.count)
    }

    @Test
    fun `selecting the same dhikr does not write again`() {
        val repository = FakeRepository(0, Dhikr.ALLAHU_AKBAR)
        val viewModel = TasbeehViewModel(repository)

        viewModel.selectDhikr(Dhikr.ALLAHU_AKBAR)

        assertEquals(0, repository.dhikrWrites)
    }

    @Test
    fun `all predefined dhikr options are available`() {
        val names = Dhikr.entries.map { it.storageKey }

        assertEquals(5, names.size)
        assertEquals(
            listOf("subhan_allah", "alhamdulillah", "allahu_akbar", "astaghfirullah", "durood_sharif"),
            names,
        )
        assertNotNull(Dhikr.fromKey("allahu_akbar"))
    }
}
