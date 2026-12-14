package com.wan.android.ui.tab.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.wan.android.constant.Const
import com.wan.android.ui.ArticleViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TabListFragment : Fragment() {

    private val articleViewModel by viewModels<ArticleViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            val type = arguments?.getInt(Const.TYPE)
            val projectId = arguments?.getInt(Const.ID) ?: 0
            MaterialTheme {
                TabListScreen(
                    type = type,
                    projectId = projectId,
                    articleViewModel = articleViewModel
                )
            }
        }
    }
}