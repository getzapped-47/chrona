package app.chrona.oss.data.repository

import app.chrona.oss.data.local.CalculationHistoryEntity
import app.chrona.oss.data.local.ChronaDatabase
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.data.local.WorkShiftEntity
import app.chrona.oss.data.storage.ChronaBackupSnapshot
import kotlinx.coroutines.flow.Flow

class ChronaRepository(private val db: ChronaDatabase) {

    val history: Flow<List<CalculationHistoryEntity>> = db.historyDao().observeAll()
    val categories: Flow<List<DurationCategoryEntity>> = db.categoryDao().observeAll()
    val durationEntries: Flow<List<DurationEntryEntity>> = db.durationEntryDao().observeAll()
    val birthdays: Flow<List<SavedBirthdayEntity>> = db.birthdayDao().observeAll()
    val shifts: Flow<List<WorkShiftEntity>> = db.workShiftDao().observeAll()

    suspend fun ensureDefaultCategories() {
        if (db.categoryDao().count() == 0) {
            val defaults = listOf(
                DurationCategoryEntity(name = "Work", colorHex = 0xFF2451E6),
                DurationCategoryEntity(name = "Focus", colorHex = 0xFF5F45C2),
                DurationCategoryEntity(name = "Rest", colorHex = 0xFF16794B),
                DurationCategoryEntity(name = "Travel", colorHex = 0xFFB46900)
            )
            defaults.forEach { db.categoryDao().insert(it) }
        }
    }

    suspend fun saveCalculation(entity: CalculationHistoryEntity) = db.historyDao().insert(entity)
    suspend fun togglePin(id: Long, pinned: Boolean) = db.historyDao().setPinned(id, pinned)
    suspend fun deleteHistory(entity: CalculationHistoryEntity) = db.historyDao().delete(entity)
    suspend fun clearUnpinnedHistory() = db.historyDao().clearUnpinned()

    suspend fun addCategory(name: String, colorHex: Long) =
        db.categoryDao().insert(DurationCategoryEntity(name = name.trim(), colorHex = colorHex))

    suspend fun deleteCategory(entity: DurationCategoryEntity) = db.categoryDao().delete(entity)

    suspend fun saveDurationEntry(entity: DurationEntryEntity) = db.durationEntryDao().insert(entity)
    suspend fun updateDurationEntry(entity: DurationEntryEntity) = db.durationEntryDao().update(entity)
    suspend fun deleteDurationEntry(entity: DurationEntryEntity) = db.durationEntryDao().delete(entity)
    suspend fun clearAllDurationEntries() = db.durationEntryDao().clearAll()

    suspend fun saveBirthday(entity: SavedBirthdayEntity) = db.birthdayDao().insert(entity)
    suspend fun deleteBirthday(entity: SavedBirthdayEntity) = db.birthdayDao().delete(entity)

    suspend fun saveShift(entity: WorkShiftEntity) = db.workShiftDao().insert(entity)
    suspend fun deleteShift(entity: WorkShiftEntity) = db.workShiftDao().delete(entity)

    suspend fun clearAllData() {
        db.historyDao().clearAll()
        db.durationEntryDao().clearAll()
        db.birthdayDao().clearAll()
        db.workShiftDao().clearAll()
    }

    suspend fun buildSnapshot(): ChronaBackupSnapshot = ChronaBackupSnapshot(
        schemaVersion = 1,
        exportedAt = System.currentTimeMillis(),
        history = db.historyDao().getAll(),
        categories = db.categoryDao().getAll(),
        durations = db.durationEntryDao().getAll(),
        birthdays = db.birthdayDao().getAll(),
        shifts = db.workShiftDao().getAll()
    )

    /**
     * Merges records from the permanent on-device JSON file into Room without duplicating
     * entries that already exist (matched by natural key + createdAt timestamp).
     */
    suspend fun mergeSnapshot(snapshot: ChronaBackupSnapshot): Int {
        var added = 0

        val existingCatMap = db.categoryDao().getAll().associateBy { it.name.lowercase() }.toMutableMap()
        val oldToNewCatId = mutableMapOf<Long, Long>()
        snapshot.categories.forEach { cat ->
            val match = existingCatMap[cat.name.lowercase()]
            if (match != null) {
                oldToNewCatId[cat.id] = match.id
            } else {
                val newId = db.categoryDao().insert(cat.copy(id = 0))
                oldToNewCatId[cat.id] = newId
                existingCatMap[cat.name.lowercase()] = cat.copy(id = newId)
                added++
            }
        }

        val existingHistoryKeys = db.historyDao().getAll().map { "${it.expression}|${it.createdAt}" }.toSet()
        snapshot.history.forEach { h ->
            if ("${h.expression}|${h.createdAt}" !in existingHistoryKeys) {
                db.historyDao().insert(h.copy(id = 0))
                added++
            }
        }

        val existingDurationKeys = db.durationEntryDao().getAll()
            .map { "${it.startDateIso}|${it.startHour}:${it.startMinute}|${it.endDateIso}|${it.endHour}:${it.endMinute}|${it.createdAt}" }
            .toSet()
        snapshot.durations.forEach { d ->
            val key = "${d.startDateIso}|${d.startHour}:${d.startMinute}|${d.endDateIso}|${d.endHour}:${d.endMinute}|${d.createdAt}"
            if (key !in existingDurationKeys) {
                val mappedCat = d.categoryId?.let { oldToNewCatId[it] }
                db.durationEntryDao().insert(d.copy(id = 0, categoryId = mappedCat))
                added++
            }
        }

        val existingBirthdayKeys = db.birthdayDao().getAll()
            .map { "${it.name.lowercase()}|${it.birthDateIso}" }
            .toSet()
        snapshot.birthdays.forEach { b ->
            if ("${b.name.lowercase()}|${b.birthDateIso}" !in existingBirthdayKeys) {
                db.birthdayDao().insert(b.copy(id = 0))
                added++
            }
        }

        val existingShiftKeys = db.workShiftDao().getAll()
            .map { "${it.shiftDateIso}|${it.label}|${it.clockInHour}:${it.clockInMinute}|${it.createdAt}" }
            .toSet()
        snapshot.shifts.forEach { s ->
            val key = "${s.shiftDateIso}|${s.label}|${s.clockInHour}:${s.clockInMinute}|${s.createdAt}"
            if (key !in existingShiftKeys) {
                db.workShiftDao().insert(s.copy(id = 0))
                added++
            }
        }

        return added
    }
}
