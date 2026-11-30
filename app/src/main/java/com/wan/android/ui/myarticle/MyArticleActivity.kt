package com.wan.android.ui.myarticle

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.ui.browser.BrowserNormalActivity
import com.wan.common.constant.Const
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author cy
 * Create at 2020/4/15.
 */
@AndroidEntryPoint
class MyArticleActivity : ComponentActivity() {

    private val myArticleViewModel by viewModels<MyArticleViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyArticleScreenTheme {
                MyArticleScreen(
                    myArticleViewModel = myArticleViewModel,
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
