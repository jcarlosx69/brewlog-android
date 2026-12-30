# ☕ BrewLog

> Diario personal de café de especialidad para Android — diseñado por **labjc.es**

**BrewLog** es una aplicación Android nativa escrita en **Kotlin** y **Jetpack Compose (Material 3)** para llevar el control completo de tus bolsas de café, calibrar recetas según tu molinillo, cronometrar extracciones por fases y analizar tu evolución en cada taza.

---

## ✨ Funcionalidades principales

### 1. Gestión de cafés y control de stock
- Registro de cafés **en grano** o **molido** (origen, país, tostador, proceso, fecha de tueste, días de reposo ideales, notas de cata y foto de la bolsa guardada en almacenamiento interno).
- Indicador de frescura y barra de progreso de reposo tras el tueste.
- **Control automático de reserva**: peso inicial/restante, descuento automático de gramos en cada extracción registrada, recarga rápida (`+250 g`), archivo/restauración con «Deshacer» y **previsión de autonomía en días** según tu consumo diario.
- **Precio de bolsa opcional** para calcular el **coste estimado por taza (€)**.

### 2. Recetas, ratios y molinillos
- Soporte completo para **Espresso**, **V60**, **AeroPress**, **Chemex**, **Prensa Francesa**, **Moka** y **Cold Brew**, adaptando automáticamente los campos que aplican a cada método (cesta solo en Espresso; temporizador y bloom ocultos en Moka y Cold Brew).
- **Gestión de molinillos personalizada** (Timemore C5 ESP Pro, DF54 y alta/baja de molinos propios indicando tipo, muelas y tipo de ajuste) con **guía interactiva de clics/dial** (soporta formatos con puntos como `0.6.1`) y sugerencias de molienda por método.
- **Escalador interactivo de dosis** manteniendo el ratio, **clonado de receta para otro molino**, **gráfico de tendencia Dial-In** frente a la banda óptima y botón **Compartir receta**.

### 3. Cronómetro inteligente y personalizado por fases
- **Anillo semáforo en tiempo real** (Bloom → Subextracción → Zona óptima → Sobreextracción) con pantalla siempre encendida, reloj monotónico, vibración y avisos sonoros opcionales.
- **Cronómetro personalizado por tramos** (`Pausa X s → Continuar X s → Pausa X s → Fin`) editable tanto al crear/editar la receta como en caliente desde el propio temporizador, con parada automática opcional al llegar a **Fin** y precarga desde las fases base del método.
- Registro post-extracción con valoración, caudal (`g/s`), defectos con sugerencias correctivas, notas de cata rápidas y **Rueda de sabores SCAA interactiva** + **Guía de cata**.

### 4. Historial, estadísticas y gamificación
- Estadísticas globales, **consumo de los últimos 30 días** (gramos y tazas), **coste medio por taza**, y filtros combinables por **estado de extracción** (adaptado a cada método), **rango temporal** (`Todo`, `7 días`, `30 días`, `Este año`) y **café**.
- Edición completa de sesiones (incluyendo notas de cata) y exportación de **ficha de cata** para compartir.
- **Barista Club**: sistema de XP, rangos, 8 insignias desbloqueables y **Ruleta cafetera** para elegir tu próxima taza.

### 5. Personalización, backup y utilidades Android
- **Perfil barista** con saludo horario personalizado, receta favorita y cálculo de previsión de stock.
- **Apariencia personalizable**: tema (Sistema/Claro/Oscuro), 6 estilos de color de tarjetas, modo compacto y límites de tarjetas en Inicio.
- **Copia de seguridad local** mediante SAF: exportación e importación **JSON** (con vista previa y modo *Fusionar* o *Reemplazar todo*) y exportación del historial a **CSV**.
- **Notificaciones locales opcionales (WorkManager)**: avisos de café listo tras reposo óptimo, reserva baja y fin de maceración en Cold Brew.
- **Widget de escritorio** (stock activo y acceso directo a receta favorita) y **App Shortcuts** al mantener pulsado el icono.

---

## 📸 Capturas de pantalla

| Detalle de receta | Temporizador (zona óptima) | Rueda de sabores SCAA |
| :---: | :---: | :---: |
| <img src="docs/screenshots/12-detalle-receta.png" width="230" alt="Detalle de receta" /> | <img src="docs/screenshots/15-temporizador-optimo.png" width="230" alt="Temporizador en zona óptima" /> | <img src="docs/screenshots/18-rueda-sabores-scaa.png" width="230" alt="Rueda de sabores SCAA" /> |

| Historial y estadísticas | Apariencia y tarjetas | Perfil barista |
| :---: | :---: | :---: |
| <img src="docs/screenshots/21-historial-estadisticas.png" width="230" alt="Historial y estadísticas" /> | <img src="docs/screenshots/04-ajustes-apariencia.png" width="230" alt="Menú y ajustes de apariencia" /> | <img src="docs/screenshots/02-perfil-barista.png" width="230" alt="Perfil barista" /> |

<details>
<summary><strong>Ver galería completa (21 capturas)</strong></summary>

#### Inicio, perfil y configuración
| Bienvenida inicial | Molinillos y equipo | Experiencia y copias de seguridad |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-bienvenida-vacio.png" width="220" alt="Bienvenida" /> | <img src="docs/screenshots/03-ajustes-molinillos.png" width="220" alt="Molinillos y equipo" /> | <img src="docs/screenshots/05-ajustes-backup.png" width="220" alt="Backup y experiencia" /> |

#### Cafés y recetas
| Nuevo café (datos y peso) | Nuevo café (precio y coste/taza) | Mis cafés |
| :---: | :---: | :---: |
| <img src="docs/screenshots/06-nuevo-cafe-1.png" width="220" alt="Nuevo café" /> | <img src="docs/screenshots/07-nuevo-cafe-2.png" width="220" alt="Precio y coste por taza" /> | <img src="docs/screenshots/08-lista-cafes.png" width="220" alt="Mis cafés" /> |

| Lista de recetas | Nueva receta (ratios y molino) | Cronómetro personalizado |
| :---: | :---: | :---: |
| <img src="docs/screenshots/09-lista-recetas.png" width="220" alt="Recetas" /> | <img src="docs/screenshots/10-nueva-receta-1.png" width="220" alt="Nueva receta" /> | <img src="docs/screenshots/11-nueva-receta-2.png" width="220" alt="Cronómetro personalizado" /> |

#### Temporizador, registro y guía de cata
| Temporizador listo | Extracción en curso | Registrar extracción |
| :---: | :---: | :---: |
| <img src="docs/screenshots/13-temporizador-listo.png" width="220" alt="Temporizador listo" /> | <img src="docs/screenshots/14-temporizador-en-curso.png" width="220" alt="Temporizador en curso" /> | <img src="docs/screenshots/16-registrar-extraccion-1.png" width="220" alt="Registrar extracción" /> |

| Notas de cata y ajuste | Guía de cata (pilares) | Guía de cata (Rueda SCAA) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/17-registrar-extraccion-2.png" width="220" alt="Notas de cata" /> | <img src="docs/screenshots/19-guia-cata-1.png" width="220" alt="Guía de cata 1" /> | <img src="docs/screenshots/20-guia-cata-2.png" width="220" alt="Guía de cata 2" /> |

</details>

---

## 🛠️ Stack técnico

- **Lenguaje**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM `2024.12.01`), Material 3, Navigation Compose
- **Inyección de dependencias**: Hilt (`2.54`) con **KSP** (`2.0.21-1.0.28`)
- **Persistencia**: Room (`2.6.1`, esquema v8 con migraciones explícitas `v1 → v8`) + Jetpack DataStore Preferences
- **Tareas en segundo plano**: WorkManager (`2.10.0`)
- **Imágenes**: Coil Compose (`2.7.0`)
- **Testing**: JUnit 4, `kotlinx-coroutines-test`, `room-testing` (`MigrationTestHelper`)

Para más detalles sobre módulos, tablas y cómo ampliar métodos o molinos, consulta [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## 🚀 Requisitos y compilación

- **Android Studio** Ladybug (o superior)
- **JDK**: 11 a 21 (el proyecto compila con `jvmTarget = 11`)
- **Android SDK**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`
- **Gradle Wrapper**: `8.13`

### Comandos útiles

```bash
# Compilar APK de depuración
./gradlew assembleDebug

# Ejecutar tests unitarios JVM
./gradlew testDebugUnitTest

# Ejecutar análisis estático de Android Lint
./gradlew lintDebug

# Compilar tests instrumentados (incluye MigrationTestHelper v1 -> v8)
./gradlew compileDebugAndroidTestKotlin

# Compilar APK release con R8/ProGuard y shrinkResources
./gradlew assembleRelease
```

---

## 💾 Importación de datos

La aplicación arranca limpia (0 cafés, 0 recetas y 0 extracciones). Si ya tienes un archivo de copia de seguridad JSON de BrewLog, puedes restaurarlo desde:

**Menú y ajustes → Copia de seguridad y exportación → Importar copia de seguridad (JSON)** (eligiendo *Fusionar* o *Reemplazar todo*).

---

## 📄 Licencia

Distribuido bajo la licencia MIT. Consulta [`LICENSE`](LICENSE) para más información.
