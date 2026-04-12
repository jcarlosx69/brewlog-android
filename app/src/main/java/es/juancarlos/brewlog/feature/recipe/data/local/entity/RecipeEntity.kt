package es.juancarlos.brewlog.feature.recipe.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod

@Entity(
    tableName = "recipes",
    foreignKeys = [
        ForeignKey(
            entity = CoffeeEntity::class,
            parentColumns = ["id"],
            childColumns = ["coffeeId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val coffeeId: Long,
    val method: BrewMethod,
    val dosageIn: Double,
    val dosageOut: Double,
    val ratio: Double,
    val waterTemp: Int,
    val grindSize: String,
    val targetTime: Int,
    val bloomTime: Int? = null,
    val notes: String? = null,
    val isFavorite: Boolean = false
)