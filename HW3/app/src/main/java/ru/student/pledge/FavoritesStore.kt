package ru.student.pledge

import android.content.Context

class FavoritesStore(context: Context) {
    private val preferences = context.getSharedPreferences("pledge", Context.MODE_PRIVATE)
    private val key = "favorite_project_ids"

    fun read(): Set<String> = preferences.getStringSet(key, emptySet()).orEmpty().toSet()

    fun save(ids: Set<String>) {
        preferences.edit().putStringSet(key, ids).apply()
    }
}
