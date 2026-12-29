package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ProjectScreen(
    project: Project, profile: Profile, user: UserModel,
    author: () -> Unit, forecast: () -> Unit, history: () -> Unit
) {
    var showSupport by rememberSaveable { mutableStateOf(false) }
    val funded = user.funded(project)
    val contribution = user.contribution(project.id)
    val supported = contribution > 0

    Column(Modifier.fillMaxSize().padding(horizontal = margin)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = gap),
            verticalArrangement = Arrangement.spacedBy(gap)) {
            Cover(project, user, large = true)
            Heading(project.title)
            Author(project, author)
            ProjectFunding(funded)
            ForecastPanel(project.forecast, forecast)
            Section(stringResource(R.string.about), project.description)
            Section(stringResource(R.string.what_you_get), project.reward)
            if (supported) {
                ItemRow(stringResource(R.string.my_amount),
                    stringResource(R.string.ton, number(contribution)))
            }
        }
        // кнопку выносим за пределы прокрутки, чтобы она оставалась внизу
        Box(Modifier.padding(vertical = gap)) {
            Action(if (supported) R.string.already_supported else R.string.support,
                enabled = !supported) { showSupport = true }
        }
    }

    if (showSupport) {
        SupportDialog(project, profile, user, close = { showSupport = false }, history = history)
    }
}

@Composable
fun ProjectFunding(project: Project) {
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.ton, number(project.raised)), Modifier.weight(1f),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.progress, project.progress), color = palette.secondary,
                fontWeight = FontWeight.SemiBold)
        }
        FundingBar(project.progress)
        Caption(stringResource(R.string.goal, number(project.goal)))
    }
}

@Composable
fun Section(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(description, color = palette.onSurfaceVariant, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
fun AuthorScreen(project: Project, back: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(margin)) {
        Surface(color = palette.secondaryContainer, contentColor = palette.onSurface, shape = rounded) {
            Column(Modifier.fillMaxWidth().padding(margin), verticalArrangement = Arrangement.spacedBy(gap)) {
                Heading(project.author)
                Text(stringResource(R.string.rating, project.rating))
                Caption(stringResource(R.string.works, project.works))
            }
        }
        Section(stringResource(R.string.author), project.history)
        Section(project.name, project.description)
        Action(R.string.campaign, click = back)
    }
}
