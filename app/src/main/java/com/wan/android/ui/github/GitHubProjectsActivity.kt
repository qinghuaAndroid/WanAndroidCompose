package com.wan.android.ui.github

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

@AndroidEntryPoint
class GitHubProjectsActivity : ComponentActivity() {
    private val viewModel by viewModels<GitHubProjectsViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        AutoDensityUtils.setCustomDensity(this, application)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.refresh()
        setContent {
            GitHubProjectsScreenTheme {
                GitHubProjectsScreen(
                    viewModel = viewModel,
                    onOpenRepository = ::openRepository,
                    onNavigateUp = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }

    private fun openRepository(repository: GitHubRepository) {
        Router.with(this)
            .to(RoutePath.BROWSER)
            .withString(Const.WEB_TITLE, repository.fullName)
            .withString(Const.WEB_URL, repository.htmlUrl)
            .navigation()
    }
}
