package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SupportDialog(project: Project, profile: Profile, user: UserModel, close: () -> Unit, history: () -> Unit) {
    val amounts = integerArrayResource(R.array.amounts)
    var rubles by rememberSaveable { mutableIntStateOf(amounts.first()) }
    var agreed by rememberSaveable { mutableStateOf(false) }
    var checking by rememberSaveable { mutableStateOf(false) }
    var paid by rememberSaveable { mutableStateOf(false) }
    val tons = rubles / profile.rate
    val total = profile.costHundredths(tons)
    val available = user.availableHundredths(profile)
    val enough = total <= available

    if (paid) {
        AlertDialog(onDismissRequest = close, title = { Text(stringResource(R.string.paid)) },
            text = { ItemRow(project.name, stringResource(R.string.ton, number(tons))) },
            confirmButton = {
                TextButton(onClick = {
                    close()
                    history()
                }) { Text(stringResource(R.string.my_support)) }
            },
            dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.ok)) } })
        return
    }

    AlertDialog(
        onDismissRequest = close,
        title = { Text(project.name) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(gap)) {
                Caption(stringResource(R.string.demo))
                if (!checking) {
                    Text(stringResource(R.string.amount), fontWeight = FontWeight.SemiBold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (amount in amounts) {
                            FilterChip(selected = rubles == amount, onClick = { rubles = amount },
                                label = { Text(stringResource(R.string.rub, number(amount)), fontSize = 12.sp) })
                        }
                    }
                    Caption(stringResource(R.string.rate, profile.rate))
                    Text(stringResource(R.string.reward), fontWeight = FontWeight.SemiBold)
                    Caption(project.reward)
                }
                ItemRow(stringResource(R.string.balance), stringResource(R.string.ton, number(available / 100.0)))
                ItemRow(stringResource(R.string.amount), stringResource(R.string.ton, number(tons)))
                ItemRow(stringResource(R.string.fee), stringResource(R.string.ton, number(profile.feeHundredths / 100.0)))
                HorizontalDivider()
                ItemRow(stringResource(R.string.total), stringResource(R.string.ton, number(total / 100.0)))
                if (!enough) Text(stringResource(R.string.insufficient), color = palette.error)
                if (!checking) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { agreed = !agreed }) {
                        Checkbox(checked = agreed, onCheckedChange = { agreed = it })
                        Caption(stringResource(R.string.agree))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = agreed && enough, onClick = {
                // первое нажатие показывает итог, второе подтверждает взнос
                if (checking) {
                    paid = user.pay(project, profile, tons)
                } else {
                    checking = true
                }
            }) { Text(stringResource(if (checking) R.string.confirm else R.string.check)) }
        },
        dismissButton = {
            TextButton(onClick = { if (checking) checking = false else close() }) {
                Text(stringResource(if (checking) R.string.change else R.string.back))
            }
        }
    )
}
