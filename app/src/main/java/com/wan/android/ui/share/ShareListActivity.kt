package com.wan.android.ui.share

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.ui.ArticleViewModel
import com.wan.common.constant.Const
import com.wan.core.router.RoutePath
import com.wan.core.router.Router
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author cy
 * Create at 2020/4/15.
 */
@AndroidEntryPoint
class ShareListActivity : ComponentActivity() {

    private val articleViewModel by viewModels<ArticleViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShareListScreenTheme {
                ShareListScreen(
                    articleViewModel = articleViewModel,
                    onOpenArticle = { article ->
                        Router.with(this)
                            .to(RoutePath.BROWSER)
                            .withString(Const.WEB_TITLE, article.title)
                            .withString(Const.WEB_URL, article.link)
                            .navigation()
                    },
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }
}
