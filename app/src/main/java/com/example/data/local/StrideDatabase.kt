package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [GoalEntity::class, HabitEntity::class, HabitCompletionEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class StrideDatabase : RoomDatabase() {
  abstract fun goalDao(): GoalDao

  abstract fun habitDao(): HabitDao

  abstract fun habitCompletionDao(): HabitCompletionDao

  companion object {
    @Volatile private var INSTANCE: StrideDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE goals ADD COLUMN isLongTerm INTEGER NOT NULL DEFAULT 0")
        }
      }

    fun getInstance(context: Context): StrideDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                StrideDatabase::class.java,
                "stride_offline.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
