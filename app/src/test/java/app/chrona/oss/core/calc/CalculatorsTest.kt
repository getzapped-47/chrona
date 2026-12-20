package app.chrona.oss.core.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class CalculatorsTest {

    @Test
    fun durationBetweenHandlesOvernightAndBreak() {
        val res = DurationCalculator.betweenTimes(
            startTime = LocalTime.of(22, 0),
            endTime = LocalTime.of(6, 30),
            breakMinutes = 30
        )
        assertTrue(res.crossedMidnight)
        assertEquals("8h 30m", res.grossDuration.formatCompact())
        assertEquals("8h", res.netDuration.formatCompact())
    }

    @Test
    fun durationBetweenSameDay() {
        val res = DurationCalculator.betweenTimes(
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(17, 30),
            breakMinutes = 30
        )
        assertFalse(res.crossedMidnight)
        assertEquals("8h", res.netDuration.formatCompact())
    }

    @Test
    fun dateDifferenceCountsBusinessDays() {
        // Mon 2026-01-05 to Mon 2026-01-12 = 7 days (5 business, 2 weekend)
        val diff = DateCalculator.difference(
            start = LocalDate.of(2026, 1, 5),
            end = LocalDate.of(2026, 1, 12)
        )
        assertEquals(7L, diff.totalDays)
        assertEquals(5L, diff.businessDays)
        assertEquals(2L, diff.weekendDays)
    }

    @Test
    fun ageCalculatorComputesExactAgeAndCountdown() {
        val age = AgeCalculator.calculate(
            birthDate = LocalDate.of(2000, 6, 15),
            asOf = LocalDate.of(2026, 6, 14)
        )
        assertEquals(25, age.years)
        assertEquals(11, age.months)
        assertEquals(1L, age.daysUntilNextBirthday)
        assertEquals("Gemini", age.zodiacSign)
    }

    @Test
    fun shiftPaySplitsRegularOvertimeAndDifferential() {
        val breakdown = ShiftPayCalculator.calculate(
            ShiftPayInput(
                clockIn = LocalTime.of(9, 0),
                clockOut = LocalTime.of(19, 30), // 10.5h gross
                unpaidBreakMinutes = 30,         // 10.0h net
                hourlyRate = 20.0,
                regularHoursThreshold = 8.0,
                overtimeMultiplier = 1.5,
                differentialPerHour = 2.0
            )
        )
        assertEquals(8.0, breakdown.regularHours, 0.0001)
        assertEquals(2.0, breakdown.overtimeHours, 0.0001)
        assertEquals(160.0, breakdown.regularPay, 0.0001)
        assertEquals(60.0, breakdown.overtimePay, 0.0001)
        assertEquals(20.0, breakdown.differentialPay, 0.0001)
        assertEquals(240.0, breakdown.totalGrossPay, 0.0001)
    }

    @Test
    fun holidayCalendarFindsIndianNationalAndFestivals() {
        val republicDay = HolidayCalendar.holidaysOn(LocalDate.of(2026, 1, 26), HolidayRegion.INDIA)
        assertEquals(1, republicDay.size)
        assertEquals("Republic Day", republicDay[0].name)
        assertEquals(HolidayType.NATIONAL, republicDay[0].type)

        val diwali2026 = HolidayCalendar.holidaysOn(LocalDate.of(2026, 11, 8), HolidayRegion.INDIA)
        assertEquals("Diwali (Deepavali)", diwali2026[0].name)

        val diwali2027 = HolidayCalendar.holidaysOn(LocalDate.of(2027, 10, 29), HolidayRegion.INDIA)
        assertEquals("Diwali (Deepavali)", diwali2027[0].name)
    }

    @Test
    fun holidayCalendarCountsWeekdayHolidaysInRange() {
        // Jan 25 to Jan 27, 2026 includes Republic Day (Mon Jan 26)
        val weekdayHols = HolidayCalendar.weekdayHolidayCountBetween(
            start = LocalDate.of(2026, 1, 25),
            end = LocalDate.of(2026, 1, 27),
            region = HolidayRegion.INDIA
        )
        assertEquals(1L, weekdayHols)
    }
}
