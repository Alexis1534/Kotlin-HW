package ru.student.pledge

import android.content.res.Resources
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class ProjectRepository(private val resources: Resources) {
    private var simulateFailure = resources.getBoolean(R.bool.catalog_fail_first_load)

    suspend fun load(): Catalog {
        // без паузы индикатор загрузки почти не видно
        delay(resources.getInteger(R.integer.catalog_delay_ms).toLong())
        if (simulateFailure) {
            // имитируем ошибку только при первой попытке
            simulateFailure = false
            throw IOException()
        }
        // чтение файла и разбор данных выносим из главного потока
        return withContext(Dispatchers.IO) {
            resources.assets.open("catalog.json").bufferedReader().use {
                parseCatalog(it.readText())
            }
        }
    }
}
