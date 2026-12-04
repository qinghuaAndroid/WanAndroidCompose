package com.wan.android.app

import androidx.lifecycle.ProcessLifecycleOwner
import com.wan.android.ui.browser.BrowserNormalActivity
import com.wan.android.ui.collect.CollectActivity
import com.wan.android.ui.github.GitHubProjectsActivity
import com.wan.android.ui.integral.IntegralActivity
import com.wan.android.ui.main.MainActivity
import com.wan.android.ui.myarticle.MyArticleActivity
import com.wan.android.ui.question.QuestionActivity
import com.wan.android.ui.search.SearchActivity
import com.wan.android.ui.search.list.SearchListActivity
import com.wan.android.ui.setting.SettingActivity
import com.wan.android.ui.share.ShareListActivity
import com.wan.android.ui.splash.SplashActivity
import com.wan.android.ui.system.act.SystemActivity
import com.wan.core.app.App
import com.wan.core.router.RoutePath
import com.wan.core.router.Router
import com.wan.login.ui.LoginActivity
import dagger.hilt.android.HiltAndroidApp

/**
 * Created by cy on 2019/10/21.
 *
 * 初始化操作使用jetpack-startup
 * [ com.example.myapplication.provider.WanAppInitializer]
 */
@HiltAndroidApp
class WanApplication : App() {
    override fun onCreate() {
        super.onCreate()
        initRouter()
        ProcessLifecycleOwner.get().lifecycle.addObserver(LifecycleChecker())
    }

    private fun initRouter() {
        // 集中注册路由映射表
        Router.register(
            RoutePath.SPLASH to SplashActivity::class.java,
            RoutePath.MAIN to MainActivity::class.java,
            RoutePath.LOGIN to LoginActivity::class.java,
            RoutePath.BROWSER to BrowserNormalActivity::class.java,
            RoutePath.COLLECT to CollectActivity::class.java,
            RoutePath.GITHUB to GitHubProjectsActivity::class.java,
            RoutePath.INTEGRAL to IntegralActivity::class.java,
            RoutePath.MY_ARTICLE to MyArticleActivity::class.java,
            RoutePath.QUESTION to QuestionActivity::class.java,
            RoutePath.SEARCH to SearchActivity::class.java,
            RoutePath.SEARCH_LIST to SearchListActivity::class.java,
            RoutePath.SETTING to SettingActivity::class.java,
            RoutePath.SHARE_LIST to ShareListActivity::class.java,
            RoutePath.SYSTEM to SystemActivity::class.java
        )
    }
}
