package app.chrona.oss.core.calc

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class BetweenResult(
    val grossDuration: TimeDuration,
    val breakDuration: TimeDuration,
    val netDuration: TimeDuration,
    val crossedMidnight: Boolean
)

/**
 * Calculates exact duration between two times or date-times.
 * Automatically treats end <= start (for same-day time mode) as overnight next-day shift.
 */
object DurationCalculator {

    fun betweenTimes(
        startTime: LocalTime,
        endTime: LocalTime,
        breakMinutes: Int = 0
    ): BetweenResult {
        val baseDate = LocalDate.of(2026, 1, 1)
        val start = LocalDateTime.of(baseDate, startTime)
        val crossedMidnight = !endTime.isAfter(startTime)
        val end = LocalDateTime.of(if (crossedMidnight) baseDate.plusDays(1) else baseDate, endTime)
        val gross = TimeDuration(Duration.between(start, end).toMillis())
        val breakDur = TimeDuration(breakMinutes.coerceAtLeast(0) * 60_000L)
        val net = TimeDuration((gross.totalMillis - breakDur.totalMillis).coerceAtLeast(0L))
        return BetweenResult(gross, breakDur, net, crossedMidnight)
    }

    fun betweenDateTimes(
        start: LocalDateTime,
        end: LocalDateTime,
        breakMinutes: Int = 0
    ): BetweenResult {
        val grossMs = Duration.between(start, end).toMillis()
        val gross = TimeDuration(grossMs)
        val breakDur = TimeDuration(breakMinutes.coerceAtLeast(0) * 60_000L)
        val net = if (grossMs >= 0) {
            TimeDuration((grossMs - breakDur.totalMillis).coerceAtLeast(0L))
        } else {
            gross
        }
        return BetweenResult(
            grossDuration = gross,
            breakDuration = breakDur,
            netDuration = net,
            crossedMidnight = start.toLocalDate() != end.toLocalDate()
        )
    }
}
