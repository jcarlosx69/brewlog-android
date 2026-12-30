package es.juancarlos.brewlog.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migraciones explícitas de Room (v1 -> v8) para proteger los datos
 * reales del usuario en futuras actualizaciones.
 */
object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE recipes ADD COLUMN grinder TEXT")
            db.execSQL("ALTER TABLE recipes ADD COLUMN basketType TEXT")
            db.execSQL("ALTER TABLE brew_sessions ADD COLUMN grinder TEXT")
            db.execSQL("ALTER TABLE brew_sessions ADD COLUMN grindSetting TEXT")
            db.execSQL("ALTER TABLE brew_sessions ADD COLUMN basketType TEXT")
            // Índices sobre claves foráneas (ausentes en la v1 original del repositorio)
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recipes_coffeeId ON recipes(coffeeId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_brew_sessions_recipeId ON brew_sessions(recipeId)")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE coffees ADD COLUMN format TEXT NOT NULL DEFAULT 'WHOLE_BEAN'")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE recipes ADD COLUMN grindClicks INTEGER")
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Recrear tabla recipes para cambiar grindClicks de INTEGER a TEXT
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS recipes_new (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    coffeeId INTEGER NOT NULL,
                    method TEXT NOT NULL,
                    dosageIn REAL NOT NULL,
                    dosageOut REAL NOT NULL,
                    ratio REAL NOT NULL,
                    waterTemp INTEGER NOT NULL,
                    grindSize TEXT NOT NULL,
                    targetTime INTEGER NOT NULL,
                    bloomTime INTEGER,
                    notes TEXT,
                    isFavorite INTEGER NOT NULL,
                    grinder TEXT,
                    grindClicks TEXT,
                    basketType TEXT,
                    FOREIGN KEY(coffeeId) REFERENCES coffees(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO recipes_new (
                    id, coffeeId, method, dosageIn, dosageOut, ratio, waterTemp,
                    grindSize, targetTime, bloomTime, notes, isFavorite,
                    grinder, grindClicks, basketType
                )
                SELECT
                    id, coffeeId, method, dosageIn, dosageOut, ratio, waterTemp,
                    grindSize, targetTime, bloomTime, notes, isFavorite,
                    grinder, CAST(grindClicks AS TEXT), basketType
                FROM recipes
                """.trimIndent()
            )
            db.execSQL("DROP TABLE recipes")
            db.execSQL("ALTER TABLE recipes_new RENAME TO recipes")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_recipes_coffeeId ON recipes(coffeeId)")

            db.execSQL("ALTER TABLE brew_sessions ADD COLUMN tastingNotes TEXT")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE coffees ADD COLUMN initialWeightGrams REAL NOT NULL DEFAULT 250.0")
            db.execSQL("ALTER TABLE coffees ADD COLUMN remainingWeightGrams REAL NOT NULL DEFAULT 250.0")
        }
    }

    /** Añade soporte de tramos personalizados (pausa / continuar / fin) por receta. */
    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE recipes ADD COLUMN customTimerSteps TEXT")
        }
    }

    /** Añade precio opcional de la bolsa (€) para calcular el coste por taza. */
    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE coffees ADD COLUMN bagPriceEur REAL")
        }
    }

    val ALL: Array<Migration> = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8
    )
}
