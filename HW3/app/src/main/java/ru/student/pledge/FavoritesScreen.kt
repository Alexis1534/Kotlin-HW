package ru.student.pledge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun FavoritesScreen(
    projects: List<Project>, user: UserModel, open: (Int) -> Unit,
    forecast: (Int) -> Unit, home: () -> Unit
) {
    // если проект убрали из каталога, его старый id можно пропустить
    val saved = projects.filter { it.id.toString() in user.favorites }
    if (saved.isNotEmpty()) {
        ProjectList(saved, user, open, forecast, R.string.favorites)
        return
    }

    Column(Modifier.fillMaxSize().padding(margin)) {
        Heading(stringResource(R.string.favorites))
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(margin, Alignment.CenterVertically)) {
            Surface(color = palette.secondaryContainer, shape = rounded) {
                Box(Modifier.padding(margin)) {
                    Logo(44)
                    Icon(painterResource(R.drawable.heart), null, Modifier.align(Alignment.BottomEnd)
                        .offset(x = 16.dp, y = 12.dp), tint = palette.secondary)
                }
            }
            Text(stringResource(R.string.empty_favorites), textAlign = TextAlign.Center)
        }
        Action(R.string.to_home, click = home)
    }
}
