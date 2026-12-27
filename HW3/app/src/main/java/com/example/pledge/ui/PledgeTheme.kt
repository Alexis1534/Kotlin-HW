package com.example.pledge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.pledge.R

@Composable
internal fun PledgeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = colorResource(R.color.purple),
            onPrimary = colorResource(R.color.on_dark),
            primaryContainer = colorResource(R.color.lilac),
            onPrimaryContainer = colorResource(R.color.ink),
            background = colorResource(R.color.page),
            onBackground = colorResource(R.color.ink),
            surface = colorResource(R.color.page),
            onSurface = colorResource(R.color.ink),
            onSurfaceVariant = colorResource(R.color.muted_ink),
            outlineVariant = colorResource(R.color.divider),
        ),
        content = content,
    )
}
