package com.wan.android.ui.setting

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.color.ColorPalette
import com.afollestad.materialdialogs.color.colorChooser
import com.afollestad.materialdialogs.lifecycle.lifecycleOwner
import com.wan.android.R
import com.wan.android.app.GlobalViewModel
import com.wan.android.ui.dev.DevSettingsScreen
import com.wan.core.ext.appViewModels
import com.wan.core.ext.getThemeColor
import com.wan.core.utils.SettingUtil
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map

private enum class SettingDestination {
    Main,
    DevSettings,
}

/**
 * @author cy
 * Create at 2020/4/10.
 */
@AndroidEntryPoint
class SettingActivity : ComponentActivity() {

    private val settingViewModel by viewModels<SettingViewModel>()
    private val globalViewModel by appViewModels<GlobalViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        settingViewModel.getCacheSize()
        setContent {
            var currentDestination by remember { mutableStateOf(SettingDestination.Main) }
            val cacheValue = settingViewModel.cacheValue.collectAsStateWithLifecycle().value
            val themeColor = remember {
                globalViewModel.themeColor.map { getThemeColor() }
            }.collectAsStateWithLifecycle(initialValue = getThemeColor()).value

            SettingScreenTheme(themeColor = Color(themeColor)) {
                if (currentDestination == SettingDestination.DevSettings) {
                    BackHandler {
                        currentDestination = SettingDestination.Main
                    }
                    DevSettingsScreen(
                        onNavigateUp = { currentDestination = SettingDestination.Main },
                    )
                } else {
                    SettingScreen(
                        cacheValue = cacheValue,
                        context = this,
                        onClearCache = { settingViewModel.clearCache() },
                        onChooseThemeColor = { setThemeColor() },
                        onNavigateToDevSettings = { currentDestination = SettingDestination.DevSettings },
                        onNavigateUp = onBackPressedDispatcher::onBackPressed,
                    )
                }
            }
        }
    }

    @SuppressLint("CheckResult")
    private fun setThemeColor() {
        MaterialDialog(this).show {
            title(R.string.choose_theme_color)
            colorChooser(
                ColorPalette.Primary,
                ColorPalette.PrimarySub
            ) { _, color ->
                SettingUtil.color = color
                globalViewModel.changeThemeColor(color)
            }
            positiveButton(R.string.done)
            negativeButton(android.R.string.cancel)
            lifecycleOwner(this@SettingActivity)
        }
    }
}
