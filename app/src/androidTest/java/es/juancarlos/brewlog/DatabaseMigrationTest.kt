package es.juancarlos.brewlog

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.juancarlos.brewlog.core.database.AppDatabase
import es.juancarlos.brewlog.core.database.DatabaseMigrations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests instrumentados que validan las migraciones de Room desde la versión 1 hasta la 8
 * usando los esquemas exportados en `app/schemas/`.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    private val testDbName = "brewlog-migration-test.db"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrateAll_1_to_8_preservesExistingDataAndAddsColumns() {
        // Creamos una base de datos en versión 1 con un café, una receta y una sesión
        helper.createDatabase(testDbName, 1).apply {
            execSQL(
                """
                INSERT INTO coffees (id, name, roaster, origin, country, process, roastDate, restDaysIdeal, photoPath, tasterNotes, isActive)
                VALUES (1, 'Huila Test', 'Toma', 'Huila', 'Colombia', 'WASHED', 1700000000000, 10, NULL, 'Caramelo', 1)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO recipes (id, coffeeId, method, dosageIn, dosageOut, ratio, waterTemp, grindSize, targetTime, bloomTime, notes, isFavorite)
                VALUES (10, 1, 'ESPRESSO', 18.0, 36.0, 2.0, 93, 'Fino', 28, NULL, 'Test v1', 1)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO brew_sessions (id, recipeId, date, actualTime, dosageIn, dosageOut, rating, defect, photoPath, adjustmentNote)
                VALUES (100, 10, 1700050000000, 27, 18.0, 36.0, 5, NULL, NULL, 'Rico')
                """.trimIndent()
            )
            close()
        }

        // Ejecutamos todas las migraciones explícitas hasta v8 y validamos el esquema
        val migratedDb = helper.runMigrationsAndValidate(
            testDbName,
            8,
            true,
            *DatabaseMigrations.ALL
        )

        // Comprobamos que el café sobrevivió con los valores por defecto de v2..v8
        migratedDb.query("SELECT name, format, initialWeightGrams, remainingWeightGrams, bagPriceEur FROM coffees WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Huila Test", cursor.getString(0))
            assertEquals("WHOLE_BEAN", cursor.getString(1))
            assertEquals(250.0, cursor.getDouble(2), 0.01)
            assertEquals(250.0, cursor.getDouble(3), 0.01)
            assertTrue(cursor.isNull(4))
        }

        // Comprobamos que la receta sobrevivió con la columna customTimerSteps (v7)
        migratedDb.query("SELECT grindSize, customTimerSteps FROM recipes WHERE id = 10").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Fino", cursor.getString(0))
            assertTrue(cursor.isNull(1))
        }

        migratedDb.close()
    }
}
