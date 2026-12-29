package ru.student.pledge

import android.content.res.Resources
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// При включённом флаге первая попытка завершается ошибкой, повторная читает файл.
class ProjectRepository(private val resources: Resources) {
    private var simulateFailure = resources.getBoolean(R.bool.catalog_fail_first_load)

    suspend fun load(): Catalog {
        delay(resources.getInteger(R.integer.catalog_delay_ms).toLong())
        if (simulateFailure) {
            simulateFailure = false
            throw IOException()
        }
        return withContext(Dispatchers.IO) {
            resources.assets.open("catalog.json").bufferedReader().use {
                parseCatalog(it.readText())
            }
        }
    }
}
