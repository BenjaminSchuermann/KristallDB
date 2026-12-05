package app.kristallkammer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.kristallkammer.ui.screens.CategoryEditScreen
import app.kristallkammer.ui.screens.CategoryScreen
import app.kristallkammer.ui.screens.HomeScreen
import app.kristallkammer.ui.screens.PhotoViewerScreen
import app.kristallkammer.ui.screens.SettingsScreen
import app.kristallkammer.ui.screens.StatsScreen
import app.kristallkammer.ui.screens.StoneDetailScreen
import app.kristallkammer.ui.screens.StoneEditScreen
import app.kristallkammer.ui.screens.StoneListScreen
import app.kristallkammer.ui.theme.KristallTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KristallTheme {
                AppNavigation()
            }
        }
    }
}

object Routes {
    const val HOME = "home"
    fun category(id: Long) = "category/$id"
    fun stones(mode: String) = "stones/$mode"
    fun stone(id: Long) = "stone/$id"
    fun stoneEdit(id: Long, categoryId: Long = -1) = "stone_edit/$id?categoryId=$categoryId"
    fun categoryEdit(id: Long) = "category_edit/$id"
    fun photos(stoneId: Long, index: Int) = "photos/$stoneId/$index"
    const val STATS = "stats"
    const val SETTINGS = "settings"
}

@Composable
private fun AppNavigation() {
    val nav = rememberNavController()
    val idArg = navArgument("id") { type = NavType.LongType }

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onOpenCategory = { nav.navigate(Routes.category(it)) },
                onOpenAll = { nav.navigate(Routes.stones("all")) },
                onOpenFavorites = { nav.navigate(Routes.stones("fav")) },
                onOpenStone = { nav.navigate(Routes.stone(it)) },
                onNewStone = { nav.navigate(Routes.stoneEdit(0)) },
                onNewCategory = { nav.navigate(Routes.categoryEdit(0)) },
                onStats = { nav.navigate(Routes.STATS) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
            )
        }

        composable("category/{id}", arguments = listOf(idArg)) {
            CategoryScreen(
                onBack = { nav.popBackStack() },
                onOpenStone = { nav.navigate(Routes.stone(it)) },
                onNewStone = { catId -> nav.navigate(Routes.stoneEdit(0, catId)) },
                onEditCategory = { nav.navigate(Routes.categoryEdit(it)) },
            )
        }

        composable(
            "stones/{mode}",
            arguments = listOf(navArgument("mode") { type = NavType.StringType }),
        ) {
            StoneListScreen(
                onBack = { nav.popBackStack() },
                onOpenStone = { nav.navigate(Routes.stone(it)) },
                onNewStone = { nav.navigate(Routes.stoneEdit(0)) },
            )
        }

        composable("stone/{id}", arguments = listOf(idArg)) {
            StoneDetailScreen(
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.stoneEdit(it)) },
                onOpenPhoto = { id, index -> nav.navigate(Routes.photos(id, index)) },
                onOpenCategory = { nav.navigate(Routes.category(it)) },
            )
        }

        composable(
            "stone_edit/{id}?categoryId={categoryId}",
            arguments = listOf(
                idArg,
                navArgument("categoryId") { type = NavType.LongType; defaultValue = -1L },
            ),
        ) { entry ->
            val isNew = entry.arguments?.getLong("id") == 0L
            StoneEditScreen(
                onClose = { nav.popBackStack() },
                onSaved = { savedId ->
                    if (isNew) {
                        nav.navigate(Routes.stone(savedId)) {
                            popUpTo(entry.destination.id) { inclusive = true }
                        }
                    } else {
                        nav.popBackStack()
                    }
                },
            )
        }

        composable("category_edit/{id}", arguments = listOf(idArg)) { entry ->
            val isNew = entry.arguments?.getLong("id") == 0L
            CategoryEditScreen(
                onClose = { nav.popBackStack() },
                onSaved = { savedId ->
                    if (isNew) {
                        nav.navigate(Routes.category(savedId)) {
                            popUpTo(entry.destination.id) { inclusive = true }
                        }
                    } else {
                        nav.popBackStack()
                    }
                },
                onDeleted = {
                    // zurück zur Startseite (die Kategorie-Ansicht existiert nicht mehr)
                    nav.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }

        composable(
            "photos/{id}/{index}",
            arguments = listOf(idArg, navArgument("index") { type = NavType.IntType }),
        ) { entry ->
            PhotoViewerScreen(
                startIndex = entry.arguments?.getInt("index") ?: 0,
                onBack = { nav.popBackStack() },
            )
        }

        composable(Routes.STATS) {
            StatsScreen(
                onBack = { nav.popBackStack() },
                onOpenStone = { nav.navigate(Routes.stone(it)) },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { nav.popBackStack() })
        }
    }
}
