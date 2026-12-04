package com.wan.android.ui.system.act

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.constant.Const
import com.wan.android.ui.ArticleViewModel
import com.wan.core.router.RoutePath
import com.wan.core.router.Router
import com.wan.core.utils.AutoDensityUtils
import com.wan.common.constant.Const as CommonConst
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author cy
 * Create at 2020/4/8.
 */
@AndroidEntryPoint
class SystemActivity : ComponentActivity() {

    private val articleViewModel by viewModels<ArticleViewModel>()

    private val cid: Int by lazy { intent.getIntExtra(Const.SYSTEM_ID, 0) }
    private val systemTitle: String? by lazy { intent.getStringExtra(Const.SYSTEM_TITLE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SystemScreenTheme {
                SystemScreen(
                    articleViewModel = articleViewModel,
                    cid = cid,
                    title = systemTitle,
                    onOpenArticle = { article ->
                        Router.with(this)
                            .to(RoutePath.BROWSER)
                            .withString(CommonConst.WEB_TITLE, article.title)
                            .withString(CommonConst.WEB_URL, article.link)
                            .navigation()
                    },
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }
}
