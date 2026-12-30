package es.juancarlos.brewlog.core.database

import androidx.room.TypeConverter
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod

class Converters {

    @TypeConverter
    fun fromProcessType(value: ProcessType): String = value.name

    @TypeConverter
    fun toProcessType(value: String): ProcessType = when (value) {
        "WHASHED" -> ProcessType.WASHED
        else -> ProcessType.valueOf(value)
    }

    @TypeConverter
    fun fromBrewMethod(value: BrewMethod): String = value.name

    @TypeConverter
    fun toBrewMethod(value: String): BrewMethod = when (value) {
        "EXPRESSO" -> BrewMethod.ESPRESSO
        else -> BrewMethod.valueOf(value)
    }

    @TypeConverter
    fun fromDefectType(value: DefectType?): String? = value?.name

    @TypeConverter
    fun toDefectType(value: String?): DefectType? = value?.let { DefectType.valueOf(it) }

    @TypeConverter
    fun fromCoffeeFormat(value: CoffeeFormat): String = value.name

    @TypeConverter
    fun toCoffeeFormat(value: String?): CoffeeFormat =
        value?.let { runCatching { CoffeeFormat.valueOf(it) }.getOrNull() } ?: CoffeeFormat.WHOLE_BEAN
}
