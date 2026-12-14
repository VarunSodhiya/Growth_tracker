package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.util.DateUtils

object ReminderScheduler {
  const val ACTION_HABIT_REMINDER = "com.example.action.HABIT_REMINDER"
  const val ACTION_GOAL_REMINDER = "com.example.action.GOAL_REMINDER"
  const val EXTRA_HABIT_ID = "extra_habit_id"
  const val EXTRA_GOAL_ID = "extra_goal_id"

  private fun habitPendingIntent(context: Context, habitId: Long): PendingIntent {
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_HABIT_REMINDER
        putExtra(EXTRA_HABIT_ID, habitId)
      }
    return PendingIntent.getBroadcast(
      context,
      (100_000L + habitId).toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun goalPendingIntent(context: Context, goalId: Long): PendingIntent {
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_GOAL_REMINDER
        putExtra(EXTRA_GOAL_ID, goalId)
      }
    return PendingIntent.getBroadcast(
      context,
      (200_000L + goalId).toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  fun scheduleHabitReminder(context: Context, habit: HabitEntity) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = habitPendingIntent(context, habit.id)
    if (!habit.reminderEnabled) {
      alarmManager.cancel(pendingIntent)
      return
    }
    val triggerAt = DateUtils.nextOccurrenceMillis(habit.reminderHour, habit.reminderMinute)
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
  }

  fun cancelHabitReminder(context: Context, habitId: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.cancel(habitPendingIntent(context, habitId))
  }

  fun scheduleGoalReminder(context: Context, goal: GoalEntity) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = goalPendingIntent(context, goal.id)
    if (!goal.reminderEnabled || goal.isCompleted) {
      alarmManager.cancel(pendingIntent)
      return
    }
    val notifyEpochDay = goal.deadlineEpochDay - goal.reminderDaysBefore.toLong()
    val triggerAt = DateUtils.triggerMillisForEpochDay(notifyEpochDay, hour = 9, minute = 0)
    val now = System.currentTimeMillis()
    if (triggerAt > now) {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    } else {
      // If notifyEpochDay is already today or past, try deadline morning if still in future
      val deadlineTrigger =
        DateUtils.triggerMillisForEpochDay(goal.deadlineEpochDay, hour = 9, minute = 0)
      if (deadlineTrigger > now) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, deadlineTrigger, pendingIntent)
      } else {
        alarmManager.cancel(pendingIntent)
      }
    }
  }

  fun cancelGoalReminder(context: Context, goalId: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.cancel(goalPendingIntent(context, goalId))
  }

  fun rescheduleAll(context: Context, habits: List<HabitEntity>, goals: List<GoalEntity>) {
    habits.forEach { scheduleHabitReminder(context, it) }
    goals.forEach { scheduleGoalReminder(context, it) }
  }
}
