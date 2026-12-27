package com.example.pledge.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class FavoritesStore(context: Context) {
    private val preferences = context.getSharedPreferences("pledge", Context.MODE_PRIVATE)

    suspend fun read(): Set<String> = withContext(Dispatchers.IO) {
        preferences.getStringSet(FAVORITES, emptySet()).orEmpty().toSet()
    }

    fun save(ids: Set<String>) {
        preferences.edit().putStringSet(FAVORITES, ids).apply()
    }

    private companion object {
        const val FAVORITES = "favorite_project_ids"
    }
}
