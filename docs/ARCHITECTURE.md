# Arquitectura de BrewLog

BrewLog sigue una arquitectura **feature-first** inspirada en Clean Architecture + MVVM unidireccional (`StateFlow` + Jetpack Compose con `collectAsStateWithLifecycle()`).

## Estructura de paquetes (`es.juancarlos.brewlog`)

```text
├── BrewLogApplication.kt        # Inicialización Hilt, canal de notificaciones y refresco de widget
├── MainActivity.kt              # Punto de entrada Compose, manejo de App Shortcuts y temas
├── core/
│   ├── data/                    # UserPreferences (DataStore), EquipmentDefaults, BackupManager/Serializer
│   ├── database/                # AppDatabase (v8), Converters, DatabaseMigrations (v1 -> v8)
│   ├── di/                      # DatabaseModule, RepositoryModule (Hilt SingletonComponent)
│   ├── navigation/              # BrewLogDestination, BrewLogNavHost, BottomNavTab
│   ├── notifications/           # BrewLogNotificationHelper, BrewLogReminderWorker, ColdBrewReadyWorker
│   ├── ui/
│   │   ├── components/          # Componentes compartidos (CustomTimerEditor, DialInTrendChart, etc.)
│   │   └── theme/               # Paleta de colores, tipografía y helpers de tarjetas personalizables
│   ├── util/                    # DateFormatters, PhotoStorageHelper, ShareHelper
│   └── widget/                  # BrewLogStockWidgetProvider (AppWidgetProvider)
└── feature/
    ├── brew/                    # BrewTimer (cronómetro + evaluación), History & estadísticas
    ├── coffee/                  # Listado, detalle, stock/precio y formulario de cafés
    ├── flavorwheel/             # Rueda de sabores SCAA interactiva y guía de cata
    ├── gamification/            # Barista Club (XP, rangos, insignias y ruleta)
    ├── grinder/                 # Guía de ajuste de molinos y conversor Timemore
    ├── home/                    # Pantalla de Inicio con resumen, reserva y accesos rápidos
    ├── profile/                 # Perfil barista, consumo diario y previsión de stock
    ├── recipe/                  # Listado, detalle, escalador, clonado y formulario de recetas
    ├── settings/                # Apariencia, molinos, notificaciones y backup JSON/CSV
    └── welcome/                 # Splash overlay animado con sello labjc.es
```

## Modelo de datos (Room v8)

- **`coffees`**: metadatos del café, formato (`WHOLE_BEAN` / `PRE_GROUND`), fechas de tueste y reposo, ruta interna de foto, peso inicial/restante (`initialWeightGrams`, `remainingWeightGrams`) y precio opcional (`bagPriceEur`).
- **`recipes`** (FK `coffeeId` → `coffees.id`, `ON DELETE CASCADE`): método (`BrewMethod`), dosis, temperatura, molienda, molino, clics (`TEXT`), cesta, notas, favorito y tramos de cronómetro personalizado (`customTimerSteps`).
- **`brew_sessions`** (FK `recipeId` → `recipes.id`, `ON DELETE CASCADE`): fecha, tiempo real, dosis/salida, valoración (`1..5`), defecto opcional, notas de cata, nota de ajuste, molino, ajuste y cesta.

Los esquemas exportados se almacenan en `app/schemas/es.juancarlos.brewlog.core.database.AppDatabase/1.json..8.json` y las migraciones explícitas están centralizadas en `DatabaseMigrations.kt`, verificadas por `DatabaseMigrationTest.kt`.

## Cómo extender BrewLog

- **Añadir un nuevo método de extracción**: agregar una entrada en el enum `BrewMethod` definiendo sus rangos óptimos de tiempo/ratio, presets, sugerencias de molino y fases base (`BrewStage`). Los formularios, la evaluación automática y el cronómetro se adaptan automáticamente.
- **Añadir un nuevo molinillo por defecto**: añadir un `GrinderProfile` en `EquipmentDefaults.grinderProfiles` (o desde la propia UI en *Ajustes → Molinillo y equipo → Añadir*).
- **Cambiar el esquema de Room**: incrementar `version` en `AppDatabase`, añadir la correspondiente `MIGRATION_X_Y` en `DatabaseMigrations.kt` (e incluirla en `ALL`), y actualizar `DatabaseMigrationTest.kt`.
