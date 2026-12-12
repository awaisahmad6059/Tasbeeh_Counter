
package com.tasbcount.tasbzikrcount.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TasbeehUiState(
    val count: Int,
    val dhikr: Dhikr,
    val rounds: Int = 0,
    val roundCompleted: Boolean = false,
    val darkMode: Boolean = false
)

class TasbeehViewModel(
    private val repository: TasbeehRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TasbeehUiState(
            count = repository.loadCount(),
            dhikr = repository.loadDhikr(),
            rounds = repository.loadRounds(),
            darkMode = repository.loadDarkMode()
        )
    )

    val uiState: StateFlow<TasbeehUiState> = _uiState.asStateFlow()

    fun increment() {
        val current = _uiState.value

        if (current.count >= 99) {
            val newRounds = current.rounds + 1

            repository.saveCount(0)
            repository.saveRounds(newRounds)

            _uiState.value = current.copy(
                count = 0,
                rounds = newRounds,
                roundCompleted = true
            )
        } else {
            val nextCount = current.count + 1

            repository.saveCount(nextCount)

            _uiState.value = current.copy(
                count = nextCount,
                roundCompleted = false
            )
        }
    }

    fun clearRoundAnimation() {
        _uiState.value = _uiState.value.copy(
            roundCompleted = false
        )
    }

    fun reset() {
        repository.saveCount(0)
        repository.saveRounds(0)

        _uiState.value = _uiState.value.copy(
            count = 0,
            rounds = 0,
            roundCompleted = false
        )
    }

    fun selectDhikr(dhikr: Dhikr) {
        if (_uiState.value.dhikr == dhikr) return

        repository.saveDhikr(dhikr)

        _uiState.value = _uiState.value.copy(
            dhikr = dhikr
        )
    }

    fun toggleDarkMode() {
        val enabled = !_uiState.value.darkMode

        repository.saveDarkMode(enabled)

        _uiState.value = _uiState.value.copy(
            darkMode = enabled
        )
    }

    class Factory(
        private val repository: TasbeehRepository,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TasbeehViewModel::class.java)) {
                "Unsupported ViewModel: ${modelClass.name}"
            }

            return TasbeehViewModel(repository) as T
        }
    }
}
