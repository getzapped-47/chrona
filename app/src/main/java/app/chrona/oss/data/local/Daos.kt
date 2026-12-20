package app.chrona.oss.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY isPinned DESC, createdAt DESC")
    fun observeAll(): Flow<List<CalculationHistoryEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY isPinned DESC, createdAt DESC")
    suspend fun getAll(): List<CalculationHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CalculationHistoryEntity): Long

    @Query("UPDATE calculation_history SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Delete
    suspend fun delete(entity: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE isPinned = 0")
    suspend fun clearUnpinned()

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

@Dao
interface DurationCategoryDao {
    @Query("SELECT * FROM duration_categories ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<DurationCategoryEntity>>

    @Query("SELECT * FROM duration_categories ORDER BY createdAt ASC")
    suspend fun getAll(): List<DurationCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DurationCategoryEntity): Long

    @Update
    suspend fun update(entity: DurationCategoryEntity)

    @Delete
    suspend fun delete(entity: DurationCategoryEntity)

    @Query("SELECT COUNT(*) FROM duration_categories")
    suspend fun count(): Int
}

@Dao
interface DurationEntryDao {
    @Query("SELECT * FROM duration_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DurationEntryEntity>>

    @Query("SELECT * FROM duration_entries ORDER BY createdAt DESC")
    suspend fun getAll(): List<DurationEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DurationEntryEntity): Long

    @Update
    suspend fun update(entity: DurationEntryEntity)

    @Delete
    suspend fun delete(entity: DurationEntryEntity)

    @Query("DELETE FROM duration_entries")
    suspend fun clearAll()
}

@Dao
interface SavedBirthdayDao {
    @Query("SELECT * FROM saved_birthdays ORDER BY name ASC")
    fun observeAll(): Flow<List<SavedBirthdayEntity>>

    @Query("SELECT * FROM saved_birthdays ORDER BY name ASC")
    suspend fun getAll(): List<SavedBirthdayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedBirthdayEntity): Long

    @Delete
    suspend fun delete(entity: SavedBirthdayEntity)

    @Query("DELETE FROM saved_birthdays")
    suspend fun clearAll()
}

@Dao
interface WorkShiftDao {
    @Query("SELECT * FROM work_shifts ORDER BY shiftDateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<WorkShiftEntity>>

    @Query("SELECT * FROM work_shifts ORDER BY shiftDateIso DESC, createdAt DESC")
    suspend fun getAll(): List<WorkShiftEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WorkShiftEntity): Long

    @Delete
    suspend fun delete(entity: WorkShiftEntity)

    @Query("DELETE FROM work_shifts")
    suspend fun clearAll()
}
