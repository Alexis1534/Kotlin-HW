package com.example.pledge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.pledge.R
import com.example.pledge.data.Project
import com.example.pledge.ui.PledgeButton
import com.example.pledge.ui.ProjectCard
import com.example.pledge.ui.SectionHeading
import com.example.pledge.ui.StatusMessage

@Composable
internal fun FavoritesScreen(
    projects: List<Project>,
    listState: LazyListState,
    onOpenProject: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenHome: () -> Unit,
) {
    val margin = dimensionResource(R.dimen.page_margin)
    val vertical = dimensionResource(R.dimen.space_l)
    Column(
        modifier = Modifier.fillMaxSize().padding(top = vertical),
    ) {
        SectionHeading(
            stringResource(R.string.favorites),
            modifier = Modifier.padding(horizontal = margin),
        )
        if (projects.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                StatusMessage(R.string.favorites_empty, badge = R.drawable.ic_heart)
            }
            PledgeButton(
                R.string.go_to_projects,
                onOpenHome,
                Modifier.fillMaxWidth().padding(horizontal = margin, vertical = vertical),
            )
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = margin, vertical = vertical),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.card_spacing)),
            ) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        saved = true,
                        onOpen = { onOpenProject(project.id) },
                        onToggleFavorite = { onToggleFavorite(project.id) },
                    )
                }
            }
        }
    }
}
