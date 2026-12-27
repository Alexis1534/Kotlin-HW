package com.example.pledge.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.pledge.R

internal enum class Category(@get:StringRes val label: Int) {
    DESIGN(R.string.category_design),
    GAMES(R.string.category_games),
    MUSIC(R.string.category_music),
}

internal data class Author(val name: String, val rating: Double, val projectCount: Int)

internal data class Funding(val raisedTon: Int, val targetTon: Int) {
    val progress: Float = (raisedTon.toFloat() / targetTon).coerceIn(0f, 1f)
    val percent: Int = (raisedTon.toLong() * 100 / targetTon).toInt()
}

internal data class Forecast(
    val chance: Int,
    val summary: String,
    val basis: String,
    val risk: String,
)

internal data class Project(
    val id: String,
    val name: String,
    val kind: String,
    val title: String,
    val category: Category,
    val author: Author,
    val funding: Funding,
    val summary: String,
    val forecast: Forecast,
    @get:DrawableRes val cover: Int,
)
