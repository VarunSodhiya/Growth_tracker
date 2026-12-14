package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.StreakCalculator
import com.example.data.local.StrideDatabase
import com.example.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    val appContext = context.applicationContext

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val db = StrideDatabase.getInstance(appContext)
        when (intent.action) {
          ReminderScheduler.ACTION_HABIT_REMINDER -> {
            val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
            if (habitId > 0L) {
              val habit = db.habitDao().getHabitById(habitId)
              if (habit != null && habit.reminderEnabled) {
                val today = DateUtils.todayEpochDay()
                val alreadyDone = db.habitCompletionDao().isHabitCompletedOnDay(habitId, today)
                if (!alreadyDone) {
                  val completions =
                    db.habitCompletionDao()
                      .observeAllCompletions()
                      .first()
                      .filter { it.habitId == habitId }
                      .map { it.completedEpochDay }
                      .toSet()
                  val streak = StreakCalculator.calculateCurrentStreak(completions, today)
                  NotificationHelper.showHabitReminder(appContext, habit.id, habit.title, streak)
                }
                // Reschedule for tomorrow
                ReminderScheduler.scheduleHabitReminder(appContext, habit)
              }
            }
          }
          ReminderScheduler.ACTION_GOAL_REMINDER -> {
            val goalId = intent.getLongExtra(ReminderScheduler.EXTRA_GOAL_ID, -1L)
            if (goalId > 0L) {
              val goal = db.goalDao().getGoalById(goalId)
              if (goal != null && goal.reminderEnabled && !goal.isCompleted) {
                val today = DateUtils.todayEpochDay()
                val remaining = goal.deadlineEpochDay - today
                NotificationHelper.showGoalDeadlineReminder(
                  appContext,
                  goal.id,
                  goal.title,
                  remaining,
                )
                ReminderScheduler.scheduleGoalReminder(appContext, goal)
              }
            }
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
