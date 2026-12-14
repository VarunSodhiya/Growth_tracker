package com.example

import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownUtilsTest {
  @Test
  fun addMonthsToEpochDay_advancesSixMonths() {
    val start = DateUtils.ymdToEpochDay(2026, 0, 15) // Jan 15, 2026
    val sixMonths = DateUtils.addMonthsToEpochDay(start, 6)
    val expected = DateUtils.ymdToEpochDay(2026, 6, 15) // Jul 15, 2026
    assertEquals(expected, sixMonths)
  }

  @Test
  fun computeCountdown_calculatesMonthsDaysHoursMinutesSeconds() {
    val deadlineDay = DateUtils.ymdToEpochDay(2027, 2, 1) // Mar 1, 2027
    val endOfDay = DateUtils.endOfEpochDayMillis(deadlineDay)
    // 45 days, 3 hours, 20 minutes, 15 seconds before deadline end-of-day
    val deltaMillis = ((45L * 86_400L) + (3L * 3_600L) + (20L * 60L) + 15L) * 1000L
    val breakdown = DateUtils.computeCountdown(deadlineDay, endOfDay - deltaMillis)

    assertFalse(breakdown.isOverdue)
    assertEquals(45L, breakdown.totalDays)
    assertEquals(1L, breakdown.months)
    assertEquals(15L, breakdown.days)
    assertEquals(3L, breakdown.hours)
    assertEquals(20L, breakdown.minutes)
    assertEquals(15L, breakdown.seconds)
  }

  @Test
  fun computeCountdown_marksOverdueAfterDeadlinePasses() {
    val deadlineDay = DateUtils.ymdToEpochDay(2026, 5, 1)
    val endOfDay = DateUtils.endOfEpochDayMillis(deadlineDay)
    val twoHoursLate = endOfDay + (2L * 3_600L * 1000L)
    val breakdown = DateUtils.computeCountdown(deadlineDay, twoHoursLate)

    assertTrue(breakdown.isOverdue)
    assertEquals(0L, breakdown.totalDays)
    assertEquals(2L, breakdown.hours)
  }
}
