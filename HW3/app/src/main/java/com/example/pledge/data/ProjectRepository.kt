package com.example.pledge.data

import android.content.res.Resources
import com.example.pledge.R
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal class ProjectRepository(private val resources: Resources) {
    private var simulateFailure = resources.getBoolean(R.bool.catalog_fail_first_load)

    suspend fun load(): List<Project> = withContext(Dispatchers.IO) {
        delay(resources.getInteger(R.integer.catalog_delay_ms).toLong())
        if (simulateFailure) {
            simulateFailure = false
            throw IOException("Simulated catalog load failure")
        }
        val content = resources.openRawResource(R.raw.projects).bufferedReader().use { it.readText() }
        val catalog = JSONArray(content)
        List(catalog.length()) { index -> catalog.getJSONObject(index).toProject() }
    }

    private fun JSONObject.toProject(): Project {
        val id = getString("id")
        val category = Category.valueOf(getString("category"))
        val author = getJSONObject("author")
        val forecast = getJSONObject("forecast")
        val target = getInt("targetTon")
        val raised = getInt("raisedTon")
        val chance = forecast.getInt("chance")
        require(target > 0 && raised >= 0 && chance in 0..100)
        return Project(
            id = id,
            name = getString("name"),
            kind = getString("kind"),
            title = getString("title"),
            category = category,
            author = Author(
                name = author.getString("name"),
                rating = author.getDouble("rating"),
                projectCount = author.getInt("projectCount"),
            ),
            funding = Funding(raised, target),
            summary = getString("summary"),
            forecast = Forecast(
                chance = chance,
                summary = forecast.getString("summary"),
                basis = forecast.getString("basis"),
                risk = forecast.getString("risk"),
            ),
            cover = when (getString("cover")) {
                "luma" -> R.drawable.cover_luma
                "pereval" -> R.drawable.cover_pereval
                "echo" -> R.drawable.cover_echo
                else -> throw IllegalArgumentException("Unknown project cover")
            },
        )
    }
}
