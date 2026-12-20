package app.chrona.oss.data.storage

import app.chrona.oss.data.local.CalculationHistoryEntity
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.data.local.WorkShiftEntity
import org.json.JSONArray
import org.json.JSONObject

data class ChronaBackupSnapshot(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val history: List<CalculationHistoryEntity> = emptyList(),
    val categories: List<DurationCategoryEntity> = emptyList(),
    val durations: List<DurationEntryEntity> = emptyList(),
    val birthdays: List<SavedBirthdayEntity> = emptyList(),
    val shifts: List<WorkShiftEntity> = emptyList()
) {
    val totalRecords: Int
        get() = history.size + durations.size + birthdays.size + shifts.size
}

/**
 * Dependency-free JSON codec using org.json (built into Android SDK).
 * Produces clean, human-readable chrona_data.json files inside Documents/Chrona/.
 */
object ChronaBackupCodec {

    fun encode(snapshot: ChronaBackupSnapshot): String {
        val root = JSONObject()
        root.put("app", "Chrona")
        root.put("schemaVersion", snapshot.schemaVersion)
        root.put("exportedAt", snapshot.exportedAt)

        root.put("history", JSONArray().apply {
            snapshot.history.forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("expression", h.expression)
                    put("resultFormatted", h.resultFormatted)
                    put("resultMillis", h.resultMillis)
                    put("isScalar", h.isScalar)
                    put("scalarValue", h.scalarValue)
                    put("isPinned", h.isPinned)
                    put("createdAt", h.createdAt)
                })
            }
        })

        root.put("categories", JSONArray().apply {
            snapshot.categories.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("colorHex", c.colorHex)
                    put("createdAt", c.createdAt)
                })
            }
        })

        root.put("durations", JSONArray().apply {
            snapshot.durations.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("categoryId", d.categoryId ?: JSONObject.NULL)
                    put("startDateIso", d.startDateIso)
                    put("startHour", d.startHour)
                    put("startMinute", d.startMinute)
                    put("endDateIso", d.endDateIso)
                    put("endHour", d.endHour)
                    put("endMinute", d.endMinute)
                    put("breakMinutes", d.breakMinutes)
                    put("netMillis", d.netMillis)
                    put("crossedMidnight", d.crossedMidnight)
                    put("createdAt", d.createdAt)
                })
            }
        })

        root.put("birthdays", JSONArray().apply {
            snapshot.birthdays.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("birthDateIso", b.birthDateIso)
                    put("note", b.note)
                    put("createdAt", b.createdAt)
                })
            }
        })

        root.put("shifts", JSONArray().apply {
            snapshot.shifts.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("label", s.label)
                    put("shiftDateIso", s.shiftDateIso)
                    put("clockInHour", s.clockInHour)
                    put("clockInMinute", s.clockInMinute)
                    put("clockOutHour", s.clockOutHour)
                    put("clockOutMinute", s.clockOutMinute)
                    put("breakMinutes", s.breakMinutes)
                    put("hourlyRate", s.hourlyRate)
                    put("regularThreshold", s.regularThreshold)
                    put("overtimeMultiplier", s.overtimeMultiplier)
                    put("differentialPerHour", s.differentialPerHour)
                    put("regularHours", s.regularHours)
                    put("overtimeHours", s.overtimeHours)
                    put("totalGrossPay", s.totalGrossPay)
                    put("currencySymbol", s.currencySymbol)
                    put("createdAt", s.createdAt)
                })
            }
        })

        return root.toString(2)
    }

    fun decode(json: String): ChronaBackupSnapshot {
        val root = JSONObject(json)
        val history = mutableListOf<CalculationHistoryEntity>()
        root.optJSONArray("history")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                history += CalculationHistoryEntity(
                    id = o.optLong("id", 0L),
                    expression = o.optString("expression", ""),
                    resultFormatted = o.optString("resultFormatted", ""),
                    resultMillis = o.optLong("resultMillis", 0L),
                    isScalar = o.optBoolean("isScalar", false),
                    scalarValue = o.optDouble("scalarValue", 0.0),
                    isPinned = o.optBoolean("isPinned", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val categories = mutableListOf<DurationCategoryEntity>()
        root.optJSONArray("categories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                categories += DurationCategoryEntity(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", "General"),
                    colorHex = o.optLong("colorHex", 0xFF3E8BFFL),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val durations = mutableListOf<DurationEntryEntity>()
        root.optJSONArray("durations")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val catId = if (o.isNull("categoryId")) null else o.optLong("categoryId")
                durations += DurationEntryEntity(
                    id = o.optLong("id", 0L),
                    title = o.optString("title", ""),
                    categoryId = catId,
                    startDateIso = o.optString("startDateIso", ""),
                    startHour = o.optInt("startHour", 0),
                    startMinute = o.optInt("startMinute", 0),
                    endDateIso = o.optString("endDateIso", ""),
                    endHour = o.optInt("endHour", 0),
                    endMinute = o.optInt("endMinute", 0),
                    breakMinutes = o.optInt("breakMinutes", 0),
                    netMillis = o.optLong("netMillis", 0L),
                    crossedMidnight = o.optBoolean("crossedMidnight", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val birthdays = mutableListOf<SavedBirthdayEntity>()
        root.optJSONArray("birthdays")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                birthdays += SavedBirthdayEntity(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", ""),
                    birthDateIso = o.optString("birthDateIso", ""),
                    note = o.optString("note", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val shifts = mutableListOf<WorkShiftEntity>()
        root.optJSONArray("shifts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                shifts += WorkShiftEntity(
                    id = o.optLong("id", 0L),
                    label = o.optString("label", "Shift"),
                    shiftDateIso = o.optString("shiftDateIso", ""),
                    clockInHour = o.optInt("clockInHour", 9),
                    clockInMinute = o.optInt("clockInMinute", 0),
                    clockOutHour = o.optInt("clockOutHour", 17),
                    clockOutMinute = o.optInt("clockOutMinute", 0),
                    breakMinutes = o.optInt("breakMinutes", 0),
                    hourlyRate = o.optDouble("hourlyRate", 0.0),
                    regularThreshold = o.optDouble("regularThreshold", 8.0),
                    overtimeMultiplier = o.optDouble("overtimeMultiplier", 1.5),
                    differentialPerHour = o.optDouble("differentialPerHour", 0.0),
                    regularHours = o.optDouble("regularHours", 0.0),
                    overtimeHours = o.optDouble("overtimeHours", 0.0),
                    totalGrossPay = o.optDouble("totalGrossPay", 0.0),
                    currencySymbol = o.optString("currencySymbol", "$"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        return ChronaBackupSnapshot(
            schemaVersion = root.optInt("schemaVersion", 1),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            history = history,
            categories = categories,
            durations = durations,
            birthdays = birthdays,
            shifts = shifts
        )
    }
}
