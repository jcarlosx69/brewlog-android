package es.juancarlos.brewlog.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import es.juancarlos.brewlog.core.database.AppDatabase
import es.juancarlos.brewlog.core.database.DatabaseMigrations
import es.juancarlos.brewlog.feature.brew.data.local.dao.BrewSessionDao
import es.juancarlos.brewlog.feature.coffee.data.local.dao.CoffeeDao
import es.juancarlos.brewlog.feature.recipe.data.local.dao.RecipeDao
import javax.inject.Singleton

/**
 * Módulo de Hilt para la capa de base de datos.
 *
 * @Module indica a Hilt que esta clase provee dependencias.
 * @InstallIn(SingletonComponent) significa que las dependencias
 * vivirán mientras viva la aplicación — solo se crea una instancia
 * de la base de datos en toda la vida del proceso.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Crea y provee la instancia única de AppDatabase.
     *
     * @Singleton garantiza que Room solo crea una conexión
     * a la base de datos, sin importar cuántas clases la pidan.
     *
     * fallbackToDestructiveMigration() indica que si la versión
     * de la BD cambia sin una migración definida, Room borrará
     * y recreará las tablas. Solo aceptable en desarrollo.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "brewlog.db"
        )
            .addMigrations(*DatabaseMigrations.ALL)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }

    /**
     * Provee el DAO de cafés extrayéndolo de la instancia de AppDatabase.
     * Hilt inyecta AppDatabase automáticamente gracias al @Provides de arriba.
     */
    @Provides
    @Singleton
    fun provideCoffeeDao(database: AppDatabase): CoffeeDao {
        return database.coffeeDao()
    }

    /**
     * Provee el DAO de recetas.
     */
    @Provides
    @Singleton
    fun provideRecipeDao(database: AppDatabase): RecipeDao {
        return database.recipeDao()
    }

    /**
     * Provee el DAO de sesiones de brew.
     */
    @Provides
    @Singleton
    fun provideBrewSessionDao(database: AppDatabase): BrewSessionDao {
        return database.brewSessionDao()
    }
}