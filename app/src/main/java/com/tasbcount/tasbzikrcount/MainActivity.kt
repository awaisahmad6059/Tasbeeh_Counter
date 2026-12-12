
package com.tasbcount.tasbzikrcount

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tasbcount.tasbzikrcount.data.Dhikr
import com.tasbcount.tasbzikrcount.data.TasbeehPreferences
import com.tasbcount.tasbzikrcount.ui.TasbeehUiState
import com.tasbcount.tasbzikrcount.ui.TasbeehViewModel
import com.tasbcount.tasbzikrcount.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: TasbeehViewModel by viewModels {
        TasbeehViewModel.Factory(TasbeehPreferences(applicationContext))
    }

    private var renderedCount: Int? = null
    private var renderedDhikr: Dhikr? = null
    private var renderedRounds: Int? = null
    private var lastDarkMode: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val savedDarkMode = TasbeehPreferences(applicationContext).loadDarkMode()

        AppCompatDelegate.setDefaultNightMode(
            if (savedDarkMode) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        )

        setTheme(R.style.Theme_Tasbeeh)
        super.onCreate(savedInstanceState)

        configureSystemBars()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setUpAccessibility()
        setUpListeners()

        render(viewModel.uiState.value)
        observeState()
    }

    private fun configureSystemBars() {
        val dark = TasbeehPreferences(applicationContext).loadDarkMode()

        enableEdgeToEdge(
            statusBarStyle = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        )

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootScroll) { view, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                left = insets.left,
                top = insets.top,
                right = insets.right,
                bottom = insets.bottom
            )

            windowInsets
        }
    }

    private fun setUpAccessibility() {
        ViewCompat.setAccessibilityDelegate(
            binding.counterButton,
            object : AccessibilityDelegateCompat() {
                override fun onInitializeAccessibilityNodeInfo(
                    host: View,
                    info: AccessibilityNodeInfoCompat
                ) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.className = Button::class.java.name
                }
            }
        )
    }

    private fun setUpListeners() {
        binding.counterButton.setOnClickListener {
            onCounterTapped()
        }

        binding.resetButton.setOnClickListener {
            showResetDialog()
        }

        binding.dhikrCard.setOnClickListener {
            showDhikrPicker()
        }

        binding.darkModeButton.setOnClickListener {
            viewModel.toggleDarkMode()
        }
    }

    private fun onCounterTapped() {
        viewModel.increment()

        binding.counterButton.animate().cancel()
        binding.counterButton.animate()
            .scaleX(0.97f)
            .scaleY(0.97f)
            .setDuration(70L)
            .withEndAction {
                binding.counterButton.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(140L)
                    .start()
            }
            .start()
    }

    private fun showResetDialog() {
        val currentCount = viewModel.uiState.value.count
        val currentRounds = viewModel.uiState.value.rounds

        if (currentCount == 0 && currentRounds == 0) return

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reset_dialog_title)
            .setMessage(getString(R.string.reset_dialog_message, currentCount))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.reset_confirm) { _, _ ->
                viewModel.reset()
            }
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            ?.setTextColor(ContextCompat.getColor(this, R.color.error))
    }

    private fun showDhikrPicker() {
        val options = Dhikr.entries
        val labels = options.map { getString(it.nameRes) }.toTypedArray()
        val selectedIndex = options.indexOf(viewModel.uiState.value.dhikr)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.select_dhikr_title)
            .setSingleChoiceItems(labels, selectedIndex) { dialog, index ->
                viewModel.selectDhikr(options[index])
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    render(state)
                }
            }
        }
    }

    private fun render(state: TasbeehUiState) {
        val dhikrName = getString(state.dhikr.nameRes)

        binding.countText.text = state.count.toString()
        binding.counterButton.contentDescription =
            getString(R.string.counter_accessibility, state.count)

        binding.dhikrName.text = dhikrName
        binding.dhikrArabic.text = getString(state.dhikr.arabicRes)
        binding.dhikrCard.contentDescription =
            getString(R.string.dhikr_card_description, dhikrName)

        // Rounds badge
        binding.roundsBadge.apply {
            if (state.rounds > 0) {
                visibility = View.VISIBLE
                text = "×${state.rounds}"
            } else {
                visibility = View.GONE
            }
        }

        // Dark mode icon
        binding.darkModeButton.text = if (state.darkMode) "☀" else "☾"
        binding.darkModeButton.contentDescription =
            if (state.darkMode) "Switch to light mode" else "Switch to dark mode"

        // Change theme only when preference changes
        if (lastDarkMode != null && lastDarkMode != state.darkMode) {
            AppCompatDelegate.setDefaultNightMode(
                if (state.darkMode) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
        }
        lastDarkMode = state.darkMode

        // Counter animation
        if (renderedCount != null && renderedCount != state.count) {
            binding.countText.animate().cancel()
            binding.countText.scaleX = 0.88f
            binding.countText.scaleY = 0.88f
            binding.countText.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(160L)
                .start()
        }

        // Dhikr animation
        if (renderedDhikr != null && renderedDhikr != state.dhikr) {
            binding.dhikrName.animate().cancel()
            binding.dhikrName.alpha = 0.35f
            binding.dhikrName.animate()
                .alpha(1f)
                .setDuration(180L)
                .start()
        }

        // Round completion animation
        if (state.roundCompleted) {
            showRoundCompleteAnimation()
            viewModel.clearRoundAnimation()
        }

        renderedCount = state.count
        renderedDhikr = state.dhikr
        renderedRounds = state.rounds
    }

    private fun showRoundCompleteAnimation() {
        binding.roundCompleteText.apply {
            visibility = View.VISIBLE
            alpha = 0f
            scaleX = 0.75f
            scaleY = 0.75f

            animate().cancel()
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(250L)
                .withEndAction {
                    postDelayed({
                        animate()
                            .alpha(0f)
                            .setDuration(250L)
                            .withEndAction {
                                visibility = View.GONE
                            }
                            .start()
                    }, 1100L)
                }
                .start()
        }
    }
}
