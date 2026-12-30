package es.juancarlos.brewlog.feature.brew.data.local

import es.juancarlos.brewlog.feature.brew.data.local.entity.BrewSessionEntity
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import java.time.Instant
import java.time.ZoneId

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
    adjustmentNote = adjustmentNote,
    tastingNotes = tastingNotes,
    grinder = grinder,
    grindSetting = grindSetting,
    basketType = basketType
)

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
    adjustmentNote = adjustmentNote,
    tastingNotes = tastingNotes,
    grinder = grinder,
    grindSetting = grindSetting,
    basketType = basketType
)
