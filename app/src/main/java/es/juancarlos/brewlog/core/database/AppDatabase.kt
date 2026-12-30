package es.juancarlos.brewlog.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import es.juancarlos.brewlog.feature.brew.data.local.dao.BrewSessionDao
import es.juancarlos.brewlog.feature.brew.data.local.entity.BrewSessionEntity
import es.juancarlos.brewlog.feature.coffee.data.local.dao.CoffeeDao
import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.recipe.data.local.dao.RecipeDao
import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity

/**
 * Base de datos principal de BrewLog.
 * Room genera la implementación concreta de esta clase abstracta.
 *
 * exportSchema = true guarda el esquema en /schemas para poder
 * crear migraciones controladas cuando cambie la estructura.
 */
@Database(
    entities = [
        CoffeeEntity::class,
        RecipeEntity::class,
        BrewSessionEntity::class
    ],
    version = 8,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    /** Proporciona acceso a las operaciones de la tabla de cafés */
    abstract fun coffeeDao(): CoffeeDao

    /** Proporciona acceso a las operaciones de la tabla de recetas */
    abstract fun recipeDao(): RecipeDao

    /** Proporciona acceso a las operaciones de la tabla de sesiones de brew */
    abstract fun brewSessionDao(): BrewSessionDao
}