package com.example.pledge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.pledge.CatalogState
import com.example.pledge.R
import com.example.pledge.data.Category
import com.example.pledge.ui.screens.FavoritesScreen
import com.example.pledge.ui.screens.HomeScreen
import com.example.pledge.ui.screens.ProjectScreen

@Composable
internal fun PledgeApp(
    catalog: CatalogState,
    onRetry: () -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var selectedProjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<Category?>(null) }
    val homeList = rememberLazyListState()
    val favoritesList = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val isProjectOpen = selectedProjectId != null
    val ready = catalog as? CatalogState.Ready
    val project = ready?.projects?.find { it.id == selectedProjectId }
    val saved = project != null && project.id in ready?.favoriteIds.orEmpty()
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val openProject: (String) -> Unit = { id ->
        focusManager.clearFocus()
        selectedProjectId = id
    }
    val closeProject: () -> Unit = { selectedProjectId = null }

    BackHandler(enabled = isProjectOpen || showFavorites) {
        if (isProjectOpen) closeProject() else showFavorites = false
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .imePadding(),
        ) {
            if (isProjectOpen) {
                PledgeHeader(
                    title = project?.name ?: stringResource(R.string.project),
                    onBack = closeProject,
                    trailing = {
                        if (project != null) {
                            FavoriteToggle(saved, { onToggleFavorite(project.id) })
                        }
                    },
                )
            } else {
                PledgeHeader()
            }

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier.widthIn(max = dimensionResource(R.dimen.content_max_width)).fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    when (catalog) {
                        CatalogState.Loading -> LoadingIndicator()
                        CatalogState.Error -> StatusMessage(
                            label = R.string.load_error,
                            action = R.string.retry,
                            onAction = onRetry,
                        )
                        is CatalogState.Ready -> when {
                            project != null -> ProjectScreen(project, saved, { onToggleFavorite(project.id) })
                            isProjectOpen -> StatusMessage(
                                label = R.string.project_not_found,
                                action = R.string.back,
                                onAction = closeProject,
                            )
                            showFavorites -> FavoritesScreen(
                                projects = catalog.projects.filter { it.id in catalog.favoriteIds },
                                listState = favoritesList,
                                onOpenProject = openProject,
                                onToggleFavorite = onToggleFavorite,
                                onOpenHome = { showFavorites = false },
                            )
                            else -> HomeScreen(
                                projects = catalog.projects,
                                favoriteIds = catalog.favoriteIds,
                                query = query,
                                category = category,
                                listState = homeList,
                                onQueryChange = { query = it },
                                onCategoryChange = { category = it },
                                onOpenProject = openProject,
                                onToggleFavorite = onToggleFavorite,
                            )
                        }
                    }
                }
            }

            if (!isProjectOpen && !keyboardVisible) {
                PledgeBottomBar(showFavorites, onTabSelected = { showFavorites = it })
            }
        }
    }
}
