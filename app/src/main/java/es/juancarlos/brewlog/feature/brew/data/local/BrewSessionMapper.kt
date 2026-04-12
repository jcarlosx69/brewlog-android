package es.juancarlos.brewlog.feature.brew.data.local

import es.juancarlos.brewlog.feature.brew.data.local.entity.BrewSessionEntity
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Convierte una entidad de Room al modelo de dominio.
 * La fecha se guarda como epoch millis y se convierte a LocalDateTime.
 */
fun BrewSessionEntity.toDomain(): BrewSession = BrewSession(
    id = id,
    recipeId = recipeId,
    date = Instant.ofEpochMilli(date)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime(),
    actualTime = actualTime,
    dosageIn = dosageIn,
    dosageOut = dosageOut,
    rating = rating,
    defect = defect,
    photoPath = photoPath,
    adjustmentNote = adjustmentNote
)

/**
 * Convierte un modelo de dominio a entidad de Room.
 * LocalDateTime se convierte a epoch millis para SQLite.
 */
fun BrewSession.toEntity(): BrewSessionEntity = BrewSessionEntity(
    id = id,
    recipeId = recipeId,
    date = date.atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli(),
    actualTime = actualTime,
    dosageIn = dosageIn,
    dosageOut = dosageOut,
    rating = rating,
    defect = defect,
    photoPath = photoPath,
    adjustmentNote = adjustmentNote
)