package es.juancarlos.brewlog.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BrewLogRoute(val route: String) {
    data object Home : BrewLogRoute("home")
    data object Coffees : BrewLogRoute("coffees")
    data object Recipes : BrewLogRoute("recipes")
    data object History : BrewLogRoute("history")

    data object CoffeeDetail : BrewLogRoute("coffee/{coffeeId}") {
        fun create(coffeeId: Long) = "coffee/$coffeeId"
    }

    data object CoffeeForm : BrewLogRoute("coffee_form?coffeeId={coffeeId}") {
        fun create(coffeeId: Long? = null): String =
            if (coffeeId != null) "coffee_form?coffeeId=$coffeeId" else "coffee_form"
    }

    data object RecipeDetail : BrewLogRoute("recipe/{recipeId}") {
        fun create(recipeId: Long) = "recipe/$recipeId"
    }

    data object RecipeForm : BrewLogRoute("recipe_form?recipeId={recipeId}&coffeeId={coffeeId}") {
        fun create(recipeId: Long? = null, coffeeId: Long? = null): String {
            val params = buildList {
                if (recipeId != null) add("recipeId=$recipeId")
                if (coffeeId != null) add("coffeeId=$coffeeId")
            }
            return if (params.isEmpty()) "recipe_form" else "recipe_form?${params.joinToString("&")}"
        }
    }

    data object BrewTimer : BrewLogRoute("brew_timer/{recipeId}?scaledDose={scaledDose}") {
        fun create(recipeId: Long, scaledDose: Double? = null): String =
            if (scaledDose != null && scaledDose > 0.0) {
                "brew_timer/$recipeId?scaledDose=${scaledDose.toFloat()}"
            } else {
                "brew_timer/$recipeId"
            }
    }

    data object GrinderGuide : BrewLogRoute("grinder_guide")
    data object BaristaHub : BrewLogRoute("barista_hub")
    data object Settings : BrewLogRoute("settings")
    data object Profile : BrewLogRoute("profile")
    data object FlavorWheel : BrewLogRoute("flavor_wheel?picker={picker}") {
        fun create(picker: Boolean = false) = "flavor_wheel?picker=$picker"
    }
    data object TastingGuide : BrewLogRoute("tasting_guide")
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(BrewLogRoute.Home.route, "Inicio", Icons.Rounded.Home),
    COFFEES(BrewLogRoute.Coffees.route, "Cafés", Icons.Rounded.Coffee),
    RECIPES(BrewLogRoute.Recipes.route, "Recetas", Icons.AutoMirrored.Rounded.MenuBook),
    HISTORY(BrewLogRoute.History.route, "Historial", Icons.Rounded.History)
}
