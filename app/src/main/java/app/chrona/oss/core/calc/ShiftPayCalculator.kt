package app.chrona.oss.core.calc

import java.time.LocalTime
import kotlin.math.min

data class ShiftPayInput(
    val clockIn: LocalTime,
    val clockOut: LocalTime,
    val unpaidBreakMinutes: Int = 30,
    val hourlyRate: Double = 25.0,
    val regularHoursThreshold: Double = 8.0,
    val overtimeMultiplier: Double = 1.5,
    val differentialPerHour: Double = 0.0
)

data class ShiftPayBreakdown(
    val grossDuration: TimeDuration,
    val breakDuration: TimeDuration,
    val netDuration: TimeDuration,
    val netHours: Double,
    val regularHours: Double,
    val overtimeHours: Double,
    val regularPay: Double,
    val overtimePay: Double,
    val differentialPay: Double,
    val totalGrossPay: Double,
    val crossedMidnight: Boolean
)

/**
 * Calculates shift duration, unpaid break deduction, regular vs overtime split,
 * optional shift differential, and total gross earnings.
 */
object ShiftPayCalculator {

    fun calculate(input: ShiftPayInput): ShiftPayBreakdown {
        val between = DurationCalculator.betweenTimes(
            startTime = input.clockIn,
            endTime = input.clockOut,
            breakMinutes = input.unpaidBreakMinutes
        )

        val netHours = between.netDuration.totalHours
        val threshold = input.regularHoursThreshold.coerceAtLeast(0.0)
        val regularHours = min(netHours, threshold)
        val overtimeHours = (netHours - threshold).coerceAtLeast(0.0)
        val rate = input.hourlyRate.coerceAtLeast(0.0)
        val multiplier = input.overtimeMultiplier.coerceAtLeast(1.0)
        val differential = input.differentialPerHour.coerceAtLeast(0.0)

        val regularPay = regularHours * rate
        val overtimePay = overtimeHours * rate * multiplier
        val differentialPay = netHours * differential
        val totalGrossPay = regularPay + overtimePay + differentialPay

        return ShiftPayBreakdown(
            grossDuration = between.grossDuration,
            breakDuration = between.breakDuration,
            netDuration = between.netDuration,
            netHours = netHours,
            regularHours = regularHours,
            overtimeHours = overtimeHours,
            regularPay = regularPay,
            overtimePay = overtimePay,
            differentialPay = differentialPay,
            totalGrossPay = totalGrossPay,
            crossedMidnight = between.crossedMidnight
        )
    }
}
