package ru.student.pledge

import org.json.JSONObject

data class Profile(
    val name: String, val initials: String, val wallet: String,
    val balance: Int, val rate: Int, val feeHundredths: Int
)

data class Forecast(
    val chance: Int,
    val summary: String,
    val basis: String,
    val risk: String
)

data class Project(
    val id: Int,
    val name: String,
    val image: String,
    val category: String,
    val kind: String,
    val title: String,
    val author: String,
    val rating: String,
    val works: Int,
    val raised: Int,
    val goal: Int,
    val description: String,
    val forecast: Forecast,
    val history: String,
    val reward: String
) {
    val progress: Int
        get() = (raised * 100L / goal).coerceIn(0, 100).toInt()
}

data class Catalog(val profile: Profile, val projects: List<Project>)

fun parseCatalog(text: String): Catalog {
    val root = JSONObject(text)
    val user = root.getJSONObject("profile")
    val profile = Profile(
        user.getString("name"), user.getString("initials"), user.getString("wallet"),
        user.getInt("balance"), user.getInt("rate"), user.getInt("feeHundredths")
    )
    require(profile.rate > 0 && profile.balance >= 0 && profile.feeHundredths >= 0)

    val array = root.getJSONArray("projects")
    val projects = mutableListOf<Project>()
    val ids = mutableSetOf<Int>()
    for (index in 0 until array.length()) {
        val item = array.getJSONObject(index)
        val forecast = item.getJSONObject("forecast")
        val project = Project(
            id = item.getInt("id"),
            name = item.getString("name"),
            image = item.getString("image"),
            category = item.getString("category"),
            kind = item.getString("kind"),
            title = item.getString("title"),
            author = item.getString("author"),
            rating = item.getString("rating"),
            works = item.getInt("works"),
            raised = item.getInt("raised"),
            goal = item.getInt("goal"),
            description = item.getString("description"),
            forecast = Forecast(
                chance = forecast.getInt("chance"),
                summary = forecast.getString("summary"),
                basis = forecast.getString("basis"),
                risk = forecast.getString("risk")
            ),
            history = item.getString("history"),
            reward = item.getString("reward")
        )
        require(project.goal > 0 && project.raised >= 0 && project.forecast.chance in 0..100)
        require(project.id > 0 && ids.add(project.id))
        projects.add(project)
    }
    return Catalog(profile, projects)
}

fun filterProjects(projects: List<Project>, category: String, query: String): List<Project> {
    val search = query.trim()
    return projects.filter { project ->
        val inCategory = category.isEmpty() || project.category == category
        val found = project.name.contains(search, ignoreCase = true) ||
            project.title.contains(search, ignoreCase = true) ||
            project.author.contains(search, ignoreCase = true)
        inCategory && found
    }
}
