package app.chrona.oss.core.calc

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.temporal.ChronoUnit

data class DateArithmeticDelta(
    val years: Long = 0,
    val months: Long = 0,
    val weeks: Long = 0,
    val days: Long = 0,
    val hours: Long = 0,
    val minutes: Long = 0
)

data class DateDifferenceResult(
    val isNegative: Boolean,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Double,
    val businessDays: Long,
    val weekendDays: Long
)

object DateCalculator {

    fun add(base: LocalDateTime, delta: DateArithmeticDelta): LocalDateTime {
        return base
            .plusYears(delta.years)
            .plusMonths(delta.months)
            .plusWeeks(delta.weeks)
            .plusDays(delta.days)
            .plusHours(delta.hours)
            .plusMinutes(delta.minutes)
    }

    fun subtract(base: LocalDateTime, delta: DateArithmeticDelta): LocalDateTime {
        return base
            .minusYears(delta.years)
            .minusMonths(delta.months)
            .minusWeeks(delta.weeks)
            .minusDays(delta.days)
            .minusHours(delta.hours)
            .minusMinutes(delta.minutes)
    }

    fun difference(start: LocalDate, end: LocalDate): DateDifferenceResult {
        val negative = end.isBefore(start)
        val from = if (negative) end else start
        val to = if (negative) start else end

        val period = Period.between(from, to)
        val totalDays = ChronoUnit.DAYS.between(from, to)

        // Exact O(1) weekday/weekend count
        val fullWeeks = totalDays / 7L
        val remainder = (totalDays % 7L).toInt()
        var extraBusiness = 0L
        var extraWeekend = 0L
        for (offset in 0 until remainder) {
            val dow = from.plusDays(offset.toLong()).dayOfWeek
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                extraWeekend++
            } else {
                extraBusiness++
            }
        }

        return DateDifferenceResult(
            isNegative = negative,
            years = period.years,
            months = period.months,
            days = period.days,
            totalDays = totalDays,
            totalWeeks = totalDays / 7.0,
            businessDays = (fullWeeks * 5L) + extraBusiness,
            weekendDays = (fullWeeks * 2L) + extraWeekend
        )
    }
}
