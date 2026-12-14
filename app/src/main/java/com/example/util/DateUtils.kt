package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

data class CountdownBreakdown(
  val months: Long,
  val days: Long,
  val hours: Long,
  val minutes: Long,
  val seconds: Long,
  val totalDays: Long,
  val isOverdue: Boolean,
)

object DateUtils {
  private const val MILLIS_PER_DAY = 86_400_000L

  fun todayEpochDay(): Long {
    val local = Calendar.getInstance()
    return ymdToEpochDay(
      local.get(Calendar.YEAR),
      local.get(Calendar.MONTH),
      local.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun ymdToEpochDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return utc.timeInMillis / MILLIS_PER_DAY
  }

  fun utcMillisToEpochDay(utcMillis: Long): Long {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
      }
    return ymdToEpochDay(
      utc.get(Calendar.YEAR),
      utc.get(Calendar.MONTH),
      utc.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

  fun addMonthsToEpochDay(epochDay: Long, months: Int): Long {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
        add(Calendar.MONTH, months)
      }
    return ymdToEpochDay(
      utc.get(Calendar.YEAR),
      utc.get(Calendar.MONTH),
      utc.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun epochDayToLocalDate(epochDay: Long): Date {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    val local =
      Calendar.getInstance().apply {
        clear()
        set(
          utc.get(Calendar.YEAR),
          utc.get(Calendar.MONTH),
          utc.get(Calendar.DAY_OF_MONTH),
          12,
          0,
          0,
        )
      }
    return local.time
  }

  fun endOfEpochDayMillis(epochDay: Long): Long {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    val local =
      Calendar.getInstance().apply {
        clear()
        set(
          utc.get(Calendar.YEAR),
          utc.get(Calendar.MONTH),
          utc.get(Calendar.DAY_OF_MONTH),
          23,
          59,
          59,
        )
        set(Calendar.MILLISECOND, 999)
      }
    return local.timeInMillis
  }

  fun computeCountdown(
    deadlineEpochDay: Long,
    nowMillis: Long = System.currentTimeMillis(),
  ): CountdownBreakdown {
    val targetMillis = endOfEpochDayMillis(deadlineEpochDay)
    val diffMillis = targetMillis - nowMillis
    val isOverdue = diffMillis < 0L
    val absSeconds = kotlin.math.abs(diffMillis) / 1000L

    val totalDays = absSeconds / 86_400L
    val months = totalDays / 30L
    val remDays = totalDays % 30L
    val hours = (absSeconds % 86_400L) / 3_600L
    val minutes = (absSeconds % 3_600L) / 60L
    val seconds = absSeconds % 60L

    return CountdownBreakdown(
      months = months,
      days = remDays,
      hours = hours,
      minutes = minutes,
      seconds = seconds,
      totalDays = totalDays,
      isOverdue = isOverdue,
    )
  }

  fun formatFullDate(epochDay: Long): String {
    val formatter = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    return formatter.format(epochDayToLocalDate(epochDay))
  }

  fun formatMediumDate(epochDay: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(epochDayToLocalDate(epochDay))
  }

  fun formatShortDate(epochDay: Long): String {
    val formatter = SimpleDateFormat("MMM d", Locale.getDefault())
    return formatter.format(epochDayToLocalDate(epochDay))
  }

  fun formatDayInitial(epochDay: Long): String {
    val formatter = SimpleDateFormat("EEEEE", Locale.getDefault())
    return formatter.format(epochDayToLocalDate(epochDay)).uppercase(Locale.getDefault())
  }

  fun formatDayShort(epochDay: Long): String {
    val formatter = SimpleDateFormat("EEE", Locale.getDefault())
    return formatter.format(epochDayToLocalDate(epochDay))
  }

  fun formatTime(hour: Int, minute: Int): String {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
      }
    val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    return formatter.format(cal.time)
  }

  fun nextOccurrenceMillis(hour: Int, minute: Int, fromTimeMillis: Long = System.currentTimeMillis()): Long {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = fromTimeMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    if (cal.timeInMillis <= fromTimeMillis) {
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return cal.timeInMillis
  }

  fun triggerMillisForEpochDay(epochDay: Long, hour: Int = 9, minute: Int = 0): Long {
    val utc =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * MILLIS_PER_DAY
      }
    val local =
      Calendar.getInstance().apply {
        clear()
        set(
          utc.get(Calendar.YEAR),
          utc.get(Calendar.MONTH),
          utc.get(Calendar.DAY_OF_MONTH),
          hour,
          minute,
          0,
        )
        set(Calendar.MILLISECOND, 0)
      }
    return local.timeInMillis
  }
}
