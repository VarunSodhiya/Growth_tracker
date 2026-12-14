package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.notifications.NotificationHelper
import com.example.ui.StrideViewModel
import com.example.ui.components.GoalEditorBottomSheet
import com.example.ui.components.HabitEditorBottomSheet
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.StrideTheme

const val ROUTE_TODAY = "today"
const val ROUTE_GOALS = "goals"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_SETTINGS = "settings"

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val navDestinations =
  listOf(
    NavDestination(ROUTE_TODAY, R.string.nav_today, Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    NavDestination(ROUTE_GOALS, R.string.nav_goals, Icons.Filled.Flag, Icons.Outlined.Flag),
    NavDestination(ROUTE_PROGRESS, R.string.nav_progress, Icons.Filled.Insights, Icons.Outlined.Insights),
    NavDestination(ROUTE_SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    NotificationHelper.ensureChannels(this)
    enableEdgeToEdge()
    setContent {
      val viewModel: StrideViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_RESUME) {
            viewModel.refreshToday()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      StrideTheme(themeMode = uiState.themeMode) {
        StrideApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun StrideApp(viewModel: StrideViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_TODAY

  var showHabitEditor by remember { mutableStateOf(false) }
  var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
  var showGoalEditor by remember { mutableStateOf(false) }
  var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            navDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_${dest.route}"),
              )
            }
          }
        }
      },
      floatingActionButton = {
        when (currentRoute) {
          ROUTE_TODAY, ROUTE_PROGRESS -> {
            ExtendedFloatingActionButton(
              onClick = {
                editingHabit = null
                showHabitEditor = true
              },
              icon = { Icon(Icons.Filled.Add, contentDescription = null) },
              text = { Text(stringResource(R.string.add_habit)) },
              shape = RoundedCornerShape(18.dp),
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_habit"),
            )
          }
          ROUTE_GOALS -> {
            ExtendedFloatingActionButton(
              onClick = {
                editingGoal = null
                showGoalEditor = true
              },
              icon = { Icon(Icons.Filled.Add, contentDescription = null) },
              text = { Text(stringResource(R.string.add_goal)) },
              shape = RoundedCornerShape(18.dp),
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("fab_add_goal"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail {
            navDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("rail_${dest.route}"),
              )
            }
          }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_TODAY,
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
          ) {
            composable(ROUTE_TODAY) {
              TodayScreen(
                uiState = uiState,
                onToggleHabitToday = { viewModel.toggleHabitToday(it) },
                onToggleHabitDay = { id, day -> viewModel.toggleHabitOnDay(id, day) },
                onAddHabit = {
                  editingHabit = null
                  showHabitEditor = true
                },
                onEditHabit = { habit ->
                  editingHabit = habit
                  showHabitEditor = true
                },
                onDeleteHabit = { viewModel.deleteHabit(it) },
                onNavigateToGoals = { navigateToTab(ROUTE_GOALS) },
                onQuickToggleTheme = { isDark -> viewModel.cycleQuickThemeMode(isDark) },
              )
            }
            composable(ROUTE_GOALS) {
              GoalsScreen(
                uiState = uiState,
                onAddGoal = {
                  editingGoal = null
                  showGoalEditor = true
                },
                onEditGoal = { goal ->
                  editingGoal = goal
                  showGoalEditor = true
                },
                onToggleGoalCompleted = { viewModel.toggleGoalCompleted(it) },
                onStepGoalProgress = { goal, delta -> viewModel.stepGoalProgress(goal, delta) },
                onDeleteGoal = { viewModel.deleteGoal(it) },
              )
            }
            composable(ROUTE_PROGRESS) {
              ProgressScreen(uiState = uiState)
            }
            composable(ROUTE_SETTINGS) {
              SettingsScreen(
                uiState = uiState,
                onSelectThemeMode = { viewModel.setThemeMode(it) },
                onClearAllData = { viewModel.clearAllData() },
              )
            }
          }
        }
      }
    }
  }

  if (showHabitEditor) {
    HabitEditorBottomSheet(
      existingHabit = editingHabit,
      onDismiss = {
        showHabitEditor = false
        editingHabit = null
      },
      onSave = { title, category, colorIndex, reminderEnabled, reminderHour, reminderMinute ->
        viewModel.saveHabit(
          existingId = editingHabit?.id ?: 0L,
          title = title,
          category = category,
          colorIndex = colorIndex,
          reminderEnabled = reminderEnabled,
          reminderHour = reminderHour,
          reminderMinute = reminderMinute,
          createdEpochDay = editingHabit?.createdEpochDay ?: uiState.todayEpochDay,
        )
        showHabitEditor = false
        editingHabit = null
      },
    )
  }

  if (showGoalEditor) {
    GoalEditorBottomSheet(
      existingGoal = editingGoal,
      onDismiss = {
        showGoalEditor = false
        editingGoal = null
      },
      onSave = { title, description, category, deadlineEpochDay, targetSteps, isLongTerm, reminderEnabled, reminderDaysBefore ->
        viewModel.saveGoal(
          existing = editingGoal,
          title = title,
          description = description,
          category = category,
          deadlineEpochDay = deadlineEpochDay,
          targetSteps = targetSteps,
          isLongTerm = isLongTerm,
          reminderEnabled = reminderEnabled,
          reminderDaysBefore = reminderDaysBefore,
        )
        showGoalEditor = false
        editingGoal = null
      },
    )
  }
}
