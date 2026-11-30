package com.wan.android.ui.search.list

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.ui.ArticleViewModel
import com.wan.android.ui.browser.BrowserNormalActivity
import com.wan.core.utils.AutoDensityUtils
import com.wan.android.constant.Const as AppConst
import com.wan.common.constant.Const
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
                        startActivity(Intent(this, BrowserNormalActivity::class.java).apply {
                            putExtra(Const.WEB_TITLE, article.title)
                            putExtra(Const.WEB_URL, article.link)
                        })
                    },
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }
}
