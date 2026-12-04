package com.wan.android.ui.integral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.ui.main.MainViewModel
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IntegralActivity : ComponentActivity() {

    private val integralViewModel by viewModels<IntegralViewModel>()
    private val mainViewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntegralScreenTheme {
                IntegralScreen(
                    integralViewModel = integralViewModel,
                    mainViewModel = mainViewModel,
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }
}