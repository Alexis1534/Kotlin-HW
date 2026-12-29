package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ForecastBadge(forecast: Forecast, open: () -> Unit) {
    Surface(onClick = open, color = palette.secondaryContainer, shape = rounded,
        contentColor = palette.onSurface) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(24.dp))
            Column {
                Text(stringResource(R.string.forecast), fontSize = 11.sp, lineHeight = 14.sp)
                Text(stringResource(R.string.percent, forecast.chance), color = palette.secondary,
                    fontWeight = FontWeight.SemiBold)
            }
            Icon(painterResource(R.drawable.chevron), stringResource(R.string.show_forecast),
                Modifier.size(14.dp), palette.secondary)
        }
    }
}

@Composable
fun ForecastPanel(forecast: Forecast, open: () -> Unit) {
    Surface(onClick = open, color = palette.secondaryContainer, shape = rounded,
        contentColor = palette.onSurface) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(26.dp))
                Text(stringResource(R.string.forecast_title), Modifier.padding(start = 9.dp),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.percent, forecast.chance), color = palette.secondary,
                    fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.chance), Modifier.padding(start = margin), fontSize = 14.sp)
            }
            Caption(forecast.summary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.why), Modifier.weight(1f),
                    color = palette.secondary, fontWeight = FontWeight.SemiBold)
                Icon(painterResource(R.drawable.chevron), null, Modifier.size(18.dp), palette.secondary)
            }
        }
    }
}

@Composable
fun ForecastScreen(project: Project, back: () -> Unit) {
    // после взноса пересчитываем сбор, а прогноз берем из каталога
    val forecast = project.forecast
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(margin)) {
        Surface(color = palette.secondaryContainer, shape = rounded, contentColor = palette.onSurface) {
            Column(Modifier.fillMaxWidth().padding(margin), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.percent, forecast.chance), Modifier.weight(1f),
                        color = palette.secondary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(44.dp))
                }
                Heading(project.name)
                Text(forecast.summary)
            }
        }
        Heading(stringResource(R.string.forecast_progress))
        ProjectFunding(project)
        Section(stringResource(R.string.forecast_basis), forecast.basis)
        Section(stringResource(R.string.forecast_risk), forecast.risk)
        Caption(stringResource(R.string.forecast_disclaimer))
        Action(R.string.ok, click = back)
    }
}
