package com.wan.android.ui.search

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wan.android.constant.Const
import com.wan.android.ui.search.list.SearchListActivity
import com.wan.core.utils.AutoDensityUtils
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author cy
 * Create at 2020/4/14.
 */
@AndroidEntryPoint
class SearchActivity : ComponentActivity() {

    private val searchViewModel by viewModels<SearchViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SearchScreenTheme {
                SearchScreen(
                    searchViewModel = searchViewModel,
                    onOpenArticle = { key ->
                        goToSearchList(key)
                    },
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }

    private fun goToSearchList(key: String) {
        searchViewModel.saveSearchKey(key)
        startActivity(Intent(this, SearchListActivity::class.java).apply {
            putExtra(Const.SEARCH_KEY, key)
        })
    }
}
