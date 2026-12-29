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

// пока файл загружается, пустой каталог показывать рано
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
        // пока файл грузится, повторный запрос не нужен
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

class UserModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("pledge", Context.MODE_PRIVATE)
    private val store = FavoritesStore(app)
    private var payments by mutableStateOf(readPayments())

    var favorites by mutableStateOf(store.read())
        private set
    var spent by mutableIntStateOf(prefs.getInt("spent", 0))
        private set

    fun toggle(id: Int) {
        val key = id.toString()
        favorites = if (key in favorites) favorites - key else favorites + key
        store.save(favorites)
    }

    private fun readPayments(): Map<String, Int> {
        val amounts = mutableMapOf<String, Int>()
        // из всех настроек выбираем только записи с префиксом amount_
        for ((key, amount) in prefs.all) {
            if (key.startsWith("amount_") && amount is Int) {
                amounts[key] = amount
            }
        }
        return amounts
    }

    fun contribution(id: Int): Int = payments["amount_$id"] ?: 0

    fun availableHundredths(profile: Profile): Int = profile.balance * 100 - spent

    // прибавляем взнос к исходной сумме из файла, чтобы не учесть его дважды
    fun funded(project: Project) = project.copy(raised = project.raised + contribution(project.id))

    fun pay(project: Project, profile: Profile, tons: Int): Boolean {
        // один проект можно поддержать только раз
        if (tons <= 0 || contribution(project.id) > 0) return false
        val cost = profile.costHundredths(tons)
        if (cost > availableHundredths(profile)) return false

        val key = "amount_${project.id}"
        spent += cost
        payments = payments + (key to tons)
        // в расходы включаем комиссию, в сбор проекта идет только сам взнос
        prefs.edit()
            .putInt("spent", spent)
            .putInt(key, tons)
            .apply()
        return true
    }
}
