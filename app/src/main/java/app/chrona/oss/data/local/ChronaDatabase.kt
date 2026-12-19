package app.chrona.oss.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CalculationHistoryEntity::class,
        DurationCategoryEntity::class,
        DurationEntryEntity::class,
        SavedBirthdayEntity::class,
        WorkShiftEntity::class
    ],
    version = 2,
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

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE duration_entries ADD COLUMN startDateIso TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE duration_entries ADD COLUMN endDateIso TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): ChronaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChronaDatabase::class.java,
                    "chrona.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
