package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.ui.StrideUiState
import com.example.ui.components.CompletionRingCanvas
import com.example.ui.components.DeadlineCountdownPanel
import com.example.ui.components.HabitCard
import com.example.ui.components.rememberTickingNowMillis
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.util.DateUtils

@Composable
fun TodayScreen(
  uiState: StrideUiState,
  onToggleHabitToday: (Long) -> Unit,
  onToggleHabitDay: (Long, Long) -> Unit,
  onAddHabit: () -> Unit,
  onEditHabit: (HabitEntity) -> Unit,
  onDeleteHabit: (Long) -> Unit,
  onNavigateToGoals: () -> Unit,
  onQuickToggleTheme: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val upcomingGoals =
    uiState.goals.filter { !it.isCompleted }.sortedBy { it.deadlineEpochDay }.take(2)
  val nowMillis by rememberTickingNowMillis()

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("today_screen"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Editorial Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = DateUtils.formatFullDate(uiState.todayEpochDay).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Today's Stride",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          IconButton(
            onClick = { onQuickToggleTheme(isDark) },
            modifier = Modifier.testTag("quick_theme_toggle"),
          ) {
            Icon(
              imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
              contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // Hero Momentum Card with gradient & Completion Ring
    item {
      val heroBrush =
        Brush.linearGradient(
          colors =
            listOf(
              MaterialTheme.colorScheme.primaryContainer,
              MaterialTheme.colorScheme.surface,
            )
        )
      Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().background(heroBrush).padding(20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          CompletionRingCanvas(
            progress = uiState.todayFraction,
            size = 96.dp,
            strokeWidth = 10.dp,
            centerLabel = "${(uiState.todayFraction * 100).toInt()}%",
            subLabel = "${uiState.todayCompletedCount}/${uiState.todayTotalCount}",
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text =
                when {
                  uiState.todayTotalCount == 0 -> "Ready to begin"
                  uiState.todayCompletedCount == uiState.todayTotalCount -> "All habits complete!"
                  uiState.todayCompletedCount > 0 -> "Keep the streak going"
                  else -> "Fresh day ahead"
                },
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (uiState.todayTotalCount == 0) {
                  stringResource(R.string.today_subtitle)
                } else {
                  "${uiState.todayCompletedCount} of ${uiState.todayTotalCount} daily habits checked off."
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "${uiState.longestCurrentStreak}d streak",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Flag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "${uiState.activeGoalsCount} active",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Section Header for Daily Habits
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.habits_section_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        TextButton(onClick = onAddHabit, modifier = Modifier.testTag("inline_add_habit_btn")) {
          Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add")
        }
      }
    }

    if (uiState.habits.isEmpty()) {
      item {
        EmptyHabitIllustrationCard(onAddHabit = onAddHabit)
      }
    } else {
      items(uiState.habits, key = { it.habit.id }) { item ->
        HabitCard(
          item = item,
          todayEpochDay = uiState.todayEpochDay,
          onToggleToday = { onToggleHabitToday(item.habit.id) },
          onToggleDay = { day -> onToggleHabitDay(item.habit.id, day) },
          onEdit = { onEditHabit(item.habit) },
          onDelete = { onDeleteHabit(item.habit.id) },
        )
      }
    }

    // Upcoming Goal Deadlines Preview
    if (upcomingGoals.isNotEmpty()) {
      item {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.upcoming_goals_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          TextButton(onClick = onNavigateToGoals) {
            Text("View all")
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      items(upcomingGoals, key = { "preview_${it.id}" }) { goal ->
        UpcomingGoalMiniCard(
          goal = goal,
          todayEpochDay = uiState.todayEpochDay,
          nowMillis = nowMillis,
          onClick = onNavigateToGoals,
        )
      }
    }

    item { Spacer(modifier = Modifier.height(76.dp)) }
  }
}

@Composable
private fun EmptyHabitIllustrationCard(onAddHabit: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_focus_1797265924960),
        contentDescription = "Sunlit trail illustration",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(18.dp)),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.empty_habits_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.empty_habits_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Button(
        onClick = onAddHabit,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("empty_add_habit_button"),
      ) {
        Icon(imageVector = Icons.Filled.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Create Daily Habit")
      }
    }
  }
}

@Composable
private fun UpcomingGoalMiniCard(
  goal: GoalEntity,
  todayEpochDay: Long,
  nowMillis: Long,
  onClick: () -> Unit,
) {
  val daysLeft = goal.deadlineEpochDay - todayEpochDay
  val isLongTermGoal = goal.isLongTerm || daysLeft > 30L
  val pct =
    if (goal.targetSteps <= 0) 0 else ((goal.currentSteps * 100f) / goal.targetSteps).toInt().coerceIn(0, 100)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = goal.title,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (isLongTermGoal) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "Long-Term",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Due ${DateUtils.formatMediumDate(goal.deadlineEpochDay)} • $pct% done",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color =
            if (daysLeft <= 1L) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text =
              when {
                daysLeft < 0L -> "Overdue"
                daysLeft == 0L -> "Today"
                else -> "${daysLeft}d left"
              },
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            fontWeight = FontWeight.Bold,
            color =
              if (daysLeft <= 1L) MaterialTheme.colorScheme.onTertiaryContainer
              else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      DeadlineCountdownPanel(
        deadlineEpochDay = goal.deadlineEpochDay,
        isCompleted = goal.isCompleted,
        nowMillis = nowMillis,
        compact = true,
      )
    }
  }
}
