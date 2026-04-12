package es.juancarlos.brewlog.core.database

import androidx.room.TypeConverter
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod

class Converters {

    @TypeConverter
    fun fromProcessType(value: ProcessType): String = value.name

    @TypeConverter
    fun toProcessType(value: String): ProcessType = ProcessType.valueOf(value)

    @TypeConverter
    fun fromBrewMethod(value: BrewMethod): String = value.name

    @TypeConverter
    fun toBrewMethod(value: String): BrewMethod = BrewMethod.valueOf(value)

    @TypeConverter
    fun fromDefectType(value: DefectType?): String? = value?.name

    @TypeConverter
    fun toDefectType(value: String?): DefectType? = value?.let { DefectType.valueOf(it) }
}