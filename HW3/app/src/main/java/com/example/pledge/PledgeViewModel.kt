package com.example.pledge

import android.app.Application
import android.content.res.Resources
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pledge.data.FavoritesStore
import com.example.pledge.data.Project
import com.example.pledge.data.ProjectRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException

internal sealed interface CatalogState {
    data object Loading : CatalogState
    data object Error : CatalogState
    data class Ready(val projects: List<Project>, val favoriteIds: Set<String>) : CatalogState
}

internal class PledgeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProjectRepository(application.resources)
    private val favorites = FavoritesStore(application)
    private val mutableState = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val state = mutableState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (mutableState.value == CatalogState.Error) load()
    }

    private fun load() {
        mutableState.value = CatalogState.Loading
        viewModelScope.launch {
            mutableState.value = try {
                CatalogState.Ready(repository.load(), favorites.read())
            } catch (_: IOException) {
                CatalogState.Error
            } catch (_: JSONException) {
                CatalogState.Error
            } catch (_: IllegalArgumentException) {
                CatalogState.Error
            } catch (_: Resources.NotFoundException) {
                CatalogState.Error
            }
        }
    }

    fun toggleFavorite(projectId: String) {
        val current = mutableState.value as? CatalogState.Ready ?: return
        val ids = if (projectId in current.favoriteIds) {
            current.favoriteIds - projectId
        } else {
            current.favoriteIds + projectId
        }
        favorites.save(ids)
        mutableState.value = current.copy(favoriteIds = ids)
    }
}
