package com.example.pledge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.example.pledge.R
import com.example.pledge.data.Category
import com.example.pledge.data.Project
import com.example.pledge.ui.PledgeIcon
import com.example.pledge.ui.ProjectCard
import com.example.pledge.ui.SectionHeading
import com.example.pledge.ui.StatusMessage

@Composable
internal fun HomeScreen(
    projects: List<Project>,
    favoriteIds: Set<String>,
    query: String,
    category: Category?,
    listState: LazyListState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (Category?) -> Unit,
    onOpenProject: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val term = query.trim()
    val shownProjects = projects.filter { project ->
        (category == null || project.category == category) &&
            (project.name.contains(term, ignoreCase = true) ||
                project.author.name.contains(term, ignoreCase = true))
    }
    val margin = dimensionResource(R.dimen.page_margin)
    val focusManager = LocalFocusManager.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = margin, vertical = dimensionResource(R.dimen.space_l)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_l)),
    ) {
        item(key = "catalog_heading") {
            SectionHeading(stringResource(R.string.catalog_title))
        }
        item(key = "search") {
            SearchField(query, onQueryChange)
        }
        item(key = "categories") {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryChip(
                    label = stringResource(R.string.category_all),
                    selected = category == null,
                    modifier = Modifier.weight(1f),
                ) {
                    focusManager.clearFocus()
                    onCategoryChange(null)
                }
                Category.entries.forEach { option ->
                    CategoryChip(
                        label = stringResource(option.label),
                        selected = option == category,
                        modifier = Modifier.weight(1f),
                    ) {
                        focusManager.clearFocus()
                        onCategoryChange(option)
                    }
                }
            }
        }
        if (shownProjects.isEmpty()) {
            item(key = "empty") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val filtered = term.isNotEmpty() || category != null
                    StatusMessage(
                        label = if (filtered) R.string.no_results else R.string.no_projects,
                        action = R.string.reset_search.takeIf { filtered },
                        onAction = {
                            focusManager.clearFocus()
                            onQueryChange("")
                            onCategoryChange(null)
                        },
                        badge = R.drawable.ic_search,
                    )
                }
            }
        } else {
            items(shownProjects, key = { it.id }) { project ->
                ProjectCard(
                    project = project,
                    saved = project.id in favoriteIds,
                    onOpen = { onOpenProject(project.id) },
                    onToggleFavorite = { onToggleFavorite(project.id) },
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.space_m)),
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val background = colorResource(R.color.search_background)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { PledgeIcon(R.drawable.ic_search, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    PledgeIcon(R.drawable.ic_close, stringResource(R.string.clear_search))
                }
            }
        } else {
            null
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(dimensionResource(R.dimen.rounding)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = background,
            unfocusedContainerColor = background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val background = colorResource(if (selected) R.color.header else R.color.lilac)
    val foreground = colorResource(if (selected) R.color.on_dark else R.color.ink)
    Box(
        modifier = modifier
            .heightIn(min = dimensionResource(R.dimen.touch_target))
            .clip(CircleShape)
            .selectable(selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = foreground,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(background, CircleShape)
                .padding(horizontal = dimensionResource(R.dimen.space_xs), vertical = dimensionResource(R.dimen.space_s)),
        )
    }
}
