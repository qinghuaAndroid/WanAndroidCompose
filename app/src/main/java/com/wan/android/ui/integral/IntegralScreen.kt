package com.wan.android.ui.integral

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wan.android.R
import com.wan.android.bean.IntegralRecordEntity
import com.wan.android.ui.main.MainViewModel
import com.wan.core.ext.getThemeColor
import kotlinx.coroutines.flow.collectLatest
import com.wan.common.R as CommonR
import com.wan.core.R as CoreR

@Composable
internal fun IntegralScreenTheme(
    themeColor: Color = Color(getThemeColor()),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = themeColor,
            onPrimary = Color.White,
            background = colorResource(CommonR.color.viewBackground),
            surface = colorResource(CommonR.color.viewBackground),
            onSurface = colorResource(CommonR.color.text_1),
            onSurfaceVariant = colorResource(CommonR.color.text_3),
            outlineVariant = colorResource(CommonR.color.division_line)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IntegralScreen(
    integralViewModel: IntegralViewModel,
    mainViewModel: MainViewModel,
    onNavigateUp: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var coinCount by remember { mutableIntStateOf(0) }
    val records = remember { mutableStateListOf<IntegralRecordEntity.DatasBean>() }
    var refreshing by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadMoreEnabled by remember { mutableStateOf(true) }
    var reachedEnd by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val animatedCoinCount by animateIntAsState(
        targetValue = coinCount,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "coinCount"
    )

    LaunchedEffect(mainViewModel) {
        mainViewModel.uiState.collectLatest { state ->
            state.showSuccess?.let { userInfo ->
                userInfo.coinInfo?.let { coin ->
                    coinCount = coin.coinCount
                }
            }
        }
    }

    LaunchedEffect(integralViewModel) {
        integralViewModel.uiState.collectLatest { state ->
            refreshing = state.showLoading
            state.showSuccess?.let { entity ->
                entity.datas?.let { list ->
                    if (state.isRefresh) records.clear()
                    records.addAll(list)
                }
                loadingMore = false
            }
            state.showError?.let { msg ->
                refreshing = false
                loadingMore = false
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            }
            loadMoreEnabled = state.isEnableLoadMore
            if (state.showEnd) {
                reachedEnd = true
                loadingMore = false
            }
        }
    }

    LaunchedEffect(Unit) {
        mainViewModel.getUserInfo()
        integralViewModel.getIntegralRecord(true)
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= records.lastIndex - 2
        }
    }

    LaunchedEffect(shouldLoadMore, loadingMore, loadMoreEnabled, reachedEnd, refreshing) {
        if (shouldLoadMore && !loadingMore && loadMoreEnabled && !reachedEnd && !refreshing && records.isNotEmpty()) {
            loadingMore = true
            integralViewModel.getIntegralRecord(false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.my_integral),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            painter = painterResource(CoreR.mipmap.ic_back_white),
                            contentDescription = "返回",
                            tint = Color.Unspecified
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(CommonR.color.viewBackground))
                .padding(paddingValues)
        ) {
            // 1. Fixed Header (stays in place underneath)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .background(colorResource(CommonR.color.viewBackground)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$animatedCoinCount",
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "我的积分",
                    fontSize = 14.sp,
                    color = colorResource(CommonR.color.text_1)
                )
            }

            // 2. PullToRefreshBox & LazyColumn (list and background scroll together, covering header when scrolling up)
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    mainViewModel.getUserInfo()
                    integralViewModel.getIntegralRecord(true)
                },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Spacer(modifier = Modifier.height(200.dp))
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(
                                    Color.White,
                                    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                                )
                        )
                    }
                    items(records) { record ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 16.dp)
                        ) {
                            IntegralItemRow(record = record)
                        }
                    }
                    if (loadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                        ) {
                            Spacer(modifier = Modifier.navigationBarsPadding().height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IntegralItemRow(record: IntegralRecordEntity.DatasBean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.title.orEmpty(),
                    color = colorResource(CommonR.color.text_1),
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record.time.orEmpty(),
                    color = colorResource(CommonR.color.text_3),
                    fontSize = 12.sp
                )
            }
            Text(
                text = record.coin,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = colorResource(CommonR.color.division_line), thickness = 0.5.dp)
    }
}
