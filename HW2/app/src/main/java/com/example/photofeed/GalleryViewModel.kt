package com.example.photofeed

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.photofeed.data.GalleryError
import com.example.photofeed.data.Photo
import com.example.photofeed.data.PhotoLoadException
import com.example.photofeed.data.PhotoRepository.Companion.FIRST_PAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GalleryState(
    val photos: List<Photo> = emptyList(),
    val initialLoading: Boolean = false,
    val initialError: GalleryError? = null,
    val appendLoading: Boolean = false,
    val appendError: GalleryError? = null,
)

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GalleryApplication).repository
    private val mutableState = MutableStateFlow(GalleryState())
    val state = mutableState.asStateFlow()
    private var nextPage: Int? = null

    init {
        loadInitial()
    }

    fun loadInitial() {
        val current = mutableState.value
        if (current.initialLoading || current.photos.isNotEmpty()) return
        mutableState.value = GalleryState(initialLoading = true)

        viewModelScope.launch {
            try {
                // если лента уже сохранена, показываем ее из базы
                val snapshot = repository.readCache() ?: repository.loadPage(FIRST_PAGE, 0)
                nextPage = snapshot.nextPage
                mutableState.value = GalleryState(photos = snapshot.photos)
            } catch (failure: PhotoLoadException) {
                mutableState.value = GalleryState(initialError = failure.reason)
            }
        }
    }

    fun loadNextPage(retry: Boolean = false) {
        val page = nextPage ?: return
        val current = mutableState.value
        if (current.appendLoading || (current.appendError != null && !retry)) return
        mutableState.value = current.copy(appendLoading = true, appendError = null)

        viewModelScope.launch {
            try {
                val result = repository.loadPage(page, current.photos.size)
                nextPage = result.nextPage
                mutableState.value = current.copy(
                    photos = current.photos + result.photos,
                    appendError = null,
                )
            } catch (failure: PhotoLoadException) {
                mutableState.value = current.copy(appendError = failure.reason)
            }
        }
    }
}
