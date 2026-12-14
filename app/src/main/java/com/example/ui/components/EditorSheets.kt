package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.notifications.NotificationHelper
import com.example.ui.theme.HabitAccentPalette
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.habitAccentColor
import com.example.util.DateUtils

private val habitCategories = listOf("Daily", "Health", "Fitness", "Focus", "Learning", "Mindfulness")
private val goalCategories = listOf("Personal", "Career", "Health", "Learning", "Finance")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorBottomSheet(
  existingHabit: HabitEntity?,
  onDismiss: () -> Unit,
  onSave:
    (
      title: String,
      category: String,
      colorIndex: Int,
      reminderEnabled: Boolean,
      reminderHour: Int,
      reminderMinute: Int,
    ) -> Unit,
) {
  val context = LocalContext.current
  val isDark = LocalIsDarkTheme.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember(existingHabit) { mutableStateOf(existingHabit?.title ?: "") }
  var category by remember(existingHabit) { mutableStateOf(existingHabit?.category ?: "Daily") }
  var colorIndex by remember(existingHabit) { mutableIntStateOf(existingHabit?.colorIndex ?: 0) }
  var reminderEnabled by
    remember(existingHabit) { mutableStateOf(existingHabit?.reminderEnabled ?: true) }
  var reminderHour by remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderHour ?: 9) }
  var reminderMinute by
    remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderMinute ?: 0) }
  var showTimePicker by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      reminderEnabled = granted
    }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = if (existingHabit == null) "New Daily Habit" else "Edit Habit",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Habit name") },
        placeholder = { Text("e.g., Read 20 pages, Morning run") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("habit_title_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Category",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          habitCategories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Accent Color",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HabitAccentPalette.forEachIndexed { index, _ ->
            val swatchColor = habitAccentColor(index, isDark)
            val isSelected = colorIndex == index
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(swatchColor)
                  .then(
                    if (isSelected) {
                      Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                      Modifier
                    }
                  )
                  .clickable { colorIndex = index },
              contentAlignment = Alignment.Center,
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Selected color",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Daily Push Reminder", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "Get notified if not checked off yet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = reminderEnabled,
              onCheckedChange = { checked ->
                if (checked && !NotificationHelper.hasNotificationPermission(context)) {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                } else {
                  reminderEnabled = checked
                }
              },
              modifier = Modifier.testTag("habit_reminder_switch"),
            )
          }

          if (reminderEnabled) {
            OutlinedButton(
              onClick = { showTimePicker = true },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("habit_time_picker_button"),
            ) {
              Icon(imageVector = Icons.Filled.AccessTime, contentDescription = null)
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = "Remind at ${DateUtils.formatTime(reminderHour, reminderMinute)}",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).height(50.dp),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            onSave(title, category, colorIndex, reminderEnabled, reminderHour, reminderMinute)
          },
          enabled = title.trim().isNotEmpty(),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag("save_habit_button"),
        ) {
          Text(if (existingHabit == null) "Add Habit" else "Save")
        }
      }
    }
  }

  if (showTimePicker) {
    val timeState =
      rememberTimePickerState(
        initialHour = reminderHour,
        initialMinute = reminderMinute,
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Reminder Time") },
      text = { TimePicker(state = timeState) },
      confirmButton = {
        TextButton(
          onClick = {
            reminderHour = timeState.hour
            reminderMinute = timeState.minute
            showTimePicker = false
          }
        ) {
          Text("Set Time")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalEditorBottomSheet(
  existingGoal: GoalEntity?,
  onDismiss: () -> Unit,
  onSave:
    (
      title: String,
      description: String,
      category: String,
      deadlineEpochDay: Long,
      targetSteps: Int,
      isLongTerm: Boolean,
      reminderEnabled: Boolean,
      reminderDaysBefore: Int,
    ) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val today = remember { DateUtils.todayEpochDay() }

  var title by remember(existingGoal) { mutableStateOf(existingGoal?.title ?: "") }
  var description by remember(existingGoal) { mutableStateOf(existingGoal?.description ?: "") }
  var category by remember(existingGoal) { mutableStateOf(existingGoal?.category ?: "Personal") }
  var isLongTerm by
    remember(existingGoal) {
      mutableStateOf(
        existingGoal?.let { it.isLongTerm || (it.deadlineEpochDay - today) > 30L } ?: false
      )
    }
  var deadlineEpochDay by
    remember(existingGoal) {
      mutableLongStateOf(existingGoal?.deadlineEpochDay ?: (today + 14L))
    }
  var targetSteps by remember(existingGoal) { mutableIntStateOf(existingGoal?.targetSteps ?: 100) }
  var reminderEnabled by
    remember(existingGoal) { mutableStateOf(existingGoal?.reminderEnabled ?: true) }
  var reminderDaysBefore by
    remember(existingGoal) { mutableIntStateOf(existingGoal?.reminderDaysBefore ?: 1) }
  var showDatePicker by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      reminderEnabled = granted
    }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = if (existingGoal == null) "New Goal & Deadline" else "Edit Goal",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Goal title") },
        placeholder = { Text("e.g., Run a 10K race, Ship portfolio") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("goal_title_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Why it matters / notes (optional)") },
        maxLines = 3,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("goal_notes_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Category",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          goalCategories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Goal Horizon",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = !isLongTerm,
            onClick = {
              isLongTerm = false
              if ((deadlineEpochDay - today) > 45L && existingGoal == null) {
                deadlineEpochDay = today + 14L
              }
            },
            label = { Text("Short-Term") },
            modifier = Modifier.weight(1f).testTag("horizon_short_term"),
          )
          FilterChip(
            selected = isLongTerm,
            onClick = {
              isLongTerm = true
              if ((deadlineEpochDay - today) <= 30L) {
                deadlineEpochDay = DateUtils.addMonthsToEpochDay(today, 6)
              }
            },
            label = { Text("Long-Term") },
            modifier = Modifier.weight(1f).testTag("horizon_long_term"),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Deadline & Presets",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val presets =
          if (isLongTerm) {
            listOf(
              DateUtils.addMonthsToEpochDay(today, 3) to "+3 Months",
              DateUtils.addMonthsToEpochDay(today, 6) to "+6 Months",
              DateUtils.addMonthsToEpochDay(today, 12) to "+1 Year",
              DateUtils.addMonthsToEpochDay(today, 24) to "+2 Years",
            )
          } else {
            listOf(
              (today + 7L) to "+7 Days",
              (today + 14L) to "+14 Days",
              (today + 30L) to "+30 Days",
            )
          }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          presets.forEach { (presetDay, label) ->
            FilterChip(
              selected = deadlineEpochDay == presetDay,
              onClick = { deadlineEpochDay = presetDay },
              label = { Text(label) },
            )
          }
        }
        OutlinedButton(
          onClick = { showDatePicker = true },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("goal_deadline_button"),
        ) {
          Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
          Spacer(modifier = Modifier.size(8.dp))
          val daysLeft = deadlineEpochDay - today
          val suffix =
            when {
              daysLeft == 0L -> "Today"
              daysLeft > 0L -> "in ${daysLeft}d"
              else -> "${-daysLeft}d ago"
            }
          Text(
            text = "${DateUtils.formatMediumDate(deadlineEpochDay)} ($suffix)",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Milestone Scale",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(5 to "5 steps", 10 to "10 steps", 20 to "20 steps", 100 to "100%").forEach {
            (steps, label) ->
            FilterChip(
              selected = targetSteps == steps,
              onClick = { targetSteps = steps },
              label = { Text(label) },
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Deadline Alert", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "Receive a push reminder at 9:00 AM",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = reminderEnabled,
              onCheckedChange = { checked ->
                if (checked && !NotificationHelper.hasNotificationPermission(context)) {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                } else {
                  reminderEnabled = checked
                }
              },
              modifier = Modifier.testTag("goal_reminder_switch"),
            )
          }

          if (reminderEnabled) {
            val leadOptions =
              if (isLongTerm) {
                listOf(1 to "1d before", 7 to "7d before", 14 to "14d before", 30 to "30d before")
              } else {
                listOf(0 to "Same day", 1 to "1d before", 3 to "3d before", 7 to "7d before")
              }
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              leadOptions.forEach { (days, label) ->
                FilterChip(
                  selected = reminderDaysBefore == days,
                  onClick = { reminderDaysBefore = days },
                  label = { Text(label) },
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).height(50.dp),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            val effectiveLongTerm = isLongTerm || (deadlineEpochDay - today) > 30L
            onSave(
              title,
              description,
              category,
              deadlineEpochDay,
              targetSteps,
              effectiveLongTerm,
              reminderEnabled,
              reminderDaysBefore,
            )
          },
          enabled = title.trim().isNotEmpty(),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag("save_goal_button"),
        ) {
          Text(if (existingGoal == null) "Save Goal" else "Update")
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(deadlineEpochDay))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val selected = datePickerState.selectedDateMillis
            if (selected != null) {
              deadlineEpochDay = DateUtils.utcMillisToEpochDay(selected)
            }
            showDatePicker = false
          }
        ) {
          Text("Select")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}
