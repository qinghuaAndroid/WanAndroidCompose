package com.wan.android.ui.setting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint

/**
 * 开发者配置页面
 */
@AndroidEntryPoint
class DevSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevSettingsScreen(
                onNavigateUp = onBackPressedDispatcher::onBackPressed,
            )
        }
    }
}
