package ru.student.pledge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

val palette: ColorScheme
    @Composable get() = MaterialTheme.colorScheme

val margin @Composable get() = dimensionResource(R.dimen.margin)
val gap @Composable get() = dimensionResource(R.dimen.gap)
val rounded @Composable get() = RoundedCornerShape(dimensionResource(R.dimen.radius))

@Composable
fun pledgeColors() = lightColorScheme(
    primary = colorResource(R.color.plum),
    onPrimary = colorResource(R.color.lime),
    secondary = colorResource(R.color.purple),
    secondaryContainer = colorResource(R.color.lilac),
    background = colorResource(R.color.paper),
    surface = colorResource(R.color.paper),
    surfaceVariant = colorResource(R.color.track),
    onSurface = colorResource(R.color.ink),
    onBackground = colorResource(R.color.ink),
    onSurfaceVariant = colorResource(R.color.muted)
)

// показываем дробную часть через запятую при любом языке телефона
fun number(value: Number): String = NumberFormat.getInstance(Locale.forLanguageTag("ru")).format(value)

@Composable
fun Logo(size: Int = 32) {
    Image(painterResource(R.drawable.pledge), null, Modifier.size(size.dp))
}

@Composable
fun Header(title: String, back: (() -> Unit)?, wallet: () -> Unit, action: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(palette.primary).statusBarsPadding()
            .padding(horizontal = if (back == null) margin else gap).height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back == null) {
            Logo()
            Text(stringResource(R.string.app_name), Modifier.padding(start = 8.dp).weight(1f),
                color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
            Button(onClick = wallet, shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = gap),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.wallet))) {
                Icon(painterResource(R.drawable.wallet), null, Modifier.size(20.dp))
                Text(stringResource(R.string.wallet), Modifier.padding(start = 6.dp), color = Color.White)
            }
        } else {
            IconButton(onClick = back) {
                Icon(painterResource(R.drawable.back), stringResource(R.string.back), tint = Color.White)
            }
            Text(title, Modifier.weight(1f), color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1)
            action()
        }
    }
}

@Composable
fun Action(label: Int, enabled: Boolean = true, light: Boolean = false, click: () -> Unit) {
    Button(onClick = click, enabled = enabled, shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (light) palette.secondaryContainer else palette.primary,
            contentColor = if (light) palette.secondary else palette.onPrimary
        )
    ) { Text(stringResource(label), fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
}

@Composable
fun Message(text: Int, button: Int, click: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(margin, Alignment.CenterVertically)) {
        Surface(color = palette.secondaryContainer, shape = rounded) {
            Box(Modifier.padding(margin)) { Logo(44) }
        }
        Text(stringResource(text), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Action(button, click = click)
    }
}

@Composable
fun Info(title: String, text: String, close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text(title) },
        text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.ok)) } })
}

@Composable
fun Heading(text: String) {
    Text(text, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Caption(text: String) {
    Text(text, color = palette.onSurfaceVariant, fontSize = 13.sp, lineHeight = 19.sp)
}

@Composable
fun ItemRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = palette.onSurfaceVariant, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
