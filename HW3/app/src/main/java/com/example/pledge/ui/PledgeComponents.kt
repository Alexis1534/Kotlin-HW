package com.example.pledge.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.example.pledge.R

@Composable
internal fun PledgeHeader(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val light = colorResource(R.color.on_dark)
    val margin = dimensionResource(R.dimen.page_margin)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.header))
            .statusBarsPadding()
            .heightIn(min = dimensionResource(R.dimen.toolbar_height))
            .padding(start = if (onBack == null) margin else dimensionResource(R.dimen.space_s), end = margin),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                PledgeIcon(R.drawable.ic_back, stringResource(R.string.back), tint = light)
            }
        } else {
            PledgeMark()
        }
        Text(
            text = title ?: stringResource(R.string.app_name),
            modifier = Modifier.weight(1f),
            color = light,
            style = if (title == null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        trailing()
    }
}

@Composable
internal fun PledgeBottomBar(showFavorites: Boolean, onTabSelected: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).navigationBarsPadding()) {
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            PledgeTab(
                label = R.string.home,
                icon = R.drawable.ic_home,
                selected = !showFavorites,
                onClick = { onTabSelected(false) },
                modifier = Modifier.weight(1f),
            )
            PledgeTab(
                label = R.string.favorites,
                icon = R.drawable.ic_heart,
                selected = showFavorites,
                onClick = { onTabSelected(true) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PledgeTab(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = dimensionResource(R.dimen.bottom_bar_height))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.space_xs)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, CircleShape)
                .padding(horizontal = dimensionResource(R.dimen.space_l), vertical = dimensionResource(R.dimen.space_xs)),
        ) {
            PledgeIcon(icon, tint = color)
        }
        Text(stringResource(label), color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun PledgeIcon(
    @DrawableRes icon: Int,
    description: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = description,
        tint = tint,
        modifier = modifier.size(dimensionResource(R.dimen.icon_size)),
    )
}

@Composable
internal fun PledgeMark(modifier: Modifier = Modifier.size(dimensionResource(R.dimen.mark_size))) {
    Image(painterResource(R.drawable.ic_pledge), contentDescription = null, modifier = modifier)
}

@Composable
internal fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
internal fun PledgeButton(
    @StringRes label: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondary: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.touch_target)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.rounding)),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (secondary) colorResource(R.color.lilac) else colorResource(R.color.header),
            contentColor = if (secondary) colorResource(R.color.purple) else colorResource(R.color.lime),
        ),
    ) {
        Text(stringResource(label), textAlign = TextAlign.Center)
    }
}

@Composable
internal fun LoadingIndicator(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.loading)
    CircularProgressIndicator(modifier.semantics { contentDescription = label })
}

@Composable
internal fun StatusMessage(
    @StringRes label: Int,
    modifier: Modifier = Modifier,
    @StringRes action: Int? = null,
    onAction: () -> Unit = {},
    @DrawableRes badge: Int? = null,
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.page_margin)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_l)),
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.empty_mark_size))
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(R.drawable.ic_launcher),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.mark_size)),
            )
            if (badge != null) {
                PledgeIcon(
                    badge,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
        }
        Text(
            stringResource(label),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (action != null) {
            PledgeButton(action, onAction, secondary = true)
        }
    }
}

@Composable
internal fun textSize(resource: Int): TextUnit {
    val dimension = dimensionResource(resource)
    return with(LocalDensity.current) { dimension.toSp() }
}
