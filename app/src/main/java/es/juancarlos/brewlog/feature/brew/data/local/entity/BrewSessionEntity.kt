package es.juancarlos.brewlog.feature.brew.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity

@Entity(
    tableName = "brew_sessions",
    indices = [Index(value = ["recipeId"])],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BrewSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recipeId: Long,
    val date: Long,
    val actualTime: Int,
    val dosageIn: Double,
    val dosageOut: Double,
    val rating: Int,
    val defect: DefectType? = null,
    val photoPath: String? = null,
    val adjustmentNote: String? = null,
    val tastingNotes: String? = null,
    val grinder: String? = null,
    val grindSetting: String? = null,
    val basketType: String? = null
)
