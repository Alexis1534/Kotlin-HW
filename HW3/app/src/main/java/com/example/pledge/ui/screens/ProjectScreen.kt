package com.example.pledge.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.example.pledge.R
import com.example.pledge.data.Forecast
import com.example.pledge.data.Project
import com.example.pledge.ui.AuthorRow
import com.example.pledge.ui.FundingProgress
import com.example.pledge.ui.PledgeButton
import com.example.pledge.ui.PledgeIcon
import com.example.pledge.ui.ProjectCover
import com.example.pledge.ui.SectionHeading
import com.example.pledge.ui.formatNumber
import com.example.pledge.ui.textSize

@Composable
internal fun ProjectScreen(project: Project, saved: Boolean, onToggleFavorite: () -> Unit) {
    val margin = dimensionResource(R.dimen.page_margin)
    val spacing = dimensionResource(R.dimen.space_l)
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margin, vertical = spacing),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            ProjectCover(project, detail = true)
            SectionHeading(project.title)
            AuthorRow(project.author)
            ProjectFunding(project)
            ForecastPanel(project.id, project.forecast)
            AboutSection(stringResource(R.string.about_project), project.summary)
        }
        PledgeButton(
            label = if (saved) R.string.remove_favorite else R.string.add_favorite,
            onClick = onToggleFavorite,
            modifier = Modifier.fillMaxWidth().padding(horizontal = margin, vertical = spacing),
        )
    }
}

@Composable
private fun ProjectFunding(project: Project) {
    val funding = project.funding
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s))) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.collected_ton, formatNumber(funding.raisedTon)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.funding_progress, funding.percent),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        FundingProgress(funding.progress)
        Text(
            stringResource(R.string.goal_ton, formatNumber(funding.targetTon)),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ForecastPanel(projectId: String, forecast: Forecast) {
    var expanded by rememberSaveable(projectId) { mutableStateOf(false) }
    val spacing = dimensionResource(R.dimen.space_m)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(dimensionResource(R.dimen.rounding)))
            .padding(dimensionResource(R.dimen.space_l)),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
        ) {
            Image(
                painterResource(R.drawable.ic_launcher),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.mark_size)),
            )
            Text(stringResource(R.string.forecast_pledge), style = MaterialTheme.typography.titleSmall)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            Text(
                stringResource(R.string.forecast_percent, forecast.chance),
                color = MaterialTheme.colorScheme.primary,
                fontSize = textSize(R.dimen.forecast_value),
                fontWeight = FontWeight.SemiBold,
            )
            Text(stringResource(R.string.forecast_chance), style = MaterialTheme.typography.bodyMedium)
        }
        Text(forecast.summary, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.touch_target))
                .clickable(role = Role.Button, onClick = { expanded = !expanded }),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(if (expanded) R.string.forecast_collapse else R.string.forecast_explain),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            PledgeIcon(
                R.drawable.ic_down,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.rotate(if (expanded) 180f else 0f),
            )
        }
        if (expanded) {
            AboutSection(stringResource(R.string.forecast_basis), forecast.basis)
            AboutSection(stringResource(R.string.forecast_risk), forecast.risk)
            Text(
                stringResource(R.string.forecast_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AboutSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_xs))) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
