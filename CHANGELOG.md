# Historial de cambios (Changelog)

Todos los cambios notables de **BrewLog** se documentan en este archivo.

## [1.0.0] - 2026-12-30

### Añadido
- **Gestión de cafés**: alta/edición con formato (*En grano* / *Molido*), reposo ideal, frescura, foto persistente en almacenamiento interno (`filesDir/coffee_photos/`), peso de bolsa con descuento automático, recarga rápida `+250 g` y precio de bolsa opcional con cálculo de coste por taza.
- **Gestión de recetas y molinillos**: métodos Espresso, V60, AeroPress, Chemex, Prensa Francesa, Moka y Cold Brew; presets de ratio, escalador de dosis conectado al temporizador, clonado para otro molino, guía de molinos (Timemore C5 ESP Pro, DF54 y personalizados) y gráfico de tendencia Dial-In.
- **Cronómetro inteligente y personalizado**: anillo semáforo por zonas, soporte de fases y pausas recomendadas por método, editor visual de tramos personalizados (`Pausa X s → Continuar X s → Fin`) con parada automática opcional, pantalla siempre encendida, reloj monotónico, vibración y pitido suave opcional.
- **Cata y formación**: selector rápido de notas de cata, **Rueda de sabores SCAA interactiva** y **Guía de identificación de sabores**.
- **Historial y estadísticas**: valoración media, método favorito, defecto más común, consumo de los últimos 30 días, coste medio por taza, filtros combinables por estado/fecha/café, edición completa de sesiones y opción para compartir ficha de cata o receta.
- **Barista Club**: experiencia (XP), rangos, 8 insignias y Ruleta cafetera.
- **Perfil y personalización**: saludo horario personalizado, previsión de autonomía de café, temas (Sistema/Claro/Oscuro), 6 paletas de tarjetas, modo compacto y límites de tarjetas en Inicio.
- **Copia de seguridad y exportación**: exportación/importación JSON (modos *Fusionar* y *Reemplazar todo*) y exportación CSV mediante SAF.
- **Integración Android**: notificaciones locales opcionales con WorkManager (reposo óptimo, reserva baja y fin de Cold Brew), accesos directos (App Shortcuts) y widget de escritorio de reserva de café.
- **Calidad y compilación**: migración de `kapt` a KSP, reglas R8/ProGuard con `isShrinkResources = true`, tests unitarios JVM y test instrumentado `DatabaseMigrationTest` (`MigrationTestHelper` v1 → v8).

### Evolución del esquema Room (`AppDatabase`)
- **v1**: tablas base `coffees`, `recipes`, `brew_sessions`.
- **v2**: campos `grinder`, `basketType`, `grindSetting` e índices en claves foráneas (`coffeeId`, `recipeId`).
- **v3**: campo `format` (`WHOLE_BEAN` / `PRE_GROUND`) en `coffees`.
- **v4**: campo `grindClicks` en `recipes`.
- **v5**: cambio de `grindClicks` a `TEXT` (soporte `0.6.1`) y columna `tastingNotes` en `brew_sessions`.
- **v6**: columnas `initialWeightGrams` y `remainingWeightGrams` en `coffees`.
- **v7**: columna `customTimerSteps` en `recipes` para cronómetros personalizados por fases.
- **v8**: columna `bagPriceEur` en `coffees` para cálculo de coste por taza.
