package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val description: String = "",
  val category: String = "Personal",
  val deadlineEpochDay: Long,
  val targetSteps: Int = 100,
  val currentSteps: Int = 0,
  val isCompleted: Boolean = false,
  val isLongTerm: Boolean = false,
  val reminderEnabled: Boolean = true,
  val reminderDaysBefore: Int = 1,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "habits")
data class HabitEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val category: String = "Daily",
  val colorIndex: Int = 0,
  val reminderEnabled: Boolean = false,
  val reminderHour: Int = 9,
  val reminderMinute: Int = 0,
  val createdEpochDay: Long,
)

@Entity(
  tableName = "habit_completions",
  foreignKeys =
    [
      ForeignKey(
        entity = HabitEntity::class,
        parentColumns = ["id"],
        childColumns = ["habitId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["habitId", "completedEpochDay"], unique = true)],
)
data class HabitCompletionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val habitId: Long,
  val completedEpochDay: Long,
)
