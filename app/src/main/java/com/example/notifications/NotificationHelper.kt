package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
  const val CHANNEL_HABITS = "habit_reminders"
  const val CHANNEL_GOALS = "goal_deadlines"

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

      val habitChannel =
        NotificationChannel(
            CHANNEL_HABITS,
            context.getString(R.string.notification_channel_habits),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description = context.getString(R.string.notification_channel_habits_desc)
            enableVibration(true)
          }

      val goalChannel =
        NotificationChannel(
            CHANNEL_GOALS,
            context.getString(R.string.notification_channel_goals),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description = context.getString(R.string.notification_channel_goals_desc)
            enableVibration(true)
          }

      manager.createNotificationChannel(habitChannel)
      manager.createNotificationChannel(goalChannel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  private fun mainActivityPendingIntent(context: Context, requestCode: Int): PendingIntent {
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    return PendingIntent.getActivity(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  fun showHabitReminder(context: Context, habitId: Long, habitTitle: String, currentStreak: Int) {
    if (!hasNotificationPermission(context)) return
    ensureChannels(context)

    val body =
      if (currentStreak > 0) {
        "Keep your $currentStreak-day streak alive! Tap to check off \"$habitTitle\"."
      } else {
        "Time for your daily habit: \"$habitTitle\". Start a fresh streak today!"
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_HABITS)
        .setSmallIcon(R.drawable.ic_notification_flame)
        .setContentTitle("Habit Reminder: $habitTitle")
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(mainActivityPendingIntent(context, (1000 + habitId).toInt()))
        .build()

    NotificationManagerCompat.from(context).notify((10_000 + habitId).toInt(), notification)
  }

  fun showGoalDeadlineReminder(
    context: Context,
    goalId: Long,
    goalTitle: String,
    daysRemaining: Long,
  ) {
    if (!hasNotificationPermission(context)) return
    ensureChannels(context)

    val title =
      when {
        daysRemaining < 0 -> "Goal Deadline Passed: $goalTitle"
        daysRemaining == 0L -> "Goal Due Today: $goalTitle"
        daysRemaining == 1L -> "Goal Due Tomorrow: $goalTitle"
        else -> "$daysRemaining Days Left: $goalTitle"
      }
    val body =
      when {
        daysRemaining <= 0L -> "Review your milestone progress and wrap up \"$goalTitle\" in Stride."
        else -> "Stay on track—\"$goalTitle\" deadline is coming up in $daysRemaining day(s)."
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_GOALS)
        .setSmallIcon(R.drawable.ic_notification_flame)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(mainActivityPendingIntent(context, (2000 + goalId).toInt()))
        .build()

    NotificationManagerCompat.from(context).notify((20_000 + goalId).toInt(), notification)
  }

  fun showTestNotification(context: Context) {
    if (!hasNotificationPermission(context)) return
    ensureChannels(context)

    val notification =
      NotificationCompat.Builder(context, CHANNEL_HABITS)
        .setSmallIcon(R.drawable.ic_notification_flame)
        .setContentTitle("Stride Reminders Active")
        .setContentText("Your daily habit and goal deadline push notifications are ready!")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(mainActivityPendingIntent(context, 999))
        .build()

    NotificationManagerCompat.from(context).notify(99_999, notification)
  }
}
