package com.example

import com.example.data.StreakCalculator
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {
  @Test
  fun currentStreak_countsConsecutiveDaysIncludingToday() {
    val today = 20_000L
    val days = setOf(today, today - 1, today - 2, today - 5)
    assertEquals(3, StreakCalculator.calculateCurrentStreak(days, today))
  }

  @Test
  fun currentStreak_remainsAliveIfYesterdayCompleted() {
    val today = 20_000L
    val days = setOf(today - 1, today - 2, today - 3)
    assertEquals(3, StreakCalculator.calculateCurrentStreak(days, today))
  }

  @Test
  fun currentStreak_resetsWhenYesterdayAndTodayMissed() {
    val today = 20_000L
    val days = setOf(today - 2, today - 3, today - 4)
    assertEquals(0, StreakCalculator.calculateCurrentStreak(days, today))
  }

  @Test
  fun bestStreak_returnsLongestHistoricalRun() {
    val days = setOf(10L, 11L, 20L, 21L, 22L, 23L, 30L)
    assertEquals(4, StreakCalculator.calculateBestStreak(days))
  }

  @Test
  fun dailyProgressSeries_computesExactDailyRates() {
    val today = 100L
    val habits =
      listOf(
        HabitEntity(id = 1, title = "Read", createdEpochDay = 98L),
        HabitEntity(id = 2, title = "Run", createdEpochDay = 99L),
      )
    val completions =
      listOf(
        HabitCompletionEntity(habitId = 1, completedEpochDay = 98L),
        HabitCompletionEntity(habitId = 1, completedEpochDay = 99L),
        HabitCompletionEntity(habitId = 1, completedEpochDay = 100L),
        HabitCompletionEntity(habitId = 2, completedEpochDay = 100L),
      )

    val series = StreakCalculator.buildDailyProgressSeries(habits, completions, 3, today)
    assertEquals(3, series.size)
    assertEquals(100, series[0].percentage) // day 98: 1/1
    assertEquals(50, series[1].percentage)  // day 99: 1/2
    assertEquals(100, series[2].percentage) // day 100: 2/2
  }
}
