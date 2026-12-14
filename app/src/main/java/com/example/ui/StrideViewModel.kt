package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyProgressPoint
import com.example.data.HabitWithStats
import com.example.data.StreakCalculator
import com.example.data.StrideRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferencesRepository
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.StrideDatabase
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StrideUiState(
  val todayEpochDay: Long = DateUtils.todayEpochDay(),
  val habits: List<HabitWithStats> = emptyList(),
  val goals: List<GoalEntity> = emptyList(),
  val dailyProgress7Days: List<DailyProgressPoint> = emptyList(),
  val dailyProgress14Days: List<DailyProgressPoint> = emptyList(),
  val heatmap30Days: List<DailyProgressPoint> = emptyList(),
  val todayCompletedCount: Int = 0,
  val todayTotalCount: Int = 0,
  val longestCurrentStreak: Int = 0,
  val bestEverStreak: Int = 0,
  val totalCompletionsLogged: Int = 0,
  val completedGoalsCount: Int = 0,
  val activeGoalsCount: Int = 0,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
  val todayFraction: Float
    get() =
      if (todayTotalCount <= 0) 0f else (todayCompletedCount.toFloat() / todayTotalCount).coerceIn(0f, 1f)
}

class StrideViewModel(application: Application) : AndroidViewModel(application) {
  private val database = StrideDatabase.getInstance(application)
  private val repository =
    StrideRepository(
      appContext = application.applicationContext,
      goalDao = database.goalDao(),
      habitDao = database.habitDao(),
      completionDao = database.habitCompletionDao(),
    )
  private val themePreferences = ThemePreferencesRepository(application.applicationContext)

  private val todayEpochDayFlow = MutableStateFlow(DateUtils.todayEpochDay())

  val uiState: StateFlow<StrideUiState> =
    combine(
        repository.allHabits,
        repository.allCompletions,
        repository.allGoals,
        themePreferences.themeMode,
        todayEpochDayFlow,
      ) { habits, completions, goals, themeMode, today ->
        val completionsByHabit = completions.groupBy { it.habitId }

        val habitsWithStats =
          habits.map { habit ->
            val completedDays =
              completionsByHabit[habit.id]?.map { it.completedEpochDay }?.toSet() ?: emptySet()
            val sevenDays =
              (6 downTo 0).map { offset -> completedDays.contains(today - offset.toLong()) }

            HabitWithStats(
              habit = habit,
              isCompletedToday = completedDays.contains(today),
              currentStreak = StreakCalculator.calculateCurrentStreak(completedDays, today),
              bestStreak = StreakCalculator.calculateBestStreak(completedDays),
              totalCompletions = completedDays.size,
              recentSevenDays = sevenDays,
            )
          }

        val todayCompleted = habitsWithStats.count { it.isCompletedToday }
        val todayTotal = habitsWithStats.size
        val longestCurrent = habitsWithStats.maxOfOrNull { it.currentStreak } ?: 0
        val bestEver = habitsWithStats.maxOfOrNull { it.bestStreak } ?: 0

        val series30 =
          StreakCalculator.buildDailyProgressSeries(
            habits = habits,
            completions = completions,
            daysCount = 30,
            todayEpochDay = today,
          )
        val series14 = series30.takeLast(14)
        val series7 = series30.takeLast(7)

        StrideUiState(
          todayEpochDay = today,
          habits = habitsWithStats,
          goals = goals,
          dailyProgress7Days = series7,
          dailyProgress14Days = series14,
          heatmap30Days = series30,
          todayCompletedCount = todayCompleted,
          todayTotalCount = todayTotal,
          longestCurrentStreak = longestCurrent,
          bestEverStreak = bestEver,
          totalCompletionsLogged = completions.size,
          completedGoalsCount = goals.count { it.isCompleted },
          activeGoalsCount = goals.count { !it.isCompleted },
          themeMode = themeMode,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StrideUiState(),
      )

  fun refreshToday() {
    val current = DateUtils.todayEpochDay()
    if (todayEpochDayFlow.value != current) {
      todayEpochDayFlow.value = current
    }
  }

  fun toggleHabitToday(habitId: Long) {
    viewModelScope.launch { repository.toggleHabitCompletion(habitId, DateUtils.todayEpochDay()) }
  }

  fun toggleHabitOnDay(habitId: Long, epochDay: Long) {
    viewModelScope.launch { repository.toggleHabitCompletion(habitId, epochDay) }
  }

  fun saveHabit(
    existingId: Long = 0L,
    title: String,
    category: String,
    colorIndex: Int,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    createdEpochDay: Long = DateUtils.todayEpochDay(),
  ) {
    val trimmed = title.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      repository.saveHabit(
        HabitEntity(
          id = existingId,
          title = trimmed,
          category = category,
          colorIndex = colorIndex,
          reminderEnabled = reminderEnabled,
          reminderHour = reminderHour,
          reminderMinute = reminderMinute,
          createdEpochDay = createdEpochDay,
        )
      )
    }
  }

  fun deleteHabit(habitId: Long) {
    viewModelScope.launch { repository.deleteHabit(habitId) }
  }

  fun saveGoal(
    existing: GoalEntity? = null,
    title: String,
    description: String,
    category: String,
    deadlineEpochDay: Long,
    targetSteps: Int,
    isLongTerm: Boolean,
    reminderEnabled: Boolean,
    reminderDaysBefore: Int,
  ) {
    val trimmed = title.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      val safeTarget = targetSteps.coerceAtLeast(1)
      val existingSteps = existing?.currentSteps?.coerceIn(0, safeTarget) ?: 0
      val isCompleted = existing?.isCompleted ?: false
      repository.saveGoal(
        GoalEntity(
          id = existing?.id ?: 0L,
          title = trimmed,
          description = description.trim(),
          category = category,
          deadlineEpochDay = deadlineEpochDay,
          targetSteps = safeTarget,
          currentSteps = existingSteps,
          isCompleted = isCompleted,
          isLongTerm = isLongTerm,
          reminderEnabled = reminderEnabled,
          reminderDaysBefore = reminderDaysBefore,
          createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
        )
      )
    }
  }

  fun toggleGoalCompleted(goal: GoalEntity) {
    viewModelScope.launch { repository.toggleGoalCompleted(goal) }
  }

  fun stepGoalProgress(goal: GoalEntity, delta: Int) {
    viewModelScope.launch { repository.updateGoalProgress(goal, goal.currentSteps + delta) }
  }

  fun deleteGoal(goalId: Long) {
    viewModelScope.launch { repository.deleteGoal(goalId) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { themePreferences.setThemeMode(mode) }
  }

  fun cycleQuickThemeMode(currentlyDark: Boolean) {
    viewModelScope.launch {
      themePreferences.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }
  }

  fun clearAllData() {
    viewModelScope.launch { repository.clearAllData() }
  }
}
