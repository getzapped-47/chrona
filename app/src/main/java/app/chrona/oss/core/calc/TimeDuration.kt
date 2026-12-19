package app.chrona.oss.core.calc

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Immutable exact duration representation backed by milliseconds.
 * Supports negative values cleanly for subtraction results.
 */
@JvmInline
value class TimeDuration(val totalMillis: Long) : Comparable<TimeDuration> {

    val isNegative: Boolean get() = totalMillis < 0L
    val absMillis: Long get() = abs(totalMillis)

    val totalSeconds: Double get() = totalMillis / 1_000.0
    val totalMinutes: Double get() = totalMillis / 60_000.0
    val totalHours: Double get() = totalMillis / 3_600_000.0
    val totalDays: Double get() = totalMillis / 86_400_000.0

    fun breakdown(includeDays: Boolean = false): DurationParts {
        var remaining = absMillis / 1_000L
        val millis = absMillis % 1_000L
        val days = if (includeDays) remaining / 86_400L else 0L
        if (includeDays) remaining %= 86_400L
        val hours = remaining / 3_600L
        remaining %= 3_600L
        val minutes = remaining / 60L
        val seconds = remaining % 60L
        return DurationParts(
            negative = isNegative,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            millis = millis
        )
    }

    /** Formats e.g. `6h 20m`, `14h 36m 12s`, `-1h 15m`, `0s`. */
    fun formatCompact(includeDays: Boolean = false, showZeroSeconds: Boolean = false): String {
        val p = breakdown(includeDays)
        val parts = mutableListOf<String>()
        if (p.days > 0) parts += "${p.days}d"
        if (p.hours > 0) parts += "${p.hours}h"
        if (p.minutes > 0) parts += "${p.minutes}m"
        if (p.seconds > 0 || (showZeroSeconds && parts.isEmpty())) parts += "${p.seconds}s"
        if (parts.isEmpty()) return "0m"
        val prefix = if (p.negative) "−" else ""
        return prefix + parts.joinToString(" ")
    }

    /** Formats e.g. `06:20:00` or `-01:15:30`. */
    fun formatClock(includeSeconds: Boolean = true): String {
        val p = breakdown(includeDays = false)
        val prefix = if (p.negative) "−" else ""
        return if (includeSeconds) {
            String.format("%s%02d:%02d:%02d", prefix, p.hours, p.minutes, p.seconds)
        } else {
            String.format("%s%02d:%02d", prefix, p.hours, p.minutes)
        }
    }

    fun formatDecimal(unit: TimeUnitKind, precision: Int = 2): String {
        val value = when (unit) {
            TimeUnitKind.DAYS -> totalDays
            TimeUnitKind.HOURS -> totalHours
            TimeUnitKind.MINUTES -> totalMinutes
            TimeUnitKind.SECONDS -> totalSeconds
        }
        val sign = if (value < 0) "−" else ""
        val formatted = String.format("%.${precision}f", abs(value))
            .trimEnd('0')
            .trimEnd('.')
            .ifEmpty { "0" }
        return "$sign$formatted${unit.suffix}"
    }

    operator fun plus(other: TimeDuration): TimeDuration = TimeDuration(totalMillis + other.totalMillis)
    operator fun minus(other: TimeDuration): TimeDuration = TimeDuration(totalMillis - other.totalMillis)
    operator fun times(factor: Double): TimeDuration = TimeDuration((totalMillis * factor).roundToLong())
    operator fun div(divisor: Double): TimeDuration =
        if (divisor == 0.0) error("Cannot divide by zero")
        else TimeDuration((totalMillis / divisor).roundToLong())

    override fun compareTo(other: TimeDuration): Int = totalMillis.compareTo(other.totalMillis)

    companion object {
        val ZERO = TimeDuration(0L)

        fun fromParts(
            days: Double = 0.0,
            hours: Double = 0.0,
            minutes: Double = 0.0,
            seconds: Double = 0.0
        ): TimeDuration {
            val totalMs = ((days * 86_400.0) + (hours * 3_600.0) + (minutes * 60.0) + seconds) * 1_000.0
            return TimeDuration(totalMs.roundToLong())
        }
    }
}

data class DurationParts(
    val negative: Boolean,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val millis: Long
)

enum class TimeUnitKind(val suffix: String, val label: String) {
    DAYS("d", "Days"),
    HOURS("h", "Hours"),
    MINUTES("m", "Minutes"),
    SECONDS("s", "Seconds")
}
