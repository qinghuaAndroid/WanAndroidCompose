package com.wan.android.ui.main

import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.BackHandler
import androidx.core.view.doOnAttach
import androidx.core.view.ViewCompat
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.wan.android.R
import com.wan.android.bean.CoinInfo
import com.wan.core.utils.SettingUtil
import kotlinx.coroutines.launch
import com.wan.common.R as CommonR

private data class MainTab(
    val destinationId: Int,
    val titleRes: Int,
    val iconRes: Int,
    val badge: String? = null,
)

internal enum class MainDrawerAction {
    Score,
    Collect,
    Question,
    GitHubProjects,
    Todo,
    Square,
    NightMode,
    Settings,
    About,
    Logout,
}

private data class DrawerItem(
    val action: MainDrawerAction,
    val titleRes: Int,
    val iconRes: Int,
)

private val mainTabs = listOf(
    MainTab(R.id.navigation_home, R.string.tab_1, R.mipmap.home),
    MainTab(R.id.navigation_system, R.string.tab_2, R.mipmap.system, "2"),
    MainTab(R.id.navigation_official, R.string.tab_3, R.mipmap.official_account, "99+"),
    MainTab(R.id.navigation_navigation, R.string.tab_4, R.mipmap.navigation),
    MainTab(R.id.navigation_project, R.string.tab_5, R.mipmap.project, "30"),
)

private val drawerItems = listOf(
    DrawerItem(MainDrawerAction.Score, R.string.nav_my_score, R.drawable.ic_score_white_24dp),
    DrawerItem(MainDrawerAction.Collect, R.string.nav_my_collect, R.drawable.ic_collect_white_24dp),
    DrawerItem(MainDrawerAction.Question, R.string.nav_question, R.drawable.ic_question_white_24dp),
    DrawerItem(
        MainDrawerAction.GitHubProjects,
        R.string.nav_github_projects,
        R.drawable.ic_code_white_24dp,
    ),
    DrawerItem(MainDrawerAction.Todo, R.string.nav_todo, R.drawable.ic_todo_white_24dp),
    DrawerItem(MainDrawerAction.Square, R.string.nav_square, R.drawable.ic_square_white_24dp),
    DrawerItem(MainDrawerAction.NightMode, R.string.nav_night_mode, R.drawable.ic_night_white_24dp),
    DrawerItem(MainDrawerAction.Settings, R.string.nav_setting, R.drawable.ic_setting_white_24dp),
    DrawerItem(MainDrawerAction.About, R.string.nav_about_us, R.drawable.ic_about_white_24dp),
    DrawerItem(MainDrawerAction.Logout, R.string.nav_logout, R.drawable.ic_logout_white_24dp),
)

@Composable
internal fun MainScreen(
    fragmentManager: FragmentManager,
    themeColor: Int,
    systemInsets: androidx.core.graphics.Insets,
    userInfo: CoinInfo?,
    isLoading: Boolean,
    onSearch: () -> Unit,
    onDrawerItemClick: (MainDrawerAction) -> Unit,
    onLogin: () -> Unit,
) {
    val backgroundColor = colorResource(CommonR.color.viewBackground)
    val theme = Color(themeColor)
    val colorScheme = if (SettingUtil.isNightMode) {
        darkColorScheme(
            primary = theme,
            onPrimary = Color.White,
            background = backgroundColor,
            surface = backgroundColor,
            onSurface = colorResource(CommonR.color.item_nav_color_tv),
            onSurfaceVariant = colorResource(CommonR.color.item_nav_color_tv),
        )
    } else {
        lightColorScheme(
            primary = theme,
            onPrimary = Color.White,
            background = backgroundColor,
            surface = backgroundColor,
            onSurface = colorResource(CommonR.color.text_1),
            onSurfaceVariant = colorResource(CommonR.color.text_3),
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        val density = LocalDensity.current
        val topInset = with(density) { systemInsets.top.toDp() }
        val bottomInset = with(density) { systemInsets.bottom.toDp() }
        val drawerState = androidx.compose.material3.rememberDrawerState(
            initialValue = androidx.compose.material3.DrawerValue.Closed
        )
        val scope = rememberCoroutineScope()
        var navController by remember { mutableStateOf<NavController?>(null) }
        var selectedDestination by remember { mutableIntStateOf(R.id.navigation_home) }
        var title by remember { mutableStateOf("") }

        DisposableEffect(navController) {
            val controller = navController
            if (controller == null) {
                onDispose { }
            } else {
                val destinationListener =
                    NavController.OnDestinationChangedListener { _, destination, _ ->
                        selectedDestination = destination.topLevelId()
                        title = destination.label?.toString().orEmpty()
                    }
                controller.addOnDestinationChangedListener(destinationListener)
                onDispose {
                    controller.removeOnDestinationChangedListener(destinationListener)
                }
            }
        }

        BackHandler(enabled = drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.fillMaxHeight().widthIn(max = 320.dp),
                    drawerContainerColor = backgroundColor,
                    windowInsets = WindowInsets(
                        left = 0,
                        top = 0,
                        right = 0,
                        bottom = systemInsets.bottom,
                    ),
                ) {
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .height(topInset)
                            .background(theme),
                    )
                    DrawerHeader(
                        topInset = 0.dp,
                        userInfo = userInfo,
                        themeColor = theme,
                        onLogin = onLogin,
                    )
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(drawerItems.size) { index ->
                            val item = drawerItems[index]
                            if (item.action != MainDrawerAction.Logout || userInfo != null) {
                                DrawerMenuItem(item) {
                                    scope.launch { drawerState.close() }
                                    onDrawerItemClick(item.action)
                                }
                            }
                        }
                    }
                }
            },
            scrimColor = Color.Black.copy(alpha = 0.32f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor),
            ) {
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(topInset)
                        .background(theme),
                )
                MainToolbar(
                    title = title.ifEmpty { stringResource(R.string.tab_1) },
                    themeColor = theme,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onSearch = onSearch,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            FragmentContainerView(context).apply {
                                id = R.id.nav_host_fragment_activity_main
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                doOnAttach { container ->
                                    val navHost = fragmentManager.findFragmentById(container.id)
                                        as? NavHostFragment
                                        ?: NavHostFragment.create(R.navigation.mobile_navigation)
                                            .also { fragment ->
                                                fragmentManager.beginTransaction()
                                                    .setPrimaryNavigationFragment(fragment)
                                                    .add(container.id, fragment)
                                                    .commitNow()
                                            }
                                    ViewCompat.requestApplyInsets(container.rootView)
                                    navController = navHost.navController
                                }
                            }
                        },
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(backgroundColor),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    mainTabs.forEach { tab ->
                        MainBottomItem(
                            tab = tab,
                            selected = selectedDestination == tab.destinationId,
                            themeColor = theme,
                            onClick = {
                                navController?.let { controller ->
                                    if (controller.currentDestination?.id != tab.destinationId) {
                                        controller.navigate(
                                            tab.destinationId,
                                            null,
                                            navOptions {
                                            popUpTo(controller.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                            },
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(bottomInset)
                        .background(backgroundColor),
                )
            }
        }
        if (isLoading) {
            Dialog(onDismissRequest = {}) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(
                        modifier = Modifier.padding(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

private fun NavDestination.topLevelId(): Int =
    if (mainTabs.any { it.destinationId == id }) id else R.id.navigation_home

@Composable
private fun MainToolbar(
    title: String,
    themeColor: Color,
    onOpenDrawer: () -> Unit,
    onSearch: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(themeColor),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 56.dp)
                .clickable(onClick = onOpenDrawer),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(24.dp)) {
                val stroke = 2.dp.toPx()
                listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                    val y = size.height * fraction
                    drawLine(
                        color = Color.White,
                        start = Offset(3.dp.toPx(), y),
                        end = Offset(size.width - 3.dp.toPx(), y),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 56.dp)
                .clickable(onClick = onSearch),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search_white_24dp),
                contentDescription = stringResource(R.string.search),
                tint = Color.Unspecified,
            )
        }
    }
}

@Composable
private fun RowScope.MainBottomItem(
    tab: MainTab,
    selected: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
) {
    val tint = if (selected) themeColor else colorResource(CommonR.color.normal_color)
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(top = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                painter = painterResource(tab.iconRes),
                contentDescription = stringResource(tab.titleRes),
                modifier = Modifier.size(24.dp),
                tint = tint,
            )
            tab.badge?.let { badge ->
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 16.dp)
                        .height(16.dp)
                        .offset(x = 8.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
        if (selected) {
            Text(
                text = stringResource(tab.titleRes),
                color = tint,
                fontSize = 12.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DrawerHeader(
    topInset: androidx.compose.ui.unit.Dp,
    userInfo: CoinInfo?,
    themeColor: Color,
    onLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(themeColor)
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            .padding(top = 36.dp + topInset),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(com.wan.core.R.mipmap.ic_default_avatar),
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape),
        )
        Text(
            text = userInfo?.username ?: stringResource(com.wan.login.R.string.go_login),
            modifier = Modifier
                .padding(top = 12.dp)
                .clickable(onClick = onLogin),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.nav_grade), color = Color.LightGray, fontSize = 12.sp)
            Text(
                text = userInfo?.level?.toString() ?: stringResource(R.string.nav_line_2),
                color = Color.LightGray,
                fontSize = 12.sp,
            )
            Text(
                stringResource(R.string.nav_rank),
                modifier = Modifier.padding(start = 8.dp),
                color = Color.LightGray,
                fontSize = 12.sp,
            )
            Text(
                text = userInfo?.rank?.toString() ?: stringResource(R.string.nav_line_2),
                color = Color.LightGray,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun DrawerMenuItem(item: DrawerItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(item.iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = colorResource(CommonR.color.item_nav_color_tv),
        )
        Text(
            text = stringResource(item.titleRes),
            modifier = Modifier.padding(start = 32.dp),
            color = colorResource(CommonR.color.item_nav_color_tv),
            fontSize = 14.sp,
        )
    }
}
