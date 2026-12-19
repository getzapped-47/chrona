package app.chrona.oss.core.calc

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.Period
import java.time.temporal.ChronoUnit

data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val birthWeekday: DayOfWeek,
    val nextBirthdayDate: LocalDate,
    val daysUntilNextBirthday: Long,
    val nextBirthdayWeekday: DayOfWeek,
    val isBirthdayToday: Boolean,
    val zodiacSign: String
)

object AgeCalculator {

    fun calculate(birthDate: LocalDate, asOf: LocalDate = LocalDate.now()): AgeResult {
        val safeBirth = if (birthDate.isAfter(asOf)) asOf else birthDate
        val period = Period.between(safeBirth, asOf)
        val totalDays = ChronoUnit.DAYS.between(safeBirth, asOf)
        val totalMonths = ChronoUnit.MONTHS.between(safeBirth, asOf)

        val isToday = safeBirth.month == asOf.month && safeBirth.dayOfMonth == asOf.dayOfMonth
        var nextBirthday = safeBirth.withYear(asOf.year)
        if (nextBirthday.isBefore(asOf)) {
            nextBirthday = resolveBirthdayForYear(safeBirth, asOf.year + 1)
        } else if (safeBirth.month == Month.FEBRUARY && safeBirth.dayOfMonth == 29) {
            nextBirthday = resolveBirthdayForYear(safeBirth, nextBirthday.year)
        }

        return AgeResult(
            years = period.years,
            months = period.months,
            days = period.days,
            totalMonths = totalMonths,
            totalWeeks = totalDays / 7L,
            totalDays = totalDays,
            totalHours = totalDays * 24L,
            birthWeekday = safeBirth.dayOfWeek,
            nextBirthdayDate = nextBirthday,
            daysUntilNextBirthday = ChronoUnit.DAYS.between(asOf, nextBirthday),
            nextBirthdayWeekday = nextBirthday.dayOfWeek,
            isBirthdayToday = isToday,
            zodiacSign = zodiacFor(safeBirth.monthValue, safeBirth.dayOfMonth)
        )
    }

    private fun resolveBirthdayForYear(birthDate: LocalDate, year: Int): LocalDate {
        return if (birthDate.month == Month.FEBRUARY && birthDate.dayOfMonth == 29 && !LocalDate.of(year, 1, 1).isLeapYear) {
            LocalDate.of(year, Month.FEBRUARY, 28)
        } else {
            birthDate.withYear(year)
        }
    }

    fun zodiacFor(month: Int, day: Int): String = when (month) {
        1 -> if (day <= 19) "Capricorn" else "Aquarius"
        2 -> if (day <= 18) "Aquarius" else "Pisces"
        3 -> if (day <= 20) "Pisces" else "Aries"
        4 -> if (day <= 19) "Aries" else "Taurus"
        5 -> if (day <= 20) "Taurus" else "Gemini"
        6 -> if (day <= 20) "Gemini" else "Cancer"
        7 -> if (day <= 22) "Cancer" else "Leo"
        8 -> if (day <= 22) "Leo" else "Virgo"
        9 -> if (day <= 22) "Virgo" else "Libra"
        10 -> if (day <= 22) "Libra" else "Scorpio"
        11 -> if (day <= 21) "Scorpio" else "Sagittarius"
        12 -> if (day <= 21) "Sagittarius" else "Capricorn"
        else -> ""
    }
}
