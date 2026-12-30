package es.juancarlos.brewlog.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.juancarlos.brewlog.MainActivity
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import es.juancarlos.brewlog.feature.brew.presentation.BrewTimerScreen
import es.juancarlos.brewlog.feature.brew.presentation.HistoryScreen
import es.juancarlos.brewlog.feature.coffee.presentation.CoffeeDetailScreen
import es.juancarlos.brewlog.feature.coffee.presentation.CoffeeFormScreen
import es.juancarlos.brewlog.feature.coffee.presentation.CoffeeListScreen
import es.juancarlos.brewlog.feature.flavorwheel.presentation.FlavorWheelScreen
import es.juancarlos.brewlog.feature.flavorwheel.presentation.TastingGuideScreen
import es.juancarlos.brewlog.feature.gamification.presentation.BaristaHubScreen
import es.juancarlos.brewlog.feature.grinder.presentation.GrinderGuideScreen
import es.juancarlos.brewlog.feature.home.presentation.HomeScreen
import es.juancarlos.brewlog.feature.profile.presentation.ProfileScreen
import es.juancarlos.brewlog.feature.recipe.presentation.RecipeDetailScreen
import es.juancarlos.brewlog.feature.recipe.presentation.RecipeFormScreen
import es.juancarlos.brewlog.feature.recipe.presentation.RecipeListScreen
import es.juancarlos.brewlog.feature.settings.presentation.SettingsScreen
import es.juancarlos.brewlog.feature.welcome.presentation.SplashScreen

@Composable
fun BrewLogApp(
    showSplashOnStart: Boolean = true,
    shortcutAction: String? = null,
    favoriteRecipeId: Long? = null,
    onConsumeShortcutAction: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var splashVisible by rememberSaveable { mutableStateOf(showSplashOnStart) }

    // Navegación directa cuando se abre la app desde un acceso directo o desde el widget
    LaunchedEffect(shortcutAction, favoriteRecipeId) {
        when (shortcutAction) {
            MainActivity.SHORTCUT_BREW_FAVORITE -> {
                if (favoriteRecipeId != null && favoriteRecipeId > 0L) {
                    splashVisible = false
                    navController.navigate(BrewLogRoute.BrewTimer.create(favoriteRecipeId)) {
                        launchSingleTop = true
                    }
                    onConsumeShortcutAction()
                }
            }
            MainActivity.SHORTCUT_ADD_COFFEE -> {
                splashVisible = false
                navController.navigate(BrewLogRoute.CoffeeForm.create()) {
                    launchSingleTop = true
                }
                onConsumeShortcutAction()
            }
            MainActivity.SHORTCUT_FLAVOR_WHEEL -> {
                splashVisible = false
                navController.navigate(BrewLogRoute.FlavorWheel.create(picker = false)) {
                    launchSingleTop = true
                }
                onConsumeShortcutAction()
            }
        }
    }

    val topLevelRoutes = BottomNavTab.entries.map { it.route }.toSet()
    val showBottomBar = currentDestination?.route in topLevelRoutes

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BrewLogRoute.Home.route,
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable(BrewLogRoute.Home.route) {
                    HomeScreen(
                        onAddCoffee = { navController.navigate(BrewLogRoute.CoffeeForm.create()) },
                        onAddRecipe = { navController.navigate(BrewLogRoute.RecipeForm.create()) },
                        onCoffeeClick = { navController.navigate(BrewLogRoute.CoffeeDetail.create(it)) },
                        onRecipeClick = { navController.navigate(BrewLogRoute.RecipeDetail.create(it)) },
                        onStartBrew = { navController.navigate(BrewLogRoute.BrewTimer.create(it)) },
                        onSeeAllCoffees = { navigateToTab(BrewLogRoute.Coffees.route) },
                        onSeeAllRecipes = { navigateToTab(BrewLogRoute.Recipes.route) },
                        onSeeAllHistory = { navigateToTab(BrewLogRoute.History.route) },
                        onOpenFlavorWheel = { navController.navigate(BrewLogRoute.FlavorWheel.create(picker = false)) },
                        onOpenBaristaHub = { navController.navigate(BrewLogRoute.BaristaHub.route) },
                        onOpenSettings = { navController.navigate(BrewLogRoute.Settings.route) },
                        onOpenProfile = { navController.navigate(BrewLogRoute.Profile.route) }
                    )
                }

                composable(BrewLogRoute.Coffees.route) {
                    CoffeeListScreen(
                        onCoffeeClick = { navController.navigate(BrewLogRoute.CoffeeDetail.create(it)) },
                        onAddCoffeeClick = { navController.navigate(BrewLogRoute.CoffeeForm.create()) }
                    )
                }

                composable(
                    route = BrewLogRoute.CoffeeDetail.route,
                    arguments = listOf(navArgument("coffeeId") { type = NavType.LongType })
                ) {
                    CoffeeDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEditCoffee = { navController.navigate(BrewLogRoute.CoffeeForm.create(it)) },
                        onAddRecipe = { navController.navigate(BrewLogRoute.RecipeForm.create(coffeeId = it)) },
                        onRecipeClick = { navController.navigate(BrewLogRoute.RecipeDetail.create(it)) },
                        onStartBrew = { navController.navigate(BrewLogRoute.BrewTimer.create(it)) }
                    )
                }

                composable(
                    route = BrewLogRoute.CoffeeForm.route,
                    arguments = listOf(
                        navArgument("coffeeId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) {
                    CoffeeFormScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack() }
                    )
                }

                composable(BrewLogRoute.Recipes.route) {
                    RecipeListScreen(
                        onRecipeClick = { navController.navigate(BrewLogRoute.RecipeDetail.create(it)) },
                        onAddRecipeClick = { navController.navigate(BrewLogRoute.RecipeForm.create()) },
                        onAddCoffeeClick = { navController.navigate(BrewLogRoute.CoffeeForm.create()) },
                        onStartBrew = { navController.navigate(BrewLogRoute.BrewTimer.create(it)) }
                    )
                }

                composable(
                    route = BrewLogRoute.RecipeDetail.route,
                    arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
                ) {
                    RecipeDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEditRecipe = { navController.navigate(BrewLogRoute.RecipeForm.create(recipeId = it)) },
                        onCoffeeClick = { navController.navigate(BrewLogRoute.CoffeeDetail.create(it)) },
                        onStartBrew = { recipeId, scaledDose ->
                            navController.navigate(BrewLogRoute.BrewTimer.create(recipeId, scaledDose))
                        },
                        onRecipeCloned = { newId ->
                            navController.navigate(BrewLogRoute.RecipeDetail.create(newId))
                        }
                    )
                }

                composable(
                    route = BrewLogRoute.RecipeForm.route,
                    arguments = listOf(
                        navArgument("recipeId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                        navArgument("coffeeId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) {
                    RecipeFormScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack() },
                        onOpenGrinderGuide = { navController.navigate(BrewLogRoute.GrinderGuide.route) }
                    )
                }

                composable(BrewLogRoute.History.route) {
                    HistoryScreen(
                        onRecipeClick = { navController.navigate(BrewLogRoute.RecipeDetail.create(it)) }
                    )
                }

                composable(
                    route = BrewLogRoute.BrewTimer.route,
                    arguments = listOf(
                        navArgument("recipeId") { type = NavType.LongType },
                        navArgument("scaledDose") {
                            type = NavType.FloatType
                            defaultValue = -1f
                        }
                    )
                ) { backStackEntry ->
                    val wheelNotesRaw by backStackEntry.savedStateHandle
                        .getStateFlow<String?>("selected_flavor_notes", null)
                        .collectAsStateWithLifecycle()
                    val wheelNotes = wheelNotesRaw
                        ?.split("|")
                        ?.map { it.trim() }
                        ?.filter { it.isNotBlank() }
                    BrewTimerScreen(
                        onBack = { navController.popBackStack() },
                        onSessionSaved = { navController.popBackStack() },
                        onOpenFlavorWheel = { currentNotes ->
                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                "initial_flavor_notes",
                                currentNotes.joinToString("|")
                            )
                            navController.navigate(BrewLogRoute.FlavorWheel.create(picker = true))
                        },
                        selectedWheelNotes = wheelNotes,
                        onConsumeWheelNotes = {
                            backStackEntry.savedStateHandle.remove<String>("selected_flavor_notes")
                        }
                    )
                }

                composable(BrewLogRoute.GrinderGuide.route) {
                    GrinderGuideScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(BrewLogRoute.BaristaHub.route) {
                    BaristaHubScreen(
                        onBack = { navController.popBackStack() },
                        onStartBrew = { navController.navigate(BrewLogRoute.BrewTimer.create(it)) }
                    )
                }

                composable(BrewLogRoute.Settings.route) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenGrinderGuide = { navController.navigate(BrewLogRoute.GrinderGuide.route) },
                        onOpenProfile = { navController.navigate(BrewLogRoute.Profile.route) }
                    )
                }

                composable(BrewLogRoute.Profile.route) {
                    ProfileScreen(
                        onBack = { navController.popBackStack() },
                        onStartBrew = { navController.navigate(BrewLogRoute.BrewTimer.create(it)) }
                    )
                }

                composable(
                    route = BrewLogRoute.FlavorWheel.route,
                    arguments = listOf(
                        navArgument("picker") {
                            type = NavType.BoolType
                            defaultValue = false
                        }
                    )
                ) { backStackEntry ->
                    val isPicker = backStackEntry.arguments?.getBoolean("picker") ?: false
                    val initialNotes = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("initial_flavor_notes")
                        ?.split("|")
                        ?.map { it.trim() }
                        ?.filter { it.isNotBlank() }
                        .orEmpty()
                    FlavorWheelScreen(
                        onBack = { navController.popBackStack() },
                        onOpenTastingGuide = { navController.navigate(BrewLogRoute.TastingGuide.route) },
                        initialNotes = initialNotes,
                        onApplyNotes = if (isPicker) {
                            { selected ->
                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("selected_flavor_notes", selected.joinToString("|"))
                                navController.popBackStack()
                            }
                        } else null
                    )
                }

                composable(BrewLogRoute.TastingGuide.route) {
                    TastingGuideScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // Fullscreen Splash overlay: covers bottom bar & content until Home is loaded, then fades out smoothly
        AnimatedVisibility(
            visible = splashVisible,
            exit = fadeOut(animationSpec = tween(durationMillis = 350))
        ) {
            SplashScreen(onFinished = { splashVisible = false })
        }
    }
}
