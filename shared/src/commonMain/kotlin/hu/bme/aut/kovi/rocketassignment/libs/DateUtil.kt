package hu.bme.aut.kovi.rocketassignment.libs

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

fun getToday(): LocalDate {
    val currentMoment: Instant = Clock.System.now()
    val systemZone = getSystemTimeZone()
    return currentMoment.toLocalDateTime(systemZone).date
}

fun LocalDate.getMidnightISOString(): String {
    val monthStr = month.number.toString().padStart(2, '0')
    val dayStr = day.toString().padStart(2, '0')
    return "${this.year}-$monthStr-${dayStr}T00:00:00Z"
}

fun getSystemTimeZone(): TimeZone {
    return TimeZone.currentSystemDefault()
}

fun getUpcomingDays(daysCount: Int = 5): List<LocalDate> {
    val today = getToday()
    val upcoming = mutableListOf<LocalDate>()

    for (i in 0..daysCount) {
        val nextDay = today.plus(i, DateTimeUnit.DAY)
        upcoming.add(nextDay)
    }
    return upcoming
}

fun LocalDate.toUiString(): String {
    val monthStr = month.number.toString().padStart(2, '0')
    val dayStr = day.toString().padStart(2, '0')

    return "${this.year}. $monthStr. $dayStr."
}

fun LocalDateTime.toUiString(): String {
    val paddedMonth = this.monthNumber.toString().padStart(2, '0')
    val paddedDay = this.dayOfMonth.toString().padStart(2, '0')
    val paddedHour = this.hour.toString().padStart(2, '0')
    val paddedMinute = this.minute.toString().padStart(2, '0')

    return "${this.year}. $paddedMonth. $paddedDay. $paddedHour:$paddedMinute"
}

fun Instant.toLocalTimeString(timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val localDateTime = this.toLocalDateTime(timeZone)

    val hours = localDateTime.hour.toString().padStart(2, '0')
    val minutes = localDateTime.minute.toString().padStart(2, '0')

    return "$hours:$minutes"
}

fun String.toLocalTimeOrNull(): LocalTime? {
    val match = Regex("""^(\d{1,2}):(\d{2})$""").matchEntire(trim()) ?: return null
    val hour = match.groupValues[1].toIntOrNull() ?: return null
    val minute = match.groupValues[2].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return LocalTime(hour, minute)
}

fun LocalDate.getShortHungarianDayName(): String {
    return when (this.dayOfWeek) {
        DayOfWeek.MONDAY -> "Hét"
        DayOfWeek.TUESDAY -> "Kedd"
        DayOfWeek.WEDNESDAY -> "Sze"
        DayOfWeek.THURSDAY -> "Csü"
        DayOfWeek.FRIDAY -> "Pén"
        DayOfWeek.SATURDAY -> "Szo"
        DayOfWeek.SUNDAY -> "Vas"
    }
}