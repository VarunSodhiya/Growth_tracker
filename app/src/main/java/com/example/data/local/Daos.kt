package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
  @Query("SELECT * FROM goals ORDER BY isCompleted ASC, deadlineEpochDay ASC, createdAtMillis DESC")
  fun observeAllGoals(): Flow<List<GoalEntity>>

  @Query("SELECT * FROM goals")
  suspend fun getAllGoalsOnce(): List<GoalEntity>

  @Query("SELECT * FROM goals WHERE id = :id")
  suspend fun getGoalById(id: Long): GoalEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGoal(goal: GoalEntity): Long

  @Update
  suspend fun updateGoal(goal: GoalEntity)

  @Query("DELETE FROM goals WHERE id = :id")
  suspend fun deleteGoalById(id: Long)

  @Query("DELETE FROM goals")
  suspend fun deleteAllGoals()
}

@Dao
interface HabitDao {
  @Query("SELECT * FROM habits ORDER BY id ASC")
  fun observeAllHabits(): Flow<List<HabitEntity>>

  @Query("SELECT * FROM habits")
  suspend fun getAllHabitsOnce(): List<HabitEntity>

  @Query("SELECT * FROM habits WHERE id = :id")
  suspend fun getHabitById(id: Long): HabitEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHabit(habit: HabitEntity): Long

  @Update
  suspend fun updateHabit(habit: HabitEntity)

  @Query("DELETE FROM habits WHERE id = :id")
  suspend fun deleteHabitById(id: Long)

  @Query("DELETE FROM habits")
  suspend fun deleteAllHabits()
}

@Dao
interface HabitCompletionDao {
  @Query("SELECT * FROM habit_completions ORDER BY completedEpochDay ASC")
  fun observeAllCompletions(): Flow<List<HabitCompletionEntity>>

  @Query(
    "SELECT EXISTS(SELECT 1 FROM habit_completions WHERE habitId = :habitId AND completedEpochDay = :epochDay)"
  )
  suspend fun isHabitCompletedOnDay(habitId: Long, epochDay: Long): Boolean

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertCompletion(completion: HabitCompletionEntity): Long

  @Query(
    "DELETE FROM habit_completions WHERE habitId = :habitId AND completedEpochDay = :epochDay"
  )
  suspend fun deleteCompletion(habitId: Long, epochDay: Long)

  @Query("DELETE FROM habit_completions")
  suspend fun deleteAllCompletions()
}
