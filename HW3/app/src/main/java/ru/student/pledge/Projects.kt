package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProjectList(
    projects: List<Project>,
    user: UserModel,
    open: (Int) -> Unit,
    forecast: (Int) -> Unit,
    title: Int = R.string.projects,
    showPayments: Boolean = false
) {
    val focus = LocalFocusManager.current
    // после поворота восстанавливаем и запрос, и категорию
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    val categories = remember(projects) { listOf("") + projects.map { it.category }.distinct() }
    val visible = remember(projects, category, query) { filterProjects(projects, category, query) }

    LazyColumn(contentPadding = PaddingValues(horizontal = margin, vertical = gap),
        verticalArrangement = Arrangement.spacedBy(margin)) {
        item {
            Text(stringResource(title), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(margin))
            if (showPayments) {
                val total = projects.sumOf { user.contribution(it.id) }
                Surface(shape = rounded, color = palette.secondaryContainer) {
                    Column(Modifier.fillMaxWidth().padding(gap)) {
                        Caption(stringResource(R.string.confirmed))
                        Heading(stringResource(R.string.ton, number(total)))
                    }
                }
                Spacer(Modifier.height(gap))
            }
            SearchField(query) { query = it }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { name ->
                    val active = category == name
                    Surface(onClick = { focus.clearFocus(); category = name }, shape = CircleShape,
                        color = if (active) palette.primary else palette.secondaryContainer,
                        contentColor = if (active) Color.White else palette.onSurface) {
                        Text(name.ifEmpty { stringResource(R.string.all) },
                            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        if (visible.isEmpty()) {
            item {
                if (projects.isEmpty()) Heading(stringResource(R.string.empty))
                else Column(verticalArrangement = Arrangement.spacedBy(margin)) {
                    Heading(stringResource(R.string.not_found))
                    Action(R.string.reset, light = true) {
                        query = ""
                        category = ""
                    }
                }
            }
        }
        // после фильтрации позиция карточки меняется, поэтому ключом служит id
        items(visible, key = { it.id }) { project ->
            ProjectCard(project, user, { open(project.id) }, { forecast(project.id) })
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val background = palette.surfaceVariant
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search)) },
        leadingIcon = { Icon(painterResource(R.drawable.search), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear_search))
                }
            }
        } else {
            null
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = rounded,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = background,
            unfocusedContainerColor = background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
private fun ProjectCard(project: Project, user: UserModel, open: () -> Unit, forecast: () -> Unit) {
    val funded = user.funded(project)
    Column(Modifier.fillMaxWidth().clickable(onClick = open).padding(bottom = 8.dp)) {
        Cover(project, user, large = false)
        Spacer(Modifier.height(gap))
        Text(project.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Author(project)
        val contribution = user.contribution(project.id)
        if (contribution > 0) {
            ItemRow(stringResource(R.string.my_amount), stringResource(R.string.ton, number(contribution)))
            Spacer(Modifier.height(gap))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap)) {
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.raised, number(funded.raised), number(project.goal)),
                        Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.progress, funded.progress), color = palette.secondary,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                FundingBar(funded.progress)
            }
            ForecastBadge(project.forecast, forecast)
        }
    }
}

fun coverId(project: Project, large: Boolean) = when (project.image) {
    "lamp" -> if (large) R.drawable.cover_luma else R.drawable.luma
    "mountains" -> if (large) R.drawable.cover_pereval else R.drawable.mountains
    "record" -> R.drawable.vinyl
    "album" -> R.drawable.cover_echo
    else -> R.drawable.pledge
}

@Composable
fun Cover(project: Project, user: UserModel, large: Boolean) {
    Box(Modifier.fillMaxWidth().clip(rounded).background(palette.primary)) {
        // для обложки в ленте оставляем меньше места по высоте
        Spacer(Modifier.fillMaxWidth().aspectRatio(if (large) 2f else 3.25f))
        Image(painterResource(coverId(project, large)), null, Modifier.matchParentSize(),
            contentScale = ContentScale.Crop, alignment = BiasAlignment(0.15f, 0f))
        Column(Modifier.fillMaxWidth(0.57f).heightIn(min = if (large) 174.dp else 108.dp)
            .padding(16.dp), verticalArrangement = Arrangement.spacedBy(if (large) 26.dp else 8.dp)) {
            Text(project.name, color = Color.White, fontWeight = FontWeight.SemiBold,
                fontSize = if (large) 32.sp else 26.sp, lineHeight = 34.sp)
            Text(project.kind, color = Color.White, fontSize = 13.sp, lineHeight = 17.sp)
        }
        if (!large) {
            Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) { Heart(project, user, false) }
        }
    }
}

@Composable
fun Heart(project: Project, user: UserModel, onDark: Boolean) {
    val saved = project.id.toString() in user.favorites
    IconButton(onClick = { user.toggle(project.id) }) {
        Box(Modifier.size(36.dp).background(if (onDark) Color.Transparent else palette.background, CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(painterResource(if (saved) R.drawable.favorite else R.drawable.heart),
                stringResource(if (saved) R.string.remove else R.string.save),
                Modifier.size(21.dp),
                tint = if (onDark) Color.White else if (saved) palette.secondary else palette.primary)
        }
    }
}

@Composable
fun Author(project: Project, onClick: (() -> Unit)? = null) {
    val touch = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)
    Row(Modifier.fillMaxWidth().then(touch).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(project.author, Modifier.weight(1f, fill = false), fontSize = 13.sp,
            color = palette.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Icon(painterResource(R.drawable.star), null, Modifier.size(15.dp), palette.secondary)
        Caption(project.rating)
        Caption(pluralStringResource(R.plurals.works_count, project.works, project.works))
        if (onClick != null) Icon(painterResource(R.drawable.chevron), stringResource(R.string.author),
            Modifier.size(18.dp), palette.secondary)
    }
}

@Composable
fun FundingBar(progress: Int) {
    Row(Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        // при 67% закрашиваем 13 делений целиком и еще две пятых следующего
        repeat(20) { index ->
            val fill = ((progress - index * 5) / 5f).coerceIn(0f, 1f)
            Box(Modifier.weight(1f).fillMaxHeight().background(palette.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(fill).fillMaxHeight().background(palette.secondary))
            }
        }
    }
}
