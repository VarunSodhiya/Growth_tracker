package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HabitWithStats
import com.example.data.local.GoalEntity
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.habitAccentColor
import com.example.util.DateUtils

@Composable
fun HabitCard(
  item: HabitWithStats,
  todayEpochDay: Long,
  onToggleToday: () -> Unit,
  onToggleDay: (Long) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val accentColor = habitAccentColor(item.habit.colorIndex, isDark)
  var menuExpanded by remember { mutableStateOf(false) }

  val checkScale by
    animateFloatAsState(
      targetValue = if (item.isCompletedToday) 1.06f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "habit_check_scale",
    )
  val cardContainer by
    animateColorAsState(
      targetValue =
        if (item.isCompletedToday) {
          MaterialTheme.colorScheme.surface
        } else {
          MaterialTheme.colorScheme.surface
        },
      label = "habit_card_bg",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("habit_card_${item.habit.id}"),
    shape = RoundedCornerShape(22.dp),
    color = cardContainer,
    tonalElevation = if (item.isCompletedToday) 1.dp else 2.dp,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (item.isCompletedToday) accentColor.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        // Accent check button (48dp+ touch target)
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(48.dp)
              .scale(checkScale)
              .clip(CircleShape)
              .background(
                if (item.isCompletedToday) accentColor
                else accentColor.copy(alpha = 0.14f)
              )
              .clickable(onClick = onToggleToday)
              .testTag("habit_toggle_${item.habit.id}"),
          contentAlignment = Alignment.Center,
        ) {
          if (item.isCompletedToday) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = "Mark ${item.habit.title} incomplete",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(22.dp),
            )
          } else {
            Box(
              modifier =
                Modifier.size(18.dp)
                  .clip(CircleShape)
                  .background(accentColor.copy(alpha = 0.25f))
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.habit.title,
            style = MaterialTheme.typography.titleMedium,
            color =
              if (item.isCompletedToday) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = accentColor.copy(alpha = 0.14f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = item.habit.category,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            if (item.habit.reminderEnabled) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.NotificationsActive,
                  contentDescription = "Daily reminder enabled",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = DateUtils.formatTime(item.habit.reminderHour, item.habit.reminderMinute),
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Streak Flame Pill
        Surface(
          color =
            if (item.currentStreak > 0) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocalFireDepartment,
              contentDescription = "Current streak",
              tint =
                if (item.currentStreak > 0) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "${item.currentStreak}d",
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
              color =
                if (item.currentStreak > 0) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.testTag("habit_menu_${item.habit.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.MoreVert,
              contentDescription = "Habit options",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
              text = { Text("Edit") },
              leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onEdit()
              },
            )
            DropdownMenuItem(
              text = { Text("Delete") },
              leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onDelete()
              },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Last 7 days mini dot strip (tap any day to backfill/toggle)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        item.recentSevenDays.forEachIndexed { index, completed ->
          val dayEpoch = todayEpochDay - (6 - index).toLong()
          val isToday = index == 6
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .clickable { onToggleDay(dayEpoch) }
                .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Text(
              text = DateUtils.formatDayInitial(dayEpoch),
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isToday) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
              modifier =
                Modifier.size(24.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      completed -> accentColor
                      isToday -> accentColor.copy(alpha = 0.16f)
                      else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (completed) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Completed",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun GoalCard(
  goal: GoalEntity,
  todayEpochDay: Long,
  nowMillis: Long,
  onToggleCompleted: () -> Unit,
  onStepProgress: (Int) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val daysLeft = goal.deadlineEpochDay - todayEpochDay
  val isLongTermGoal = goal.isLongTerm || daysLeft > 30L
  val progress =
    if (goal.targetSteps <= 0) 0f
    else (goal.currentSteps.toFloat() / goal.targetSteps.toFloat()).coerceIn(0f, 1f)

  val (deadlineText, deadlineBg, deadlineFg) =
    when {
      goal.isCompleted ->
        Triple(
          "Achieved",
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
        )
      daysLeft < 0L ->
        Triple(
          "Overdue ${-daysLeft}d",
          MaterialTheme.colorScheme.errorContainer,
          MaterialTheme.colorScheme.onErrorContainer,
        )
      daysLeft == 0L ->
        Triple(
          "Due Today",
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
      daysLeft <= 3L ->
        Triple(
          "${daysLeft}d left",
          MaterialTheme.colorScheme.secondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
        )
      else ->
        Triple(
          "${daysLeft}d left",
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("goal_card_${goal.id}"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = if (goal.isCompleted) 1.dp else 2.dp,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (goal.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
      ) {
        IconButton(
          onClick = onToggleCompleted,
          modifier = Modifier.testTag("goal_toggle_${goal.id}"),
        ) {
          Icon(
            imageVector =
              if (goal.isCompleted) Icons.Filled.Check else Icons.Outlined.CheckCircle,
            contentDescription =
              if (goal.isCompleted) "Mark goal active" else "Mark goal completed",
            tint =
              if (goal.isCompleted) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Column(modifier = Modifier.weight(1f).padding(top = 4.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = goal.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            if (isLongTermGoal) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = "Long-Term",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            Surface(color = deadlineBg, shape = RoundedCornerShape(8.dp)) {
              Text(
                text = deadlineText,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = deadlineFg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = goal.title,
            style = MaterialTheme.typography.titleMedium,
            color =
              if (goal.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else null,
          )
          if (goal.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = goal.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.testTag("goal_menu_${goal.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.MoreVert,
              contentDescription = "Goal options",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
              text = { Text("Edit") },
              leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onEdit()
              },
            )
            DropdownMenuItem(
              text = { Text("Delete") },
              leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onDelete()
              },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (!goal.isCompleted) {
        DeadlineCountdownPanel(
          deadlineEpochDay = goal.deadlineEpochDay,
          isCompleted = goal.isCompleted,
          nowMillis = nowMillis,
          modifier = Modifier.testTag("goal_countdown_${goal.id}"),
        )
        Spacer(modifier = Modifier.height(12.dp))
      }

      // Progress bar & stepper
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Progress: ${goal.currentSteps} / ${goal.targetSteps}",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${(progress * 100).toInt()}%",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
          )
        }

        val stepAmount = if (goal.targetSteps >= 50) 10 else 1
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .clickable(enabled = goal.currentSteps > 0) { onStepProgress(-stepAmount) }
                .testTag("goal_step_minus_${goal.id}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = "Decrease progress",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .clickable(enabled = goal.currentSteps < goal.targetSteps) {
                  onStepProgress(stepAmount)
                }
                .testTag("goal_step_plus_${goal.id}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Increase progress",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.CalendarToday,
            contentDescription = "Deadline date",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "Due ${DateUtils.formatMediumDate(goal.deadlineEpochDay)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (goal.reminderEnabled && !goal.isCompleted) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = "Goal reminder active",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                if (goal.reminderDaysBefore == 0) "On due day"
                else "${goal.reminderDaysBefore}d before",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}
