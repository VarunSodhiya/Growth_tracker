package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GoalEntity
import com.example.ui.StrideUiState
import com.example.ui.components.GoalCard
import com.example.ui.components.rememberTickingNowMillis
import com.example.ui.theme.MonoFontFamily

private enum class GoalFilter(val label: String) {
  ALL("All"),
  ACTIVE("Active"),
  LONG_TERM("Long-Term"),
  DUE_SOON("Due Soon"),
  COMPLETED("Achieved"),
}

@Composable
fun GoalsScreen(
  uiState: StrideUiState,
  onAddGoal: () -> Unit,
  onEditGoal: (GoalEntity) -> Unit,
  onToggleGoalCompleted: (GoalEntity) -> Unit,
  onStepGoalProgress: (GoalEntity, Int) -> Unit,
  onDeleteGoal: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(GoalFilter.ALL) }
  val nowMillis by rememberTickingNowMillis()

  val filteredGoals =
    remember(uiState.goals, selectedFilter, uiState.todayEpochDay) {
      when (selectedFilter) {
        GoalFilter.ALL -> uiState.goals
        GoalFilter.ACTIVE -> uiState.goals.filter { !it.isCompleted }
        GoalFilter.LONG_TERM ->
          uiState.goals.filter {
            !it.isCompleted && (it.isLongTerm || (it.deadlineEpochDay - uiState.todayEpochDay) > 30L)
          }
        GoalFilter.DUE_SOON ->
          uiState.goals.filter {
            !it.isCompleted && (it.deadlineEpochDay - uiState.todayEpochDay) <= 7L
          }
        GoalFilter.COMPLETED -> uiState.goals.filter { it.isCompleted }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("goals_screen"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "MILESTONES & DEADLINES",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Your Goals",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(
            text = "${uiState.completedGoalsCount}/${uiState.goals.size} done",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GoalFilter.entries.forEach { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter.label) },
          )
        }
      }
    }

    if (filteredGoals.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_empty_focus_1797265924960),
              contentDescription = "Mountain peak goal illustration",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(18.dp)),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text =
                if (uiState.goals.isEmpty()) stringResource(R.string.empty_goals_title)
                else "No goals match \"${selectedFilter.label}\"",
              style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.empty_goals_body),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = onAddGoal,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("empty_add_goal_button"),
            ) {
              Icon(imageVector = Icons.Filled.Add, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Add Goal & Deadline")
            }
          }
        }
      }
    } else {
      items(filteredGoals, key = { it.id }) { goal ->
        GoalCard(
          goal = goal,
          todayEpochDay = uiState.todayEpochDay,
          nowMillis = nowMillis,
          onToggleCompleted = { onToggleGoalCompleted(goal) },
          onStepProgress = { delta -> onStepGoalProgress(goal, delta) },
          onEdit = { onEditGoal(goal) },
          onDelete = { onDeleteGoal(goal.id) },
        )
      }
    }

    item { Spacer(modifier = Modifier.height(76.dp)) }
  }
}
