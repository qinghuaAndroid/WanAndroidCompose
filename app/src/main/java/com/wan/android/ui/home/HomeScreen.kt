package com.wan.android.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.wan.android.bean.ArticleEntity
import com.wan.android.bean.BannerEntity
import com.wan.android.ui.ArticleViewModel
import com.wan.android.ui.article.ArticleCard
import com.wan.core.ext.getThemeColor
import com.wan.core.ext.showToast
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import com.wan.common.R as CommonR
import com.wan.core.R as CoreR

/** 仅映射本页面原有的颜色资源，不影响应用其他 XML 页面的主题。 */
@Composable
internal fun HomeScreenTheme(
    themeColor: Color = Color(getThemeColor()),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = themeColor,
            onPrimary = Color.White,
            background = colorResource(CommonR.color.viewBackground),
            surface = colorResource(CommonR.color.viewBackground),
            onSurface = colorResource(CommonR.color.text_1),
            onSurfaceVariant = colorResource(CommonR.color.text_2),
            outlineVariant = colorResource(CommonR.color.division_line)
        ),
        content = content
    )
}

/**
 * 首页：用 LazyColumn 替代原来的 CoordinatorLayout + AppBarLayout + RecyclerView。
 *
 * 原本由 AppBarLayout 的 scroll 标记让 Banner 跟随列表滚出屏幕，这里改为把 Banner 作为
 * LazyColumn 的第一个 item，滚动时与列表一起上移/回弹，效果一致。
 * 下拉刷新与上拉分页逻辑与 TabListFragment 保持一致。
 */
@Composable
internal fun HomeScreen(
    homeViewModel: HomeViewModel,
    articleViewModel: ArticleViewModel,
    onOpenArticle: (ArticleEntity.DatasBean) -> Unit,
    modifier: Modifier = Modifier
) {
    val banners = remember { mutableStateListOf<BannerEntity>() }
    val topArticles = remember { mutableStateListOf<ArticleEntity.DatasBean>() }
    val articles = remember { mutableStateListOf<ArticleEntity.DatasBean>() }
    val listState = rememberLazyListState()
    var refreshing by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadMoreEnabled by remember { mutableStateOf(true) }
    var reachedEnd by remember { mutableStateOf(false) }

    fun load(refresh: Boolean) {
        if (refresh) {
            refreshing = true
            reachedEnd = false
        } else {
            loadingMore = true
        }
        articleViewModel.getArticles(refresh)
    }

    // Banner / 置顶文章：两个 SharedFlow 各自收集，避免相互阻塞。
    LaunchedEffect(homeViewModel) {
        launch(start = CoroutineStart.UNDISPATCHED) {
            homeViewModel.bannerUiState.collect { state ->
                state.showSuccess?.let { list ->
                    banners.clear()
                    banners.addAll(list)
                }
                state.showError?.let { message -> showToast(message) }
            }
        }
        launch(start = CoroutineStart.UNDISPATCHED) {
            homeViewModel.topArticleUiState.collect { state ->
                state.showSuccess?.let { list ->
                    topArticles.clear()
                    topArticles.addAll(list)
                }
                state.showError?.let { message -> showToast(message) }
            }
        }
    }

    LaunchedEffect(articleViewModel) {
        launch(start = CoroutineStart.UNDISPATCHED) {
            articleViewModel.uiState.collect { state ->
                if (state.showLoading) refreshing = true
                state.showSuccess?.let { entity ->
                    val data = entity.datas.orEmpty()
                    if (state.isRefresh) articles.clear()
                    articles.addAll(data)
                    refreshing = false
                    loadingMore = false
                    if (entity.curPage >= entity.pageCount) reachedEnd = true
                }
                state.showError?.let { message ->
                    refreshing = false
                    loadingMore = false
                    showToast(message)
                }
                loadMoreEnabled = state.isEnableLoadMore
                if (state.showEnd) {
                    reachedEnd = true
                    loadingMore = false
                }
            }
        }
        // 首次进入加载 Banner、置顶文章与首页列表。
        homeViewModel.getBanner()
        homeViewModel.getTopArticles()
        load(true)
    }

    // Banner 作为第一个 item，因此用列表总数量判断是否接近底部。
    val pinnedIds by remember {
        derivedStateOf { topArticles.map { it.id }.toSet() }
    }
    val shouldLoadMore by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: return@derivedStateOf false
            lastVisible >= layoutInfo.totalItemsCount - HomeScreenDefaults.LOAD_MORE_THRESHOLD
        }
    }
    LaunchedEffect(shouldLoadMore, loadingMore, loadMoreEnabled, reachedEnd, refreshing) {
        if (
            shouldLoadMore &&
            !loadingMore &&
            loadMoreEnabled &&
            !reachedEnd &&
            !refreshing &&
            articles.isNotEmpty()
        ) {
            load(false)
        }
    }

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = { if (!refreshing) load(true) },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                HomeBanner(banners = banners)
            }
            items(topArticles) { article ->
                ArticleCard(article = article, onClick = { onOpenArticle(article) })
            }
            // 置顶文章已在上面展示，这里过滤掉分页列表中重复的条目。
            items(articles.filterNot { it.id in pinnedIds }) { article ->
                ArticleCard(article = article, onClick = { onOpenArticle(article) })
            }
            if (loadingMore) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(HomeScreenDefaults.LIST_BOTTOM_PADDING))
            }
        }
    }
}

/** 对应原 com.youth.banner 的 Banner 控件，使用 HorizontalPager + 自动轮播实现。 */
@Composable
private fun HomeBanner(
    banners: List<BannerEntity>,
    modifier: Modifier = Modifier
) {
    if (banners.isEmpty()) {
        // 数据未回来前占位，避免列表位置跳动。
        Spacer(modifier.fillMaxWidth().height(HomeScreenDefaults.BANNER_HEIGHT))
    } else {
        val pagerState = rememberPagerState { banners.size }
        LaunchedEffect(banners.size) {
            if (banners.size <= 1) return@LaunchedEffect
            while (true) {
                delay(HomeScreenDefaults.AUTO_SCROLL_INTERVAL_MILLIS.milliseconds)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(
                        (pagerState.currentPage + 1) % banners.size
                    )
                }
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = modifier
                .fillMaxWidth()
                .height(HomeScreenDefaults.BANNER_HEIGHT)
        ) { page ->
            val banner = banners[page]
            AsyncImage(
                model = banner.imagePath,
                contentDescription = banner.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(CoreR.mipmap.ic_default_img),
                error = painterResource(CoreR.mipmap.ic_default_img)
            )
        }
    }
}

private object HomeScreenDefaults {
    // 对应 fragment_home.xml 中 AppBarLayout 的 215dp。
    val BANNER_HEIGHT = 215.dp
    const val AUTO_SCROLL_INTERVAL_MILLIS = 3_000L
    const val LOAD_MORE_THRESHOLD = 3
    val LIST_BOTTOM_PADDING = 8.dp
}
