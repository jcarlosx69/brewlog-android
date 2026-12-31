package es.juancarlos.brewlog.feature.coffee.data.local

import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

fun CoffeeEntity.toDomain(): Coffee = Coffee(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    country = country,
    process = process,
    format = format,
    roastDate = Instant.ofEpochMilli(roastDate)
        .plus(12, ChronoUnit.HOURS)
        .atZone(ZoneOffset.UTC)
        .toLocalDate(),
    restDaysIdeal = restDaysIdeal,
    photoPath = photoPath,
    tasterNotes = tasterNotes,
    isActive = isActive,
    initialWeightGrams = initialWeightGrams,
    remainingWeightGrams = remainingWeightGrams,
    bagPriceEur = bagPriceEur
)

fun Coffee.toEntity(): CoffeeEntity = CoffeeEntity(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    country = country,
    process = process,
    format = format,
    roastDate = roastDate
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli(),
    restDaysIdeal = restDaysIdeal,
    photoPath = photoPath,
    tasterNotes = tasterNotes,
    isActive = isActive,
    initialWeightGrams = initialWeightGrams,
    remainingWeightGrams = remainingWeightGrams,
    bagPriceEur = bagPriceEur
)
