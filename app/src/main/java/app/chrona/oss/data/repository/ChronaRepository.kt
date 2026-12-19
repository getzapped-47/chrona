package app.chrona.oss.data.repository

import app.chrona.oss.data.local.CalculationHistoryEntity
import app.chrona.oss.data.local.ChronaDatabase
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.data.local.WorkShiftEntity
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
}
