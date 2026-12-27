package com.example.pledge.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.pledge.R
import com.example.pledge.data.Author
import com.example.pledge.data.Project
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ProjectCard(
    project: Project,
    saved: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.rounding)))
            .clickable(role = Role.Button, onClick = onOpen),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
    ) {
        Box {
            ProjectCover(project)
            FavoriteToggle(
                saved = saved,
                onToggle = onToggleFavorite,
                onCover = true,
                modifier = Modifier.align(Alignment.TopEnd).padding(dimensionResource(R.dimen.space_xs)),
            )
        }
        Text(
            project.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        AuthorRow(project.author)
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_m)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_xs)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(
                            R.string.collected_of,
                            formatNumber(project.funding.raisedTon),
                            formatNumber(project.funding.targetTon),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f).padding(end = dimensionResource(R.dimen.space_xs)),
                    )
                    Text(
                        stringResource(R.string.funding_progress, project.funding.percent),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                FundingProgress(project.funding.progress)
            }
            ForecastBadge(project.forecast.chance)
        }
    }
}

@Composable
internal fun ProjectCover(project: Project, detail: Boolean = false) {
    val coverAspect = if (detail) R.integer.detail_cover_aspect_percent else R.integer.card_cover_aspect_percent
    val labelWidth = integerResource(R.integer.cover_label_width_percent) / 100f
    val shape = RoundedCornerShape(dimensionResource(R.dimen.rounding))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(integerResource(coverAspect) / 100f)
            .clip(shape)
            .background(colorResource(R.color.purple)),
    ) {
        Image(
            painter = painterResource(project.cover),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(labelWidth)
                .padding(start = dimensionResource(R.dimen.space_l)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_xs)),
        ) {
            val textColor = colorResource(R.color.on_dark)
            Text(
                text = project.name,
                fontSize = textSize(if (detail) R.dimen.detail_cover_title else R.dimen.card_cover_title),
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = project.kind,
                modifier = Modifier.widthIn(max = dimensionResource(R.dimen.cover_label_max_width)),
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun FavoriteToggle(
    saved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onCover: Boolean = false,
) {
    val label = stringResource(if (saved) R.string.remove_favorite else R.string.add_favorite)
    val tint = colorResource(if (onCover) R.color.purple else R.color.on_dark)
    val target = dimensionResource(R.dimen.touch_target)
    Box(
        modifier = modifier
            .height(target)
            .widthIn(min = target)
            .clip(CircleShape)
            .toggleable(value = saved, role = Role.Checkbox, onValueChange = { onToggle() }),
        contentAlignment = Alignment.Center,
    ) {
        val icon = if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart
        if (onCover) {
            Box(
                modifier = Modifier.background(colorResource(R.color.on_dark), CircleShape)
                    .padding(dimensionResource(R.dimen.space_s)),
                contentAlignment = Alignment.Center,
            ) {
                PledgeIcon(icon, label, tint = tint)
            }
        } else {
            PledgeIcon(icon, label, tint = tint)
        }
    }
}

@Composable
internal fun AuthorRow(author: Author, showChevron: Boolean = false) {
    val style = MaterialTheme.typography.bodySmall
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val iconSize = dimensionResource(R.dimen.icon_small)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = author.name,
            color = muted,
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
                .padding(end = dimensionResource(R.dimen.space_xs)),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_m)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(iconSize),
            )
            Text(formatNumber(author.rating), color = muted, style = style)
        }
        Text(
            pluralStringResource(R.plurals.author_project_count, author.projectCount, author.projectCount),
            color = muted,
            style = style,
        )
        if (showChevron) {
            Icon(
                painter = painterResource(R.drawable.ic_down),
                contentDescription = null,
                tint = muted,
                modifier = Modifier.size(iconSize).rotate(-90f),
            )
        }
    }
}

@Composable
internal fun FundingProgress(progress: Float) {
    val filled = MaterialTheme.colorScheme.primary
    val track = colorResource(R.color.track)
    val segments = integerResource(R.integer.progress_segments)
    val segmentGap = dimensionResource(R.dimen.progress_gap)
    val segmentRounding = dimensionResource(R.dimen.progress_rounding)
    Canvas(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.progress_height))) {
        val gap = segmentGap.toPx()
        val rounding = CornerRadius(segmentRounding.toPx())
        val segmentWidth = ((size.width - (segments - 1) * gap) / segments).coerceAtLeast(0f)
        repeat(segments) { index ->
            val start = Offset(index * (segmentWidth + gap), 0f)
            val fraction = (progress * segments - index).coerceIn(0f, 1f)
            drawRoundRect(track, start, Size(segmentWidth, size.height), rounding)
            if (fraction > 0) {
                drawRoundRect(filled, start, Size(segmentWidth * fraction, size.height), rounding)
            }
        }
    }
}

@Composable
private fun ForecastBadge(chance: Int) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(dimensionResource(R.dimen.space_m)))
            .padding(dimensionResource(R.dimen.space_s)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.ic_launcher),
            contentDescription = null,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
        )
        Column {
            Text(stringResource(R.string.forecast), style = MaterialTheme.typography.labelSmall)
            Text(
                stringResource(R.string.forecast_percent, chance),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
internal fun formatNumber(number: Number): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.number_format_locale))
    return NumberFormat.getNumberInstance(locale).format(number)
}
