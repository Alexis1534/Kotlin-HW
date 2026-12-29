package ru.student.pledge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    // избранное и взносы общие для всех экранов
    private val user: UserModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            MaterialTheme(colorScheme = pledgeColors()) {
                PledgeApp(user)
            }
        }
    }
}

private data class Tab(val route: String, val title: Int, val icon: Int)

private val tabs = listOf(
    Tab("home", R.string.home, R.drawable.home),
    Tab("history", R.string.participation, R.drawable.layers),
    Tab("favorites", R.string.favorites, R.drawable.heart),
    Tab("profile", R.string.profile, R.drawable.profile)
)

@Composable
fun PledgeApp(user: UserModel) {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        bottomBar = {
            if (!keyboardVisible && tabs.any { it.route == route }) {
                Column {
                    HorizontalDivider(color = palette.surfaceVariant)
                    NavigationBar(containerColor = palette.background, tonalElevation = 0.dp) {
                        for (tab in tabs) {
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = { openTab(nav, tab.route) },
                                icon = { Icon(painterResource(tab.icon), null, Modifier.size(22.dp)) },
                                label = { Text(stringResource(tab.title), fontSize = 10.sp, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = palette.secondaryContainer,
                                    selectedIconColor = palette.secondary,
                                    selectedTextColor = palette.secondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding).imePadding()) {
            for (tab in tabs) {
                composable(tab.route) { Page(tab.route, nav, user) }
            }
            composable("wallet") { Page("wallet", nav, user) }

            // автора и прогноз ищем по id проекта
            val arguments = listOf(navArgument("id") { type = NavType.IntType })
            composable("project/{id}", arguments) { entry ->
                Page("project", nav, user, entry.arguments?.getInt("id"))
            }
            composable("forecast/{id}", arguments) { entry ->
                Page("forecast", nav, user, entry.arguments?.getInt("id"))
            }
            composable("author/{id}", arguments) { entry ->
                Page("author", nav, user, entry.arguments?.getInt("id"))
            }
        }
    }
}

private fun openTab(nav: NavController, name: String) {
    if (nav.currentDestination?.route == name) return

    // при смене вкладки оставляем в стеке только главную
    nav.navigate(name) {
        popUpTo("home")
        launchSingleTop = true
    }
}

@Composable
private fun Page(route: String, nav: NavController, user: UserModel, id: Int? = null) {
    val model: CatalogModel = viewModel()
    val result = model.state.collectAsStateWithLifecycle().value
    val focus = LocalFocusManager.current

    fun openProject(id: Int) {
        focus.clearFocus()
        nav.navigate("project/$id") { launchSingleTop = true }
    }

    fun openForecast(id: Int) {
        focus.clearFocus()
        nav.navigate("forecast/$id") { launchSingleTop = true }
    }

    fun back() {
        nav.popBackStack()
    }

    fun home() {
        openTab(nav, "home")
    }

    fun wallet() {
        nav.navigate("wallet")
    }

    // один раз ищем проект для заголовка и карточки
    val project = if (result is CatalogState.Ready && id != null) {
        result.catalog.projects.find { it.id == id }
    } else {
        null
    }
    val title = when (route) {
        "project" -> project?.name.orEmpty()
        "forecast" -> stringResource(R.string.forecast_title)
        "author" -> stringResource(R.string.author)
        "wallet" -> stringResource(R.string.my_wallet)
        else -> ""
    }

    Column(Modifier.fillMaxSize().background(palette.background), horizontalAlignment = Alignment.CenterHorizontally) {
        val isTab = tabs.any { it.route == route }
        Header(title, if (isTab) null else ::back, ::wallet) {
            when {
                route != "project" -> Logo()
                project != null -> Heart(project, user, onDark = true)
            }
        }
        Box(Modifier.widthIn(max = dimensionResource(R.dimen.max_width)).fillMaxSize()) {
            when (result) {
                CatalogState.Error -> Message(R.string.error, R.string.retry, model::retry)
                CatalogState.Loading -> Column(
                    Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = palette.secondary)
                    Text(stringResource(R.string.loading), Modifier.padding(gap))
                }
                is CatalogState.Ready -> {
                    val projects = result.catalog.projects
                    val profile = result.catalog.profile
                    when {
                        route == "home" -> ProjectList(projects, user, ::openProject, ::openForecast)
                        route == "favorites" -> FavoritesScreen(projects, user, ::openProject, ::openForecast, ::home)
                        route == "history" -> HistoryScreen(projects, user, ::openProject, ::openForecast, ::home)
                        route == "profile" -> ProfileScreen(profile, user, { openTab(nav, it) }, ::wallet)
                        route == "wallet" -> WalletScreen(profile, user, ::home)
                        project == null -> Message(R.string.missing, R.string.to_home, ::home)
                        route == "forecast" -> ForecastScreen(user.funded(project), ::back)
                        route == "author" -> AuthorScreen(project, ::back)
                        route == "project" -> ProjectScreen(
                            project, profile, user,
                            author = { nav.navigate("author/${project.id}") },
                            forecast = { openForecast(project.id) },
                            history = { openTab(nav, "history") }
                        )
                    }
                }
            }
        }
    }
}
