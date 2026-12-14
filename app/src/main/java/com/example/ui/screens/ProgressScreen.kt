package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.HabitWithStats
import com.example.ui.StrideUiState
import com.example.ui.components.ConsistencyHeatmapGrid
import com.example.ui.components.DailyProgressBarChart
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.habitAccentColor

@Composable
fun ProgressScreen(
  uiState: StrideUiState,
  modifier: Modifier = Modifier,
) {
  var chartRangeDays by remember { mutableIntStateOf(7) }
  val isDark = LocalIsDarkTheme.current
  val rankedHabits =
    remember(uiState.habits) {
      uiState.habits.sortedWith(
        compareByDescending<HabitWithStats> { it.currentStreak }
          .thenByDescending { it.bestStreak }
      )
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("progress_screen"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        Text(
          text = "DAILY ANALYTICS",
          style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Progress & Streaks",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    // 2x2 KPI Summary Grid
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatTile(
            label = "Today",
            value = "${(uiState.todayFraction * 100).toInt()}%",
            subtitle = "${uiState.todayCompletedCount}/${uiState.todayTotalCount} habits",
            icon = Icons.Filled.Insights,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          KpiStatTile(
            label = "Active Streak",
            value = "${uiState.longestCurrentStreak}d",
            subtitle = "Best ongoing",
            icon = Icons.Filled.LocalFireDepartment,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatTile(
            label = "Best Record",
            value = "${uiState.bestEverStreak}d",
            subtitle = "${uiState.totalCompletionsLogged} total check-ins",
            icon = Icons.Filled.EmojiEvents,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
          KpiStatTile(
            label = "Goals Met",
            value = "${uiState.completedGoalsCount}",
            subtitle = "${uiState.activeGoalsCount} in progress",
            icon = Icons.Filled.Flag,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Daily Progress Bar + Trend Chart
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(text = "Daily Progress", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "Tap any day to inspect",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(
                selected = chartRangeDays == 7,
                onClick = { chartRangeDays = 7 },
                label = { Text("7D") },
                modifier = Modifier.testTag("chart_range_7d"),
              )
              FilterChip(
                selected = chartRangeDays == 14,
                onClick = { chartRangeDays = 14 },
                label = { Text("14D") },
                modifier = Modifier.testTag("chart_range_14d"),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          DailyProgressBarChart(
            points =
              if (chartRangeDays == 7) uiState.dailyProgress7Days
              else uiState.dailyProgress14Days
          )
        }
      }
    }

    // 30-Day Consistency Heatmap
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(text = "30-Day Consistency", style = MaterialTheme.typography.titleLarge)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Daily completion density over the past month",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(14.dp))
          ConsistencyHeatmapGrid(points = uiState.heatmap30Days)
        }
      }
    }

    // Habit Streak Breakdown
    if (rankedHabits.isNotEmpty()) {
      item {
        Text(
          text = "Habit Streaks",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      items(rankedHabits, key = { "streak_${it.habit.id}" }) { item ->
        val accent = habitAccentColor(item.habit.colorIndex, isDark)
        val ratioToBest =
          if (item.bestStreak <= 0) 0f
          else (item.currentStreak.toFloat() / item.bestStreak.toFloat()).coerceIn(0f, 1f)

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = item.habit.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${item.currentStreak}d current • ${item.bestStreak}d best",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                color = accent,
              )
            }
            LinearProgressIndicator(
              progress = { ratioToBest },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
              color = accent,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              strokeCap = StrokeCap.Round,
            )
            Text(
              text = "${item.totalCompletions} total completions",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(76.dp)) }
  }
}

@Composable
private fun KpiStatTile(
  label: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
