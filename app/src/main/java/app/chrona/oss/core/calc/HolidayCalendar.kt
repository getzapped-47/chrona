package app.chrona.oss.core.calc

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.ChronoUnit

enum class HolidayRegion(val label: String, val code: String) {
    INDIA("India", "IN"),
    USA("United States", "US"),
    UK("United Kingdom", "UK")
}

enum class HolidayType(val label: String) {
    NATIONAL("National"),
    FESTIVAL("Festival")
}

data class HolidayEvent(
    val date: LocalDate,
    val name: String,
    val type: HolidayType,
    val region: HolidayRegion,
    val note: String = ""
)

/**
 * 100% offline calendar of National Holidays & Major Festivals (India, US, UK).
 * Contains verified 2026 & 2027 movable festival dates plus fixed annual holidays for any year.
 */
object HolidayCalendar {

    fun forYear(year: Int, region: HolidayRegion): List<HolidayEvent> {
        val events = mutableListOf<HolidayEvent>()
        when (region) {
            HolidayRegion.INDIA -> {
                // Fixed annual holidays (every year)
                events += HolidayEvent(LocalDate.of(year, Month.JANUARY, 1), "New Year's Day", HolidayType.FESTIVAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.JANUARY, 14), "Makar Sankranti / Pongal", HolidayType.FESTIVAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.JANUARY, 26), "Republic Day", HolidayType.NATIONAL, region, "National Gazetted Holiday")
                events += HolidayEvent(LocalDate.of(year, Month.APRIL, 14), "Ambedkar Jayanti / Baisakhi", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.MAY, 1), "Labour Day", HolidayType.NATIONAL, region, "Observed in several states")
                events += HolidayEvent(LocalDate.of(year, Month.AUGUST, 15), "Independence Day", HolidayType.NATIONAL, region, "National Gazetted Holiday")
                events += HolidayEvent(LocalDate.of(year, Month.OCTOBER, 2), "Gandhi Jayanti", HolidayType.NATIONAL, region, "National Gazetted Holiday")
                events += HolidayEvent(LocalDate.of(year, Month.DECEMBER, 25), "Christmas Day", HolidayType.FESTIVAL, region)

                if (year == 2026) {
                    events += HolidayEvent(LocalDate.of(2026, 2, 15), "Maha Shivaratri", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 3, 3), "Holi", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 3, 21), "Eid-ul-Fitr", HolidayType.FESTIVAL, region, "Subject to moon sighting")
                    events += HolidayEvent(LocalDate.of(2026, 3, 27), "Ram Navami", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 4, 3), "Good Friday", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 5, 27), "Eid-ul-Zuha (Bakrid)", HolidayType.FESTIVAL, region, "Subject to moon sighting")
                    events += HolidayEvent(LocalDate.of(2026, 8, 28), "Raksha Bandhan", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 9, 4), "Janmashtami", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 9, 14), "Ganesh Chaturthi", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 10, 20), "Dussehra (Vijayadashami)", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 11, 8), "Diwali (Deepavali)", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 11, 24), "Guru Nanak Jayanti", HolidayType.FESTIVAL, region)
                } else if (year == 2027) {
                    events += HolidayEvent(LocalDate.of(2027, 3, 6), "Maha Shivaratri", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 3, 10), "Eid-ul-Fitr", HolidayType.FESTIVAL, region, "Subject to moon sighting")
                    events += HolidayEvent(LocalDate.of(2027, 3, 23), "Holi", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 3, 26), "Good Friday", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 4, 15), "Ram Navami", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 5, 17), "Eid-ul-Zuha (Bakrid)", HolidayType.FESTIVAL, region, "Subject to moon sighting")
                    events += HolidayEvent(LocalDate.of(2027, 8, 17), "Raksha Bandhan", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 8, 25), "Janmashtami", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 9, 4), "Ganesh Chaturthi", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 10, 9), "Dussehra (Vijayadashami)", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 10, 29), "Diwali (Deepavali)", HolidayType.FESTIVAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 11, 14), "Guru Nanak Jayanti", HolidayType.FESTIVAL, region)
                }
            }

            HolidayRegion.USA -> {
                events += HolidayEvent(LocalDate.of(year, Month.JANUARY, 1), "New Year's Day", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.JUNE, 19), "Juneteenth", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.JULY, 4), "Independence Day", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.OCTOBER, 31), "Halloween", HolidayType.FESTIVAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.NOVEMBER, 11), "Veterans Day", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.DECEMBER, 25), "Christmas Day", HolidayType.NATIONAL, region)

                if (year == 2026) {
                    events += HolidayEvent(LocalDate.of(2026, 1, 19), "MLK Jr. Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 2, 16), "Presidents' Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 5, 25), "Memorial Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 9, 7), "Labor Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 10, 12), "Columbus Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 11, 26), "Thanksgiving Day", HolidayType.NATIONAL, region)
                } else if (year == 2027) {
                    events += HolidayEvent(LocalDate.of(2027, 1, 18), "MLK Jr. Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 2, 15), "Presidents' Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 5, 31), "Memorial Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 9, 6), "Labor Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 10, 11), "Columbus Day", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 11, 25), "Thanksgiving Day", HolidayType.NATIONAL, region)
                }
            }

            HolidayRegion.UK -> {
                events += HolidayEvent(LocalDate.of(year, Month.JANUARY, 1), "New Year's Day", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.DECEMBER, 25), "Christmas Day", HolidayType.NATIONAL, region)
                events += HolidayEvent(LocalDate.of(year, Month.DECEMBER, 26), "Boxing Day", HolidayType.NATIONAL, region)

                if (year == 2026) {
                    events += HolidayEvent(LocalDate.of(2026, 4, 3), "Good Friday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 4, 6), "Easter Monday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 5, 4), "Early May Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 5, 25), "Spring Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 8, 31), "Summer Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2026, 11, 5), "Bonfire Night", HolidayType.FESTIVAL, region)
                } else if (year == 2027) {
                    events += HolidayEvent(LocalDate.of(2027, 3, 26), "Good Friday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 3, 29), "Easter Monday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 5, 3), "Early May Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 5, 31), "Spring Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 8, 30), "Summer Bank Holiday", HolidayType.NATIONAL, region)
                    events += HolidayEvent(LocalDate.of(2027, 11, 5), "Bonfire Night", HolidayType.FESTIVAL, region)
                }
            }
        }
        return events.sortedBy { it.date }
    }

    fun holidaysOn(date: LocalDate, region: HolidayRegion): List<HolidayEvent> =
        forYear(date.year, region).filter { it.date == date }

    fun holidaysBetween(start: LocalDate, end: LocalDate, region: HolidayRegion): List<HolidayEvent> {
        val from = if (end.isBefore(start)) end else start
        val to = if (end.isBefore(start)) start else end
        val result = mutableListOf<HolidayEvent>()
        for (y in from.year..to.year) {
            result += forYear(y, region).filter { !it.date.isBefore(from) && !it.date.isAfter(to) }
        }
        return result.sortedBy { it.date }
    }

    fun weekdayHolidayCountBetween(start: LocalDate, end: LocalDate, region: HolidayRegion): Long {
        val from = if (end.isBefore(start)) end else start
        val to = if (end.isBefore(start)) start else end
        return holidaysBetween(from, to, region)
            .filter { it.date.isBefore(to) } // Match half-open range from..to exclusive
            .map { it.date }
            .distinct()
            .count { it.dayOfWeek != DayOfWeek.SATURDAY && it.dayOfWeek != DayOfWeek.SUNDAY }
            .toLong()
    }

    fun upcomingFrom(
        from: LocalDate,
        region: HolidayRegion,
        typeFilter: HolidayType? = null,
        limit: Int = 12
    ): List<Pair<HolidayEvent, Long>> {
        val pool = forYear(from.year, region) + forYear(from.year + 1, region)
        return pool
            .filter { !it.date.isBefore(from) }
            .filter { typeFilter == null || it.type == typeFilter }
            .sortedBy { it.date }
            .take(limit)
            .map { it to ChronoUnit.DAYS.between(from, it.date) }
    }
}
