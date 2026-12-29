package ru.student.pledge

import android.app.Application
import android.content.Context
import android.content.res.Resources
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException

sealed interface CatalogState {
    data object Loading : CatalogState
    data object Error : CatalogState
    data class Ready(val catalog: Catalog) : CatalogState
}

class CatalogModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProjectRepository(application.resources)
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
                CatalogState.Ready(repository.load())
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
}

// Общее состояние всех экранов. Взносы учебные, суммы храним в сотых долях TON.
class UserModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("pledge", Context.MODE_PRIVATE)
    private val store = FavoritesStore(app)
    var favorites by mutableStateOf(store.read())
        private set
    var spent by mutableIntStateOf(prefs.getInt("spent", 0))
        private set

    fun toggle(id: Int) {
        val key = id.toString()
        favorites = if (key in favorites) favorites - key else favorites + key
        store.save(favorites)
    }

    // Изменение карты сразу обновляет ленту, детали и раздел «Участие».
    private var payments by mutableStateOf(
        prefs.all.filterKeys { it.startsWith("amount_") }
    )

    fun contribution(id: Int): Int = payments["amount_$id"] as? Int ?: 0

    fun funded(project: Project) = project.copy(raised = project.raised + contribution(project.id))

    fun pay(project: Project, profile: Profile, tons: Int): Boolean {
        if (contribution(project.id) > 0) return false
        val cost = tons * 100 + profile.feeHundredths
        if (tons <= 0 || cost > profile.balance * 100 - spent) return false
        spent += cost
        payments = payments + ("amount_${project.id}" to tons)
        prefs.edit()
            .putInt("spent", spent)
            .putInt("amount_${project.id}", tons)
            .apply()
        return true
    }
}
