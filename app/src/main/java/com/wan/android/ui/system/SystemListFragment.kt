package com.wan.android.ui.system

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wan.android.R
import com.wan.android.bean.SystemListEntity
import com.wan.android.constant.Const
import com.wan.android.ui.system.act.SystemActivity
import com.wan.core.ext.showToast
import dagger.hilt.android.AndroidEntryPoint

/**
 * 体系页（Compose 实现）。
 *
 * @author cy
 * Create at 2020/4/8.
 */
@AndroidEntryPoint
class SystemListFragment : Fragment() {

    private val systemListViewModel by viewModels<SystemListViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        // 固定 ID，让 LazyColumn 的滚动位置可以随 View 一起恢复。
        id = R.id.system_list_compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent { SystemListContent() }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // uiState 是 StateFlow，旋转屏幕后数据仍在，只在首次创建时请求。
        if (savedInstanceState == null) {
            systemListViewModel.getSystemList()
        }
    }

    @Composable
    private fun SystemListContent() {
        val state by systemListViewModel.uiState.collectAsStateWithLifecycle()
        LaunchedEffect(state.errorMessage) {
            state.errorMessage?.let { message ->
                showToast(message)
                systemListViewModel.onErrorConsumed()
            }
        }
        SystemListScreenTheme {
            SystemListScreen(
                state = state,
                onOpenCategory = { child -> openCategory(child) },
                onRetry = systemListViewModel::getSystemList
            )
        }
    }

    private fun openCategory(child: SystemListEntity.ChildrenBean) {
        startActivity(
            Intent(requireContext(), SystemActivity::class.java).apply {
                putExtra(Const.SYSTEM_ID, child.id)
                putExtra(Const.SYSTEM_TITLE, child.name)
            }
        )
    }
}