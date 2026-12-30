package es.juancarlos.brewlog.feature.flavorwheel.domain

import androidx.compose.ui.graphics.Color

data class FlavorSubCategory(
    val name: String,
    val color: Color,
    val notes: List<String>
)

data class FlavorCategory(
    val id: String,
    val name: String,
    val color: Color,
    val subCategories: List<FlavorSubCategory>
)

object FlavorWheelData {

    val quickTastingNotes = listOf(
        "Chocolate",
        "Caramelo",
        "Avellana",
        "Frutos rojos",
        "Cítricos",
        "Jazmín",
        "Melocotón",
        "Miel",
        "Panela",
        "Cacao",
        "Vainilla",
        "Manzana",
        "Especias",
        "Té negro"
    )

    val categories: List<FlavorCategory> = listOf(
        FlavorCategory(
            id = "floral",
            name = "Floral",
            color = Color(0xFFD81B60),
            subCategories = listOf(
                FlavorSubCategory("Floral", Color(0xFFE95C8B), listOf("Jazmín", "Rosa", "Manzanilla")),
                FlavorSubCategory("Té", Color(0xFF9E3B56), listOf("Té negro", "Bergamota"))
            )
        ),
        FlavorCategory(
            id = "fruity",
            name = "Afrutado",
            color = Color(0xFFD62828),
            subCategories = listOf(
                FlavorSubCategory("Bayas", Color(0xFFC9384F), listOf("Mora", "Frambuesa", "Arándano", "Fresa")),
                FlavorSubCategory("Fruta seca", Color(0xFFB33B46), listOf("Pasa", "Ciruela pasa")),
                FlavorSubCategory("Otras frutas", Color(0xFFE56343), listOf("Cereza", "Melocotón", "Manzana", "Pera", "Piña", "Coco", "Uva")),
                FlavorSubCategory("Cítricos", Color(0xFFF39C12), listOf("Naranja", "Limón", "Lima", "Pomelo"))
            )
        ),
        FlavorCategory(
            id = "sour_fermented",
            name = "Ácido / Fermentado",
            color = Color(0xFFD9A404),
            subCategories = listOf(
                FlavorSubCategory("Ácido", Color(0xFFE0B422), listOf("Acidez cítrica", "Acidez málica", "Acidez brillante")),
                FlavorSubCategory("Fermentado", Color(0xFFA98324), listOf("Vinoso", "Fermentado", "Licoroso", "Whisky"))
            )
        ),
        FlavorCategory(
            id = "green_vegetative",
            name = "Verde / Vegetal",
            color = Color(0xFF2D6A4F),
            subCategories = listOf(
                FlavorSubCategory("Herbal", Color(0xFF40916C), listOf("Herbal", "Fresco", "Heno", "Verde oscuro")),
                FlavorSubCategory("Vegetal", Color(0xFF6B8E23), listOf("Vegetal", "Aceite de oliva", "Cereal verde"))
            )
        ),
        FlavorCategory(
            id = "other",
            name = "Otros",
            color = Color(0xFF008B9A),
            subCategories = listOf(
                FlavorSubCategory("Terroso / Madera", Color(0xFF6C8A96), listOf("Madera", "Terroso", "Mineral")),
                FlavorSubCategory("Químico", Color(0xFF5697B2), listOf("Salino", "Amargo", "Medicinal"))
            )
        ),
        FlavorCategory(
            id = "roasted",
            name = "Tostado",
            color = Color(0xFFC84B31),
            subCategories = listOf(
                FlavorSubCategory("Cereal", Color(0xFFD4926A), listOf("Malta", "Grano", "Galleta")),
                FlavorSubCategory("Tostado oscuro", Color(0xFF9E4735), listOf("Tostado", "Ahumado", "Tabaco"))
            )
        ),
        FlavorCategory(
            id = "spices",
            name = "Especias",
            color = Color(0xFF9B2226),
            subCategories = listOf(
                FlavorSubCategory("Especias dulces", Color(0xFFB54856), listOf("Canela", "Clavo", "Nuez moscada", "Anís")),
                FlavorSubCategory("Picante", Color(0xFF7D2434), listOf("Pimienta", "Pungente"))
            )
        ),
        FlavorCategory(
            id = "nutty_cocoa",
            name = "Frutos secos / Cacao",
            color = Color(0xFF8D5524),
            subCategories = listOf(
                FlavorSubCategory("Frutos secos", Color(0xFFB07D56), listOf("Avellana", "Almendra", "Cacahuete", "Nuez")),
                FlavorSubCategory("Cacao", Color(0xFF6E3F24), listOf("Cacao", "Chocolate", "Chocolate negro"))
            )
        ),
        FlavorCategory(
            id = "sweet",
            name = "Dulce",
            color = Color(0xFFE85D04),
            subCategories = listOf(
                FlavorSubCategory("Azúcar moreno", Color(0xFFC86D44), listOf("Caramelo", "Miel", "Panela", "Sirope de arce", "Melaza")),
                FlavorSubCategory("Vainilla", Color(0xFFDF827A), listOf("Vainilla", "Dulce aromático", "Azúcar tostado"))
            )
        )
    )
}
