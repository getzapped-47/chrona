package app.chrona.oss.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val resultFormatted: String,
    val resultMillis: Long,
    val isScalar: Boolean = false,
    val scalarValue: Double = 0.0,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "duration_categories")
data class DurationCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "duration_entries",
    foreignKeys = [
        ForeignKey(
            entity = DurationCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class DurationEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryId: Long? = null,
    val startDateIso: String = "", // YYYY-MM-DD (empty falls back to createdAt date)
    val startHour: Int,
    val startMinute: Int,
    val endDateIso: String = "",   // YYYY-MM-DD
    val endHour: Int,
    val endMinute: Int,
    val breakMinutes: Int = 0,
    val netMillis: Long,
    val crossedMidnight: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_birthdays")
data class SavedBirthdayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val birthDateIso: String, // YYYY-MM-DD
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "work_shifts")
data class WorkShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val shiftDateIso: String, // YYYY-MM-DD
    val clockInHour: Int,
    val clockInMinute: Int,
    val clockOutHour: Int,
    val clockOutMinute: Int,
    val breakMinutes: Int,
    val hourlyRate: Double,
    val regularThreshold: Double,
    val overtimeMultiplier: Double,
    val differentialPerHour: Double,
    val regularHours: Double,
    val overtimeHours: Double,
    val totalGrossPay: Double,
    val currencySymbol: String,
    val createdAt: Long = System.currentTimeMillis()
)
