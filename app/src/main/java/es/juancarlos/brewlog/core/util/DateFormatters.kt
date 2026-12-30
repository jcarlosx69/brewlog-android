package es.juancarlos.brewlog.core.util

import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatters {
    val esLocale: Locale = Locale.forLanguageTag("es-ES")
    val dayMonth: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", esLocale)
    val dayMonthYear: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", esLocale)
    val dayMonthTime: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM · HH:mm", esLocale)
    val dayMonthYearTime: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", esLocale)
}
