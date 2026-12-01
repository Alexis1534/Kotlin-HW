package com.example.photofeed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.photofeed.data.GalleryError
import com.example.photofeed.data.Photo
import kotlinx.coroutines.flow.first

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.Role

@Composable
internal fun GalleryScreen(
    state: GalleryState,
    onRetryInitial: () -> Unit,
    onLoadNextPage: () -> Unit,
    onRetryNextPage: () -> Unit,
    onPhotoSelected: (Photo) -> Unit,
) {
    var onlyPortrait by rememberSaveable { mutableStateOf(false) }
    val visiblePhotos = remember(state.photos, onlyPortrait) {
        if (onlyPortrait) state.photos.filter { it.height > it.width } else state.photos
    }
    val gridState = key(onlyPortrait) { rememberLazyStaggeredGridState() }
    val photoCount = visiblePhotos.size
    val prefetchDistance = integerResource(R.integer.prefetch_distance)

    LaunchedEffect(
        gridState, state.photos.size, photoCount, prefetchDistance,
        state.appendLoading, state.appendError,
    ) {
        if (state.photos.isNotEmpty() && !state.appendLoading && state.appendError == null) {
            if (photoCount > 0) {
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.any { item ->
                        item.index < photoCount && item.index >= photoCount - prefetchDistance
                    }
                }.first { it }
            }
            onLoadNextPage()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = colorResource(R.color.accent),
            onPrimary = colorResource(R.color.on_accent),
            background = colorResource(R.color.surface),
            onBackground = colorResource(R.color.text_primary),
            surface = colorResource(R.color.card_surface),
            onSurface = colorResource(R.color.text_primary),
            onSurfaceVariant = colorResource(R.color.text_secondary),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier
                    .semantics { heading() }
                    .padding(
                        start = dimensionResource(R.dimen.space_l),
                        top = dimensionResource(R.dimen.header_top),
                        end = dimensionResource(R.dimen.space_l),
                        bottom = dimensionResource(R.dimen.header_bottom),
                    ),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = onlyPortrait,
                        role = Role.Switch,
                        onValueChange = { onlyPortrait = it },
                    )
                    .heightIn(min = dimensionResource(R.dimen.tap_target))
                    .padding(horizontal = dimensionResource(R.dimen.space_l)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.only_portrait_photos),
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Switch(checked = onlyPortrait, onCheckedChange = null)
            }

            HorizontalDivider(
                thickness = dimensionResource(R.dimen.header_line),
                color = colorResource(R.color.divider),
            )

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    state.initialLoading -> {
                        val loadingLabel = stringResource(R.string.loading_initial)
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.progress_main))
                                .semantics { contentDescription = loadingLabel },
                        )
                    }
                    state.initialError != null -> ErrorPanel(
                        error = state.initialError,
                        onRetry = onRetryInitial,
                        initial = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(dimensionResource(R.dimen.space_xl)),
                    )
                    else -> LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(integerResource(R.integer.gallery_columns)),
                        modifier = Modifier.fillMaxSize(),
                        state = gridState,
                        contentPadding = PaddingValues(dimensionResource(R.dimen.space_l)),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s)),
                        verticalItemSpacing = dimensionResource(R.dimen.space_s),
                    ) {
                        items(visiblePhotos, key = { it.position }) { photo ->
                            PhotoCard(photo = photo, onClick = { onPhotoSelected(photo) })
                        }
                        if (state.appendLoading || state.appendError != null) {
                            item(key = "pagination", span = StaggeredGridItemSpan.FullLine) {
                                PaginationFooter(state.appendError, onRetryNextPage)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(photo: Photo, onClick: () -> Unit) {
    var imageAttempt by remember(photo.imageUrl) { mutableIntStateOf(0) }
    var imageFailed by remember(photo.imageUrl, imageAttempt) { mutableStateOf(false) }

    Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card))) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(photo.width.toFloat() / photo.height)
                    .background(colorResource(R.color.image_placeholder))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                key(imageAttempt) {
                    AsyncImage(
                        model = photo.imageUrl,
                        contentDescription = stringResource(
                            R.string.photo_description,
                            photo.position,
                            photo.author,
                        ),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        onError = { imageFailed = true },
                        onSuccess = { imageFailed = false },
                    )
                }
                if (imageFailed) {
                    RetryButton(R.string.retry_image) { imageAttempt++ }
                }
            }
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.space_m)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_xs)),
            ) {
                Text(
                    text = stringResource(R.string.photo_number, photo.position),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = photo.author,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun PaginationFooter(error: GalleryError?, onRetry: () -> Unit) {
    Surface(shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card))) {
        if (error == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.space_l)),
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.space_m),
                    Alignment.CenterHorizontally,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_footer)),
                    strokeWidth = dimensionResource(R.dimen.progress_footer_stroke),
                )
                Text(
                    text = stringResource(R.string.loading_more),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            ErrorPanel(
                error = error,
                onRetry = onRetry,
                initial = false,
                modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.space_l)),
            )
        }
    }
}

@Composable
private fun ErrorPanel(
    error: GalleryError,
    onRetry: () -> Unit,
    initial: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_m)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (initial) {
            Icon(
                painter = painterResource(R.drawable.ic_photo),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.icon_error))
                    .padding(dimensionResource(R.dimen.space_m)),
            )
            Text(
                text = stringResource(R.string.error_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = stringResource(error.messageResource),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        RetryButton(R.string.retry, onRetry)
    }
}

@Composable
private fun RetryButton(label: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = dimensionResource(R.dimen.tap_target)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_button)),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.space_m)),
    ) {
        Text(stringResource(label), textAlign = TextAlign.Center)
    }
}

private val GalleryError.messageResource: Int
    get() = when (this) {
        GalleryError.NETWORK -> R.string.error_network
        GalleryError.SERVER -> R.string.error_server
        GalleryError.INVALID_RESPONSE -> R.string.error_response
        GalleryError.STORAGE -> R.string.error_storage
    }
