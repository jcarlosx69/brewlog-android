package es.juancarlos.brewlog.feature.coffee.data.local

import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Convierte una entidad de Room al modelo de dominio.
 * Room guarda la fecha como Long (epoch millis), la convertimos a LocalDate.
 */
fun CoffeeEntity.toDomain(): Coffee = Coffee(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    country = country,
    process = process,
    roastDate = Instant.ofEpochMilli(roastDate)
        .atZone(ZoneId.systemDefault())
        .toLocalDate(),
    restDaysIdeal = restDaysIdeal,
    photoPath = photoPath,
    tasterNotes = tasterNotes,
    isActive = isActive
)

/**
 * Convierte un modelo de dominio a entidad de Room.
 * LocalDate se convierte a epoch millis para almacenarlo en SQLite.
 */
fun Coffee.toEntity(): CoffeeEntity = CoffeeEntity(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    country = country,
    process = process,
    roastDate = roastDate
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli(),
    restDaysIdeal = restDaysIdeal,
    photoPath = photoPath,
    tasterNotes = tasterNotes,
    isActive = isActive
)