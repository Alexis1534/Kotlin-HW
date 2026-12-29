package ru.student.pledge

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CatalogTest {
    private val source = File("src/main/assets/catalog.json").readText()

    private fun sample(count: Int): Catalog {
        val root = JSONObject(source)
        val example = root.getJSONArray("projects").getJSONObject(0)
        val items = JSONArray()
        for (id in 1..count) {
            items.put(JSONObject(example.toString()).put("id", id))
        }
        root.put("projects", items)
        return parseCatalog(root.toString())
    }

    @Test fun listCanBeEmpty() {
        assertTrue(sample(0).projects.isEmpty())
    }

    @Test fun oneItem() {
        assertEquals(1, sample(1).projects.size)
    }

    @Test fun largeList() {
        val projects = sample(500).projects
        assertEquals(500, projects.last().id)
        assertEquals(500, filterProjects(projects, "", "").size)
    }

    @Test fun searchAndCategory() {
        val projects = parseCatalog(source).projects
        assertEquals("Luma", filterProjects(projects, "Дизайн", " northFORM ").single().name)
        assertEquals("Эхо", filterProjects(projects, "", "виниле").single().name)
        assertTrue(filterProjects(projects, "Игры", "Luma").isEmpty())
    }

    @Test fun fundingProgress() {
        val lamp = sample(1).projects.first()
        assertEquals(67, lamp.progress)
        assertEquals(100, lamp.copy(raised = lamp.goal + 3).progress)
    }

    @Test(expected = org.json.JSONException::class)
    fun invalidJson() {
        parseCatalog("???")
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateIds() {
        val root = JSONObject(source)
        val projects = root.getJSONArray("projects")
        projects.put(projects.getJSONObject(0))
        parseCatalog(root.toString())
    }

    @Test fun musicProjectsHaveDifferentIds() {
        val music = filterProjects(parseCatalog(source).projects, "Музыка", "Эхо")
        assertEquals(2, music.size)
        assertNotEquals(music[0].id, music[1].id)
        assertNotEquals(music[0].forecast, music[1].forecast)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidForecast() {
        val root = JSONObject(source)
        root.getJSONArray("projects").getJSONObject(0).getJSONObject("forecast").put("chance", 101)
        parseCatalog(root.toString())
    }
}
