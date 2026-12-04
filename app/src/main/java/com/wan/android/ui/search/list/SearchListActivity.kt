package com.wan.android.ui.search.list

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
import com.wan.android.constant.Const as AppConst
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author cy
 * Create at 2020/4/8.
 */
@AndroidEntryPoint
class SearchListActivity : ComponentActivity() {

    private val articleViewModel by viewModels<ArticleViewModel>()

    private val searchKey: String by lazy { intent.getStringExtra(AppConst.SEARCH_KEY).orEmpty() }

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SearchListScreenTheme {
                SearchListScreen(
                    articleViewModel = articleViewModel,
                    searchKey = searchKey,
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
