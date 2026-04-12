package es.juancarlos.brewlog.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import es.juancarlos.brewlog.feature.brew.data.local.entity.BrewSessionEntity
import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity

@Database(
    entities = [
        CoffeeEntity::class,
        RecipeEntity::class,
        BrewSessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase()