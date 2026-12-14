package com.example.data

import android.content.Context
import com.example.data.local.GoalDao
import com.example.data.local.GoalEntity
import com.example.data.local.HabitCompletionDao
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class StrideRepository(
  private val appContext: Context,
  private val goalDao: GoalDao,
  private val habitDao: HabitDao,
  private val completionDao: HabitCompletionDao,
) {
  val allGoals: Flow<List<GoalEntity>> = goalDao.observeAllGoals()
  val allHabits: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
  val allCompletions: Flow<List<HabitCompletionEntity>> = completionDao.observeAllCompletions()

  suspend fun saveHabit(habit: HabitEntity): Long {
    val savedId =
      if (habit.id == 0L) {
        habitDao.insertHabit(habit)
      } else {
        habitDao.updateHabit(habit)
        habit.id
      }
    val persisted = habit.copy(id = savedId)
    ReminderScheduler.scheduleHabitReminder(appContext, persisted)
    return savedId
  }

  suspend fun deleteHabit(habitId: Long) {
    ReminderScheduler.cancelHabitReminder(appContext, habitId)
    habitDao.deleteHabitById(habitId)
  }

  suspend fun toggleHabitCompletion(habitId: Long, epochDay: Long) {
    val alreadyDone = completionDao.isHabitCompletedOnDay(habitId, epochDay)
    if (alreadyDone) {
      completionDao.deleteCompletion(habitId, epochDay)
    } else {
      completionDao.insertCompletion(
        HabitCompletionEntity(habitId = habitId, completedEpochDay = epochDay)
      )
    }
  }

  suspend fun saveGoal(goal: GoalEntity): Long {
    val savedId =
      if (goal.id == 0L) {
        goalDao.insertGoal(goal)
      } else {
        goalDao.updateGoal(goal)
        goal.id
      }
    val persisted = goal.copy(id = savedId)
    ReminderScheduler.scheduleGoalReminder(appContext, persisted)
    return savedId
  }

  suspend fun toggleGoalCompleted(goal: GoalEntity) {
    val nextCompleted = !goal.isCompleted
    val updated =
      goal.copy(
        isCompleted = nextCompleted,
        currentSteps = if (nextCompleted) goal.targetSteps else goal.currentSteps.coerceAtMost(goal.targetSteps),
      )
    goalDao.updateGoal(updated)
    ReminderScheduler.scheduleGoalReminder(appContext, updated)
  }

  suspend fun updateGoalProgress(goal: GoalEntity, nextSteps: Int) {
    val clamped = nextSteps.coerceIn(0, goal.targetSteps)
    val completed = clamped >= goal.targetSteps
    val updated = goal.copy(currentSteps = clamped, isCompleted = completed)
    goalDao.updateGoal(updated)
    ReminderScheduler.scheduleGoalReminder(appContext, updated)
  }

  suspend fun deleteGoal(goalId: Long) {
    ReminderScheduler.cancelGoalReminder(appContext, goalId)
    goalDao.deleteGoalById(goalId)
  }

  suspend fun clearAllData() {
    val habits = habitDao.getAllHabitsOnce()
    val goals = goalDao.getAllGoalsOnce()
    habits.forEach { ReminderScheduler.cancelHabitReminder(appContext, it.id) }
    goals.forEach { ReminderScheduler.cancelGoalReminder(appContext, it.id) }
    completionDao.deleteAllCompletions()
    habitDao.deleteAllHabits()
    goalDao.deleteAllGoals()
  }
}
