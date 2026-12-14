package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.StrideDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
    val pendingResult = goAsync()
    val appContext = context.applicationContext

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val db = StrideDatabase.getInstance(appContext)
        val habits = db.habitDao().getAllHabitsOnce()
        val goals = db.goalDao().getAllGoalsOnce()
        ReminderScheduler.rescheduleAll(appContext, habits, goals)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
