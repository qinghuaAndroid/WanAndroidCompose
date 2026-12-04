package com.wan.android.ui.myarticle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
