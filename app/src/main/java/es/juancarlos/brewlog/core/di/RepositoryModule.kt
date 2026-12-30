package es.juancarlos.brewlog.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import es.juancarlos.brewlog.feature.brew.data.repository.BrewSessionRepositoryImpl
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.data.repository.CoffeeRepositoryImpl
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.data.repository.RecipeRepositoryImpl
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCoffeeRepository(impl: CoffeeRepositoryImpl): CoffeeRepository

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindBrewSessionRepository(impl: BrewSessionRepositoryImpl): BrewSessionRepository
}
