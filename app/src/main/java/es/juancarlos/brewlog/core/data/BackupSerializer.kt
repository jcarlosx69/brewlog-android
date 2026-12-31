package es.juancarlos.brewlog.core.data

import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BackupPayload(
    val version: Int = 1,
    val exportedAt: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
    val coffees: List<Coffee>,
    val recipes: List<RecipeBackup>,
    val sessions: List<SessionBackup>
)

data class RecipeBackup(
    val id: Long,
    val coffeeId: Long,
    val method: BrewMethod,
    val dosageIn: Double,
    val dosageOut: Double,
    val waterTemp: Int,
    val grindSize: String,
    val targetTime: Int,
    val bloomTime: Int?,
    val notes: String?,
    val isFavorite: Boolean,
    val grinder: String?,
    val grindClicks: String?,
    val basketType: String?,
    /** Tramos personalizados del cronómetro serializados (opcional). */
    val customTimerSteps: String? = null
)

data class SessionBackup(
    val id: Long,
    val recipeId: Long,
    val date: LocalDateTime,
    val actualTime: Int,
    val dosageIn: Double,
    val dosageOut: Double,
    val rating: Int,
    val defect: DefectType?,
    val photoPath: String?,
    val adjustmentNote: String?,
    val tastingNotes: String?,
    val grinder: String?,
    val grindSetting: String?,
    val basketType: String?
)

/**
 * Serializador y parser puro en Kotlin para copias de seguridad JSON y exportación CSV.
 * No depende de librerías externas ni de stubs de org.json para poder testearse en JVM puro.
 */
object BackupSerializer {

    fun toJson(payload: BackupPayload): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"version\": ").append(payload.version).append(",\n")
        sb.append("  \"exportedAt\": ").append(jsonString(payload.exportedAt)).append(",\n")

        sb.append("  \"coffees\": [")
        payload.coffees.forEachIndexed { idx, c ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {")
            sb.append("\"id\": ").append(c.id)
            sb.append(", \"name\": ").append(jsonString(c.name))
            sb.append(", \"roaster\": ").append(jsonString(c.roaster))
            sb.append(", \"origin\": ").append(jsonString(c.origin))
            sb.append(", \"country\": ").append(jsonString(c.country))
            sb.append(", \"process\": ").append(jsonString(c.process.name))
            sb.append(", \"format\": ").append(jsonString(c.format.name))
            sb.append(", \"roastDate\": ").append(jsonString(c.roastDate.toString()))
            sb.append(", \"restDaysIdeal\": ").append(c.restDaysIdeal)
            sb.append(", \"photoPath\": ").append(jsonNullableString(c.photoPath))
            sb.append(", \"tasterNotes\": ").append(jsonNullableString(c.tasterNotes))
            sb.append(", \"isActive\": ").append(c.isActive)
            sb.append(", \"initialWeightGrams\": ").append(c.initialWeightGrams)
            sb.append(", \"remainingWeightGrams\": ").append(c.remainingWeightGrams)
            sb.append(", \"bagPriceEur\": ").append(c.bagPriceEur ?: "null")
            sb.append("}")
        }
        sb.append(if (payload.coffees.isNotEmpty()) "\n  ],\n" else "],\n")

        sb.append("  \"recipes\": [")
        payload.recipes.forEachIndexed { idx, r ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {")
            sb.append("\"id\": ").append(r.id)
            sb.append(", \"coffeeId\": ").append(r.coffeeId)
            sb.append(", \"method\": ").append(jsonString(r.method.name))
            sb.append(", \"dosageIn\": ").append(r.dosageIn)
            sb.append(", \"dosageOut\": ").append(r.dosageOut)
            sb.append(", \"waterTemp\": ").append(r.waterTemp)
            sb.append(", \"grindSize\": ").append(jsonString(r.grindSize))
            sb.append(", \"targetTime\": ").append(r.targetTime)
            sb.append(", \"bloomTime\": ").append(r.bloomTime ?: "null")
            sb.append(", \"notes\": ").append(jsonNullableString(r.notes))
            sb.append(", \"isFavorite\": ").append(r.isFavorite)
            sb.append(", \"grinder\": ").append(jsonNullableString(r.grinder))
            sb.append(", \"grindClicks\": ").append(jsonNullableString(r.grindClicks))
            sb.append(", \"basketType\": ").append(jsonNullableString(r.basketType))
            sb.append(", \"customTimerSteps\": ").append(jsonNullableString(r.customTimerSteps))
            sb.append("}")
        }
        sb.append(if (payload.recipes.isNotEmpty()) "\n  ],\n" else "],\n")

        sb.append("  \"sessions\": [")
        payload.sessions.forEachIndexed { idx, s ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {")
            sb.append("\"id\": ").append(s.id)
            sb.append(", \"recipeId\": ").append(s.recipeId)
            sb.append(", \"date\": ").append(jsonString(s.date.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            sb.append(", \"actualTime\": ").append(s.actualTime)
            sb.append(", \"dosageIn\": ").append(s.dosageIn)
            sb.append(", \"dosageOut\": ").append(s.dosageOut)
            sb.append(", \"rating\": ").append(s.rating)
            sb.append(", \"defect\": ").append(jsonNullableString(s.defect?.name))
            sb.append(", \"photoPath\": ").append(jsonNullableString(s.photoPath))
            sb.append(", \"adjustmentNote\": ").append(jsonNullableString(s.adjustmentNote))
            sb.append(", \"tastingNotes\": ").append(jsonNullableString(s.tastingNotes))
            sb.append(", \"grinder\": ").append(jsonNullableString(s.grinder))
            sb.append(", \"grindSetting\": ").append(jsonNullableString(s.grindSetting))
            sb.append(", \"basketType\": ").append(jsonNullableString(s.basketType))
            sb.append("}")
        }
        sb.append(if (payload.sessions.isNotEmpty()) "\n  ]\n" else "]\n")
        sb.append("}\n")
        return sb.toString()
    }

    fun fromJson(raw: String): BackupPayload {
        val root = JsonParser(raw).parseValue() as? Map<*, *>
            ?: throw IllegalArgumentException("El archivo no es un JSON de copia de seguridad válido")

        val version = (root["version"] as? Number)?.toInt() ?: 1

        require(root["coffees"] is List<*>){
            "El archivo no es una copia de seguridad de BrewLog"
        }
        require(version <= 1){
            "La copia es de una versión más reciente de BrewLog"
        }
        
        val exportedAt = root["exportedAt"] as? String ?: ""

        val coffeesList = (root["coffees"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            Coffee(
                id = (m["id"] as? Number)?.toLong() ?: 0L,
                name = m["name"] as? String ?: return@mapNotNull null,
                roaster = m["roaster"] as? String ?: "",
                origin = m["origin"] as? String ?: "",
                country = m["country"] as? String ?: "",
                process = (m["process"] as? String)?.let {
                    runCatching { ProcessType.valueOf(it) }.getOrNull()
                } ?: ProcessType.WASHED,
                format = (m["format"] as? String)?.let {
                    runCatching { CoffeeFormat.valueOf(it) }.getOrNull()
                } ?: CoffeeFormat.WHOLE_BEAN,
                roastDate = (m["roastDate"] as? String)?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                } ?: LocalDate.now(),
                restDaysIdeal = (m["restDaysIdeal"] as? Number)?.toInt() ?: 10,
                photoPath = m["photoPath"] as? String,
                tasterNotes = m["tasterNotes"] as? String,
                isActive = m["isActive"] as? Boolean ?: true,
                initialWeightGrams = (m["initialWeightGrams"] as? Number)?.toDouble() ?: 250.0,
                remainingWeightGrams = (m["remainingWeightGrams"] as? Number)?.toDouble() ?: 250.0,
                bagPriceEur = (m["bagPriceEur"] as? Number)?.toDouble()
            )
        }

        val recipesList = (root["recipes"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val method = (m["method"] as? String)?.let {
                runCatching { BrewMethod.valueOf(it) }.getOrNull()
            } ?: BrewMethod.ESPRESSO
            RecipeBackup(
                id = (m["id"] as? Number)?.toLong() ?: 0L,
                coffeeId = (m["coffeeId"] as? Number)?.toLong() ?: return@mapNotNull null,
                method = method,
                dosageIn = (m["dosageIn"] as? Number)?.toDouble() ?: method.defaultDosageIn,
                dosageOut = (m["dosageOut"] as? Number)?.toDouble() ?: method.defaultDosageOut,
                waterTemp = (m["waterTemp"] as? Number)?.toInt() ?: method.defaultWaterTemp,
                grindSize = m["grindSize"] as? String ?: method.defaultGrindSize,
                targetTime = (m["targetTime"] as? Number)?.toInt() ?: method.defaultTargetTime,
                bloomTime = (m["bloomTime"] as? Number)?.toInt(),
                notes = m["notes"] as? String,
                isFavorite = m["isFavorite"] as? Boolean ?: false,
                grinder = m["grinder"] as? String,
                grindClicks = m["grindClicks"] as? String,
                basketType = m["basketType"] as? String,
                customTimerSteps = m["customTimerSteps"] as? String
            )
        }

        val sessionsList = (root["sessions"] as? List<*>).orEmpty().mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val dateStr = m["date"] as? String ?: return@mapNotNull null
            val parsedDate = runCatching { LocalDateTime.parse(dateStr) }.getOrNull() ?: LocalDateTime.now()
            SessionBackup(
                id = (m["id"] as? Number)?.toLong() ?: 0L,
                recipeId = (m["recipeId"] as? Number)?.toLong() ?: return@mapNotNull null,
                date = parsedDate,
                actualTime = (m["actualTime"] as? Number)?.toInt() ?: 0,
                dosageIn = (m["dosageIn"] as? Number)?.toDouble() ?: 0.0,
                dosageOut = (m["dosageOut"] as? Number)?.toDouble() ?: 0.0,
                rating = ((m["rating"] as? Number)?.toInt() ?: 3).coerceIn(1, 5),
                defect = (m["defect"] as? String)?.let {
                    runCatching { DefectType.valueOf(it) }.getOrNull()
                },
                photoPath = m["photoPath"] as? String,
                adjustmentNote = m["adjustmentNote"] as? String,
                tastingNotes = m["tastingNotes"] as? String,
                grinder = m["grinder"] as? String,
                grindSetting = m["grindSetting"] as? String,
                basketType = m["basketType"] as? String
            )
        }

        return BackupPayload(
            version = version,
            exportedAt = exportedAt,
            coffees = coffeesList,
            recipes = recipesList,
            sessions = sessionsList
        )
    }

    fun toSessionsCsv(
        coffees: List<Coffee>,
        recipes: List<es.juancarlos.brewlog.feature.recipe.domain.model.Recipe>,
        sessions: List<BrewSession>
    ): String {
        val coffeeById = coffees.associateBy { it.id }
        val recipeById = recipes.associateBy { it.id }
        val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

        val sb = StringBuilder()
        sb.appendLine(
            "Fecha,Café,Tostador,Método,Dosis (g),Salida (g),Tiempo (s),Caudal (g/s),Ratio,Molinillo,Ajuste,Cesta,Valoración,Estado,Defecto,Notas de cata,Notas de ajuste"
        )
        sessions.forEach { s ->
            val recipe = recipeById[s.recipeId]
            val coffee = recipe?.let { coffeeById[it.coffeeId] }
            val status = s.extractionStatusFor(recipe?.method)?.displayName.orEmpty()
            val flow = s.flowRate?.let { String.format(Locale.US, "%.2f", it) }.orEmpty()
            val ratio = if (s.ratio > 0) String.format(Locale.US, "1:%.2f", s.ratio) else ""
            val cols = listOf(
                s.date.format(dateFmt),
                coffee?.name.orEmpty(),
                coffee?.roaster.orEmpty(),
                recipe?.method?.displayName.orEmpty(),
                String.format(Locale.US, "%.1f", s.dosageIn),
                String.format(Locale.US, "%.1f", s.dosageOut),
                s.actualTime.toString(),
                flow,
                ratio,
                s.grinder.orEmpty(),
                s.grindSetting.orEmpty(),
                s.basketType.orEmpty(),
                s.rating.toString(),
                status,
                s.defect?.displayName.orEmpty(),
                s.tastingNotes.orEmpty(),
                s.adjustmentNote.orEmpty()
            )
            sb.appendLine(cols.joinToString(",") { csvEscape(it) })
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val needsQuote = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuote) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun jsonNullableString(value: String?): String =
        if (value == null) "null" else jsonString(value)

    private fun jsonString(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append(String.format(Locale.US, "\\u%04x", ch.code))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class JsonParser(private val input: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= input.length) throw IllegalArgumentException("JSON incompleto")
            return when (input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Carácter inesperado '${input[pos]}' en posición $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val map = LinkedHashMap<String, Any?>()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Se esperaba ',' o '}' en posición $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            skipWhitespace()
            val list = ArrayList<Any?>()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Se esperaba ',' o ']' en posición $pos")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < input.length) {
                val ch = input[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) throw IllegalArgumentException("Escape incompleto")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = input.substring(pos, (pos + 4).coerceAtMost(input.length))
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw IllegalArgumentException("Cadena sin cerrar")
        }

        private fun parseBoolean(): Boolean = when {
            input.startsWith("true", pos) -> {
                pos += 4
                true
            }
            input.startsWith("false", pos) -> {
                pos += 5
                false
            }
            else -> throw IllegalArgumentException("Booleano inválido en posición $pos")
        }

        private fun parseNull(): Any? {
            if (!input.startsWith("null", pos)) {
                throw IllegalArgumentException("Null inválido en posición $pos")
            }
            pos += 4
            return null
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < input.length && input[pos] in '0'..'9') pos++
            var isDecimal = false
            if (peek() == '.') {
                isDecimal = true
                pos++
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            if (peek() == 'e' || peek() == 'E') {
                isDecimal = true
                pos++
                if (peek() == '+' || peek() == '-') pos++
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            val token = input.substring(start, pos)
            return if (isDecimal) token.toDouble() else token.toLong()
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun expect(ch: Char) {
            if (peek() != ch) throw IllegalArgumentException("Se esperaba '$ch' en posición $pos")
            pos++
        }
    }
}
