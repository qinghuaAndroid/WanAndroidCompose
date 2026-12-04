package com.wan.android.ui.github

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wan.android.R
import com.wan.core.ext.getThemeColor
import java.util.Locale
import com.wan.common.R as CommonR
import com.wan.core.R as CoreR

@Composable
internal fun GitHubProjectsScreenTheme(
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
internal fun GitHubProjectsScreen(
    viewModel: GitHubProjectsViewModel,
    onOpenRepository: (GitHubRepository) -> Unit,
    onNavigateUp: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.github_projects_title),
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
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.repositories.isEmpty() && !uiState.isLoading) {
                    Text(
                        text = uiState.errorMessage ?: stringResource(R.string.github_projects_empty),
                        color = colorResource(CommonR.color.text_3),
                        fontSize = 14.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        items(uiState.repositories) { repo ->
                            GitHubRepositoryCard(repository = repo, onClick = { onOpenRepository(repo) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GitHubRepositoryCard(repository: GitHubRepository, onClick: () -> Unit) {
    val starsCount = remember(repository.stargazersCount) {
        val value = repository.stargazersCount
        if (value >= 1_000) String.format(Locale.US, "%.1fk", value / 1_000f) else value.toString()
    }
    val starsText = stringResource(R.string.github_projects_stars, starsCount)
    val updatedDate = repository.updatedAt?.take(10).orEmpty()
    val updatedText = stringResource(R.string.github_projects_updated, updatedDate)
    val descText = repository.description ?: stringResource(R.string.github_projects_default_description)
    val langText = repository.language ?: stringResource(R.string.github_projects_unknown_language)

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, colorResource(CommonR.color.division_line))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = repository.owner.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = repository.name,
                        color = colorResource(CommonR.color.text_1),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = repository.owner.login,
                        color = colorResource(CommonR.color.text_3),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = descText,
                color = colorResource(CommonR.color.text_2),
                fontSize = 13.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = langText,
                        color = colorResource(CommonR.color.text_3),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Text(
                        text = starsText,
                        color = colorResource(CommonR.color.text_3),
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = updatedText,
                    color = colorResource(CommonR.color.text_3),
                    fontSize = 12.sp
                )
            }
        }
    }
}
