package es.juancarlos.brewlog.feature.coffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType

@Entity(tableName = "coffees")
data class CoffeeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val roaster: String,
    val origin: String,
    val country: String,
    val process: ProcessType,
    val format: CoffeeFormat = CoffeeFormat.WHOLE_BEAN,
    val roastDate: Long,
    val restDaysIdeal: Int,
    val photoPath: String? = null,
    val tasterNotes: String? = null,
    val isActive: Boolean = true,
    val initialWeightGrams: Double = 250.0,
    val remainingWeightGrams: Double = 250.0,
    /** Precio opcional de la bolsa en euros. */
    val bagPriceEur: Double? = null
)