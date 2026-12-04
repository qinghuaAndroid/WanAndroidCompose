package com.wan.android.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.wan.android.R
import com.wan.android.bean.ArticleEntity
import com.wan.android.ui.ArticleViewModel
import com.wan.android.ui.browser.BrowserNormalActivity
import com.wan.common.constant.Const
import dagger.hilt.android.AndroidEntryPoint

/**
 * 首页（Compose 实现）。
 *
 * @author cy
 * Create at 2020/4/2.
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {

    private val homeViewModel by viewModels<HomeViewModel>()
    private val articleViewModel by viewModels<ArticleViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        // 固定 ID，让 LazyColumn 的滚动位置可以随 View 一起恢复。
        id = R.id.home_compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent { HomeContent() }
    }

    @Composable
    private fun HomeContent() {
        HomeScreenTheme {
            HomeScreen(
                homeViewModel = homeViewModel,
                articleViewModel = articleViewModel,
                onOpenArticle = ::openArticle
            )
        }
    }

    private fun openArticle(article: ArticleEntity.DatasBean) {
        startActivity(
            Intent(requireContext(), BrowserNormalActivity::class.java).apply {
                putExtra(Const.WEB_TITLE, article.title)
                putExtra(Const.WEB_URL, article.link)
            }
        )
    }
}
