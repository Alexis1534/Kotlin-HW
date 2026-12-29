package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(profile: Profile, user: UserModel, openTab: (String) -> Unit, wallet: () -> Unit) {
    var info by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(margin)) {
        Heading(stringResource(R.string.profile))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp).background(palette.primary, CircleShape), contentAlignment = Alignment.Center) {
                Text(profile.initials, color = palette.onPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(margin))
            Heading(profile.name)
        }
        Balance(profile, user, wallet)
        Spacer(Modifier.height(40.dp))
        Action(R.string.participation, light = true) { openTab("history") }
        Action(R.string.favorites, light = true) { openTab("favorites") }
        TextButton(onClick = { info = true }, Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.how), color = palette.secondary)
        }
    }
    if (info) Info(stringResource(R.string.how), stringResource(R.string.explanation)) { info = false }
}

@Composable
private fun Balance(profile: Profile, user: UserModel, open: (() -> Unit)? = null) {
    val tap = if (open == null) Modifier else Modifier.clickable(onClick = open)
    val ring = colorResource(R.color.white).copy(alpha = 0.18f)
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(palette.primary)
        .drawBehind {
            for (radius in listOf(96, 116, 136)) {
                drawCircle(ring, radius.dp.toPx(), Offset(size.width - 55.dp.toPx(), 28.dp.toPx()),
                    style = Stroke(1.dp.toPx()))
            }
        }
        .then(tap).padding(margin).heightIn(min = 100.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.my_wallet), color = colorResource(R.color.white), fontSize = 14.sp)
            Text(stringResource(R.string.ton, number((profile.balance * 100 - user.spent) / 100.0)),
                color = palette.onPrimary, fontWeight = FontWeight.Bold, fontSize = 30.sp)
        }
        Logo(86)
    }
}

@Composable
fun WalletScreen(profile: Profile, user: UserModel, home: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(margin)) {
        Balance(profile, user)
        ItemRow(stringResource(R.string.address), profile.wallet)
        HorizontalDivider()
        ItemRow(stringResource(R.string.balance),
            stringResource(R.string.rub, number((profile.balance * 100 - user.spent) * profile.rate / 100.0)))
        Caption(stringResource(R.string.rate, profile.rate))
        Caption(stringResource(R.string.demo))
        Action(R.string.to_home, click = home)
    }
}

@Composable
fun HistoryScreen(
    projects: List<Project>, user: UserModel, open: (Int) -> Unit,
    forecast: (Int) -> Unit, home: () -> Unit
) {
    val supported = projects.filter { user.contribution(it.id) > 0 }
    if (supported.isEmpty()) {
        Message(R.string.empty_payments, R.string.to_home, home)
    } else {
        ProjectList(supported, user, open, forecast, R.string.participation, showPayments = true)
    }
}
