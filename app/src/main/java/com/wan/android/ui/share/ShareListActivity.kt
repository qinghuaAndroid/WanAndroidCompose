package com.wan.android.ui.share

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.ui.ArticleViewModel
import com.wan.android.ui.browser.BrowserNormalActivity
import com.wan.common.constant.Const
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
