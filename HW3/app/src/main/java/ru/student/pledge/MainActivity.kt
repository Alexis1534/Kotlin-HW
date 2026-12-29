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
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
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
    val focus = LocalFocusManager.current
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    fun openTab(name: String) {
        if (nav.currentDestination?.route == name) return
        nav.navigate(name) {
            popUpTo("home")
            launchSingleTop = true
        }
    }

    fun openForecast(id: Int) {
        focus.clearFocus()
        nav.navigate("forecast/$id") { launchSingleTop = true }
    }

    fun openProject(id: Int) {
        focus.clearFocus()
        nav.navigate("project/$id") { launchSingleTop = true }
    }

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
                                onClick = { openTab(tab.route) },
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
                composable(tab.route) {
                    Page(onWallet = { nav.navigate("wallet") }) { data ->
                        val projects = data.projects
                        when (tab.route) {
                            "home" -> ProjectList(projects, user, ::openProject, ::openForecast)
                            "favorites" -> FavoritesScreen(projects, user, ::openProject, ::openForecast) { openTab("home") }
                            "history" -> HistoryScreen(projects, user, ::openProject, ::openForecast) { openTab("home") }
                            "profile" -> ProfileScreen(data.profile, user, ::openTab) { nav.navigate("wallet") }
                        }
                    }
                }
            }
            composable("wallet") {
                Page(title = stringResource(R.string.my_wallet), back = { nav.popBackStack() }) {
                    WalletScreen(it.profile, user) { openTab("home") }
                }
            }

            // Navigation помещает целочисленный id в Bundle аргументов.
            composable("project/{id}", listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id")
                val model: CatalogModel = viewModel()
                val state by model.state.collectAsStateWithLifecycle()
                val catalog = (state as? CatalogState.Ready)?.catalog
                val project = catalog?.projects?.find { it.id == id }
                Page(
                    title = project?.name.orEmpty(),
                    back = { nav.popBackStack() },
                    action = { if (project != null) Heart(project, user, onDark = true) },
                    model = model
                ) { data ->
                    if (project == null) {
                        Message(R.string.missing, R.string.to_home) { openTab("home") }
                    } else {
                        ProjectScreen(project, data.profile, user,
                            author = { nav.navigate("author/$id") },
                            forecast = { openForecast(project.id) },
                            history = { openTab("history") }
                        )
                    }
                }
            }
            composable("forecast/{id}", listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id")
                Page(title = stringResource(R.string.forecast_title), back = { nav.popBackStack() }) { data ->
                    val project = data.projects.find { it.id == id }
                    if (project == null) Message(R.string.missing, R.string.to_home) { openTab("home") }
                    else ForecastScreen(user.funded(project)) { nav.popBackStack() }
                }
            }
            composable("author/{id}", listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id")
                Page(title = stringResource(R.string.author), back = { nav.popBackStack() }) { data ->
                    val project = data.projects.find { it.id == id }
                    if (project == null) Message(R.string.missing, R.string.to_home) { openTab("home") }
                    else AuthorScreen(project) { nav.popBackStack() }
                }
            }
        }
    }
}

@Composable
private fun Page(
    title: String = "",
    back: (() -> Unit)? = null,
    onWallet: () -> Unit = {},
    action: @Composable () -> Unit = { Logo() },
    model: CatalogModel = viewModel(),
    content: @Composable (Catalog) -> Unit
) {
    Column(Modifier.fillMaxSize().background(palette.background), horizontalAlignment = Alignment.CenterHorizontally) {
        Header(title, back, onWallet, action)
        Box(Modifier.widthIn(max = dimensionResource(R.dimen.max_width)).fillMaxSize()) {
            val state by model.state.collectAsStateWithLifecycle()
            when (val result = state) {
                CatalogState.Error -> Message(R.string.error, R.string.retry, model::retry)
                CatalogState.Loading -> Column(
                    Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = palette.secondary)
                    Text(stringResource(R.string.loading), Modifier.padding(gap))
                }
                is CatalogState.Ready -> content(result.catalog)
            }
        }
    }
}
