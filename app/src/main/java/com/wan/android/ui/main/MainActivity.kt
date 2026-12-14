package com.wan.android.ui.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.graphics.Insets
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.wan.android.R
import com.wan.android.app.GlobalViewModel
import com.wan.android.bean.CoinInfo
import com.wan.android.ui.account.AccountViewModel
import com.wan.common.router.interceptor.LoginInterceptor
import com.wan.core.base.BaseFragment
import com.wan.core.ext.appViewModels
import com.wan.core.ext.collectOnLifecycle
import com.wan.core.ext.getThemeColor
import com.wan.core.ext.showToast
import com.wan.core.router.RoutePath
import com.wan.core.router.Router
import com.wan.core.utils.AutoDensityUtils
import com.wan.core.utils.SettingUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity(), OnApplyWindowInsetsListener {
    private val globalViewModel by appViewModels<GlobalViewModel>()
    private val accountViewModel by viewModels<AccountViewModel>()
    private val mainViewModel by viewModels<MainViewModel>()

    private var themeColor by mutableIntStateOf(0)
    private var systemInsets by mutableStateOf(Insets.of(0, 0, 0, 0))
    private var userInfo by mutableStateOf<CoinInfo?>(null)
    private var isLoading by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        themeColor = getThemeColor()
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView, this)
        setContent {
            MainScreen(
                fragmentManager = supportFragmentManager,
                themeColor = themeColor,
                systemInsets = systemInsets,
                userInfo = userInfo,
                isLoading = isLoading,
                onSearch = {
                    Router.with(this)
                        .to(RoutePath.SEARCH)
                        .navigation()
                },
                onDrawerItemClick = ::onDrawerItemClick,
                onLogin = {
                    if (accountViewModel.isLogin.not()) {
                        Router.with(this)
                            .to(RoutePath.LOGIN)
                            .navigation()
                    }
                },
            )
        }
        subscribeEvent()
        subscribeUi()
    }

    override fun onApplyWindowInsets(
        view: android.view.View,
        insets: WindowInsetsCompat,
    ): WindowInsetsCompat {
        val safeAreaInsets = Insets.max(
            insets.getInsets(WindowInsetsCompat.Type.ime()),
            insets.getInsets(WindowInsetsCompat.Type.systemBars()),
        )
        systemInsets = safeAreaInsets
        dispatchWindowInsets(supportFragmentManager.fragments, safeAreaInsets)
        return WindowInsetsCompat.CONSUMED
    }

    private fun onDrawerItemClick(action: MainDrawerAction) {
        when (action) {
            MainDrawerAction.Score -> {
                Router.with(this)
                    .to(RoutePath.INTEGRAL)
                    .addInterceptor(LoginInterceptor())
                    .navigation()
            }

            MainDrawerAction.Collect -> {
                Router.with(this)
                    .to(RoutePath.COLLECT)
                    .addInterceptor(LoginInterceptor())
                    .navigation()
            }

            MainDrawerAction.Question -> {
                Router.with(this)
                    .to(RoutePath.QUESTION)
                    .navigation()
            }

            MainDrawerAction.GitHubProjects -> {
                Router.with(this)
                    .to(RoutePath.GITHUB)
                    .navigation()
            }

            MainDrawerAction.Settings -> {
                Router.with(this)
                    .to(RoutePath.SETTING)
                    .navigation()
            }

            MainDrawerAction.Logout -> accountViewModel.logout()

            MainDrawerAction.NightMode -> {
                SettingUtil.isNightMode = !SettingUtil.isNightMode
                androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                    if (SettingUtil.isNightMode) {
                        androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                    } else {
                        androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                    }
                )
                window.setWindowAnimations(R.style.WindowAnimationFadeInOut)
                recreate()
            }

            MainDrawerAction.Square -> {
                Router.with(this)
                    .to(RoutePath.SHARE_LIST)
                    .navigation()
            }

            MainDrawerAction.Todo,
            MainDrawerAction.About -> Unit
        }
    }

    private fun dispatchWindowInsets(fragments: List<Fragment>, insets: Insets) {
        fragments.forEach { fragment ->
            if (fragment is BaseFragment<*>) {
                fragment.dispatchWindowInsets(insets)
            } else {
                dispatchWindowInsets(fragment.childFragmentManager.fragments, insets)
            }
        }
    }

    private fun subscribeEvent() {
        globalViewModel.themeColor.collectOnLifecycle(this, Lifecycle.State.CREATED) {
            themeColor = getThemeColor()
        }
    }

    private fun subscribeUi() {
        mainViewModel.uiState.collectOnLifecycle(this) {
            isLoading = it.showLoading
            it.showSuccess?.let { userInfo = it.coinInfo }
            it.showError?.let(::showToast)
        }

        accountViewModel.uiState.observe(this) {
            isLoading = it.showLoading
            it.showSuccess?.let { userInfo = null }
            it.showError?.let(::showToast)
        }

        accountViewModel.isLogged.observe(this) {
            mainViewModel.getUserInfo()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView, null)
    }
}
