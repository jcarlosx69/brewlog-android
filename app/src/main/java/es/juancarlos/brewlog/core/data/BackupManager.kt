package es.juancarlos.brewlog.core.data

import androidx.room.withTransaction
import es.juancarlos.brewlog.core.database.AppDatabase
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.deserializeCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.serializeCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/** Estrategia al importar una copia de seguridad JSON. */
enum class BackupImportMode {
    /** Conserva los datos actuales y añade los registros importados remapeando IDs. */
    MERGE,
    /** Elimina cafés, recetas y sesiones actuales y los sustituye por los del archivo. */
    REPLACE
}

/** Resumen previo del contenido de un backup antes de confirmar su importación. */
data class BackupPreview(
    val coffeesCount: Int,
    val recipesCount: Int,
    val sessionsCount: Int
)

data class BackupImportResult(
    val coffeesImported: Int,
    val recipesImported: Int,
    val sessionsImported: Int,
    val mode: BackupImportMode = BackupImportMode.MERGE
)

/**
 * Gestiona exportación (JSON completo / CSV de sesiones) e importación atómica de copias de seguridad.
 */
@Singleton
class BackupManager @Inject constructor(
    private val appDatabase: AppDatabase,
    private val coffeeRepository: CoffeeRepository,
    private val recipeRepository: RecipeRepository,
    private val brewSessionRepository: BrewSessionRepository
) {

    suspend fun exportToJson(): String {
        val coffees = coffeeRepository.getAllCoffees().first()
        val recipes = recipeRepository.getAllRecipes().first()
        val sessions = brewSessionRepository.getAllSessions().first()

        val payload = BackupPayload(
            coffees = coffees,
            recipes = recipes.map { r ->
                RecipeBackup(
                    id = r.id,
                    coffeeId = r.coffeeId,
                    method = r.method,
                    dosageIn = r.dosageIn,
                    dosageOut = r.dosageOut,
                    waterTemp = r.waterTemp,
                    grindSize = r.grindSize,
                    targetTime = r.targetTime,
                    bloomTime = r.bloomTime,
                    notes = r.notes,
                    isFavorite = r.isFavorite,
                    grinder = r.grinder,
                    grindClicks = r.grindClicks,
                    basketType = r.basketType,
                    customTimerSteps = serializeCustomTimerSteps(r.customTimerSteps)
                )
            },
            sessions = sessions.map { s ->
                SessionBackup(
                    id = s.id,
                    recipeId = s.recipeId,
                    date = s.date,
                    actualTime = s.actualTime,
                    dosageIn = s.dosageIn,
                    dosageOut = s.dosageOut,
                    rating = s.rating,
                    defect = s.defect,
                    photoPath = s.photoPath,
                    adjustmentNote = s.adjustmentNote,
                    tastingNotes = s.tastingNotes,
                    grinder = s.grinder,
                    grindSetting = s.grindSetting,
                    basketType = s.basketType
                )
            }
        )
        return BackupSerializer.toJson(payload)
    }

    suspend fun exportSessionsToCsv(): String {
        val coffees = coffeeRepository.getAllCoffees().first()
        val recipes = recipeRepository.getAllRecipes().first()
        val sessions = brewSessionRepository.getAllSessions().first()
        return BackupSerializer.toSessionsCsv(coffees, recipes, sessions)
    }

    /** Analiza un JSON de backup sin modificar la base de datos para mostrar vista previa. */
    fun previewJson(rawJson: String): BackupPreview {
        val payload = BackupSerializer.fromJson(rawJson)
        return BackupPreview(
            coffeesCount = payload.coffees.size,
            recipesCount = payload.recipes.size,
            sessionsCount = payload.sessions.size
        )
    }

    /**
     * Importa cafés, recetas y sesiones desde JSON dentro de una transacción atómica.
     * - [BackupImportMode.MERGE]: remapea IDs y añade sin borrar los datos existentes.
     * - [BackupImportMode.REPLACE]: borra las tablas existentes antes de insertar el backup.
     */
    suspend fun importFromJson(
        rawJson: String,
        mode: BackupImportMode = BackupImportMode.MERGE
    ): BackupImportResult {
        val payload = BackupSerializer.fromJson(rawJson)
        var coffeesCount = 0
        var recipesCount = 0
        var sessionsCount = 0

        appDatabase.withTransaction {
            if (mode == BackupImportMode.REPLACE) {
                appDatabase.brewSessionDao().deleteAll()
                appDatabase.recipeDao().deleteAll()
                appDatabase.coffeeDao().deleteAll()
            }

            val coffeeIdMap = HashMap<Long, Long>()
            for (coffee in payload.coffees) {
                val newId = coffeeRepository.saveCoffee(coffee.copy(id = 0L))
                coffeeIdMap[coffee.id] = newId
                coffeesCount++
            }

            val recipeIdMap = HashMap<Long, Long>()
            for (recipe in payload.recipes) {
                val mappedCoffeeId = coffeeIdMap[recipe.coffeeId] ?: continue
                val newRecipeId = recipeRepository.saveRecipe(
                    Recipe(
                        id = 0L,
                        coffeeId = mappedCoffeeId,
                        method = recipe.method,
                        dosageIn = recipe.dosageIn,
                        dosageOut = recipe.dosageOut,
                        waterTemp = recipe.waterTemp,
                        grindSize = recipe.grindSize,
                        targetTime = recipe.targetTime,
                        bloomTime = recipe.bloomTime,
                        notes = recipe.notes,
                        isFavorite = recipe.isFavorite,
                        grinder = recipe.grinder,
                        grindClicks = recipe.grindClicks,
                        basketType = recipe.basketType,
                        customTimerSteps = deserializeCustomTimerSteps(recipe.customTimerSteps)
                    )
                )
                recipeIdMap[recipe.id] = newRecipeId
                recipesCount++
            }

            for (session in payload.sessions) {
                val mappedRecipeId = recipeIdMap[session.recipeId] ?: continue
                brewSessionRepository.saveSession(
                    BrewSession(
                        id = 0L,
                        recipeId = mappedRecipeId,
                        date = session.date,
                        actualTime = session.actualTime,
                        dosageIn = session.dosageIn,
                        dosageOut = session.dosageOut,
                        rating = session.rating,
                        defect = session.defect,
                        photoPath = session.photoPath,
                        adjustmentNote = session.adjustmentNote,
                        tastingNotes = session.tastingNotes,
                        grinder = session.grinder,
                        grindSetting = session.grindSetting,
                        basketType = session.basketType
                    )
                )
                sessionsCount++
            }
        }

        return BackupImportResult(
            coffeesImported = coffeesCount,
            recipesImported = recipesCount,
            sessionsImported = sessionsCount,
            mode = mode
        )
    }
}
