package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ThemeMode
import com.example.notifications.NotificationHelper
import com.example.ui.StrideUiState
import com.example.ui.theme.MonoFontFamily
import com.example.util.DateUtils

@Composable
fun SettingsScreen(
  uiState: StrideUiState,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onClearAllData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasPermission by remember {
    mutableStateOf(NotificationHelper.hasNotificationPermission(context))
  }
  var testSentMessage by remember { mutableStateOf<String?>(null) }
  var showClearDialog by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasPermission = granted
      if (granted) {
        NotificationHelper.showTestNotification(context)
        testSentMessage = "Permission granted and test notification sent."
      } else {
        testSentMessage = "Notification permission denied. Enable it in Android Settings."
      }
    }

  val activeHabitReminders = uiState.habits.filter { it.habit.reminderEnabled }
  val activeGoalReminders = uiState.goals.filter { it.reminderEnabled && !it.isCompleted }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("settings_screen"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        Text(
          text = "PREFERENCES",
          style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Settings & Reminders",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    // Appearance / Dark Mode Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(text = "Appearance", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Choose how Stride looks—follow your device theme or lock Light / Dark mode.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThemeMode.entries.forEach { mode ->
              val icon =
                when (mode) {
                  ThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                  ThemeMode.LIGHT -> Icons.Filled.LightMode
                  ThemeMode.DARK -> Icons.Filled.DarkMode
                }
              FilterChip(
                selected = uiState.themeMode == mode,
                onClick = { onSelectThemeMode(mode) },
                leadingIcon = {
                  Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text(mode.label) },
                modifier = Modifier.weight(1f).testTag("theme_chip_${mode.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    // Push Notifications Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector =
                if (hasPermission) Icons.Filled.NotificationsActive
                else Icons.Filled.NotificationsOff,
              contentDescription = null,
              tint =
                if (hasPermission) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.tertiary,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Push Notification Reminders", style = MaterialTheme.typography.titleLarge)
              Text(
                text =
                  if (hasPermission) "Notifications are enabled for habits & deadlines"
                  else "Permission needed to display reminder notifications",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Button(
              onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("grant_notification_btn"),
            ) {
              Text("Allow Notifications")
            }
          }

          OutlinedButton(
            onClick = {
              if (!NotificationHelper.hasNotificationPermission(context) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
              ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                NotificationHelper.showTestNotification(context)
                testSentMessage = "Test notification sent! Check your notification shade."
              }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_test_notification_btn"),
          ) {
            Icon(imageVector = Icons.Filled.NotificationsActive, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Test Notification")
          }

          if (testSentMessage != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = testSentMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          if (activeHabitReminders.isNotEmpty() || activeGoalReminders.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Scheduled Reminders",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            activeHabitReminders.forEach { h ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = h.habit.title,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Daily ${DateUtils.formatTime(h.habit.reminderHour, h.habit.reminderMinute)}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            activeGoalReminders.forEach { g ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = g.title,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Due ${DateUtils.formatShortDate(g.deadlineEpochDay)}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
        }
      }
    }

    // Offline Storage Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Storage,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Column {
              Text(text = "Offline Storage", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "All habits, goals, streaks, and progress charts are stored locally on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Text(
            text =
              "${uiState.habits.size} habits • ${uiState.goals.size} goals • ${uiState.totalCompletionsLogged} check-ins",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedButton(
            onClick = { showClearDialog = true },
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
              ),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("clear_data_btn"),
          ) {
            Icon(imageVector = Icons.Filled.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reset All Local Data")
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(32.dp)) }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text("Reset all local data?") },
      text = {
        Text("This permanently deletes all habits, streak history, goals, and scheduled reminders from this device.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onClearAllData()
            showClearDialog = false
          }
        ) {
          Text("Reset", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
      },
    )
  }
}
