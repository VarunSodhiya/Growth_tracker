package com.example.data

import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitEntity

data class DailyProgressPoint(
  val epochDay: Long,
  val completedCount: Int,
  val totalDueCount: Int,
) {
  val fraction: Float
    get() = if (totalDueCount <= 0) 0f else (completedCount.toFloat() / totalDueCount).coerceIn(0f, 1f)

  val percentage: Int
    get() = (fraction * 100f).toInt()
}

data class HabitWithStats(
  val habit: HabitEntity,
  val isCompletedToday: Boolean,
  val currentStreak: Int,
  val bestStreak: Int,
  val totalCompletions: Int,
  val recentSevenDays: List<Boolean>, // oldest -> today (7 items)
)

object StreakCalculator {
  fun calculateCurrentStreak(completedDays: Set<Long>, todayEpochDay: Long): Int {
    if (completedDays.isEmpty()) return 0
    var cursor =
      when {
        completedDays.contains(todayEpochDay) -> todayEpochDay
        completedDays.contains(todayEpochDay - 1L) -> todayEpochDay - 1L
        else -> return 0
      }
    var streak = 0
    while (completedDays.contains(cursor)) {
      streak++
      cursor--
    }
    return streak
  }

  fun calculateBestStreak(completedDays: Set<Long>): Int {
    if (completedDays.isEmpty()) return 0
    val sorted = completedDays.sorted()
    var best = 1
    var current = 1
    for (i in 1 until sorted.size) {
      if (sorted[i] == sorted[i - 1] + 1L) {
        current++
        if (current > best) best = current
      } else {
        current = 1
      }
    }
    return best
  }

  fun buildDailyProgressSeries(
    habits: List<HabitEntity>,
    completions: List<HabitCompletionEntity>,
    daysCount: Int,
    todayEpochDay: Long,
  ): List<DailyProgressPoint> {
    if (daysCount <= 0) return emptyList()
    val completionsByDay = completions.groupBy { it.completedEpochDay }
    val activeHabitIds = habits.map { it.id }.toSet()
    val startDay = todayEpochDay - (daysCount - 1L)

    return (0 until daysCount).map { offset ->
      val day = startDay + offset
      val habitsActiveOnDay =
        habits.count { it.createdEpochDay <= day || completionsByDay[day]?.any { c -> c.habitId == it.id } == true }
      val completedOnDay =
        completionsByDay[day]?.count { it.habitId in activeHabitIds } ?: 0
      val totalDue = maxOf(habitsActiveOnDay, completedOnDay)
      DailyProgressPoint(
        epochDay = day,
        completedCount = completedOnDay,
        totalDueCount = totalDue,
      )
    }
  }
}
