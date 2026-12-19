package app.chrona.oss.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CalculationHistoryEntity::class,
        DurationCategoryEntity::class,
        DurationEntryEntity::class,
        SavedBirthdayEntity::class,
        WorkShiftEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChronaDatabase : RoomDatabase() {
    abstract fun historyDao(): CalculationHistoryDao
    abstract fun categoryDao(): DurationCategoryDao
    abstract fun durationEntryDao(): DurationEntryDao
    abstract fun birthdayDao(): SavedBirthdayDao
    abstract fun workShiftDao(): WorkShiftDao

    companion object {
        @Volatile
        private var INSTANCE: ChronaDatabase? = null

        fun getInstance(context: Context): ChronaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChronaDatabase::class.java,
                    "chrona.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
