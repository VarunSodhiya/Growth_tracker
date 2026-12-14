package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoFontFamily
import com.example.util.DateUtils
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun rememberTickingNowMillis(): State<Long> {
  val nowState = remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(1000L)
      nowState.longValue = System.currentTimeMillis()
    }
  }
  return nowState
}

@Composable
fun DeadlineCountdownPanel(
  deadlineEpochDay: Long,
  isCompleted: Boolean,
  nowMillis: Long,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  if (isCompleted) return

  val countdown = DateUtils.computeCountdown(deadlineEpochDay, nowMillis)
  val isUrgent = !countdown.isOverdue && countdown.totalDays <= 3L

  val containerColor =
    when {
      countdown.isOverdue -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
      isUrgent -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
  val accentColor =
    when {
      countdown.isOverdue -> MaterialTheme.colorScheme.onErrorContainer
      isUrgent -> MaterialTheme.colorScheme.onTertiaryContainer
      else -> MaterialTheme.colorScheme.primary
    }

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector =
              if (countdown.isOverdue) Icons.Filled.WarningAmber else Icons.Filled.Timer,
            contentDescription = "Deadline countdown",
            tint = accentColor,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = if (countdown.isOverdue) "OVERDUE BY" else "DEADLINE COUNTDOWN",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
          )
        }
        Text(
          text = "${countdown.totalDays}d total",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(if (compact) 6.dp else 8.dp))

      val segments =
        if (countdown.months > 0L) {
          listOf(
            countdown.months to "MOS",
            countdown.days to "DAYS",
            countdown.hours to "HRS",
            countdown.minutes to "MIN",
            countdown.seconds to "SEC",
          )
        } else {
          listOf(
            countdown.days to "DAYS",
            countdown.hours to "HRS",
            countdown.minutes to "MIN",
            countdown.seconds to "SEC",
          )
        }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        segments.forEach { (value, label) ->
          CountdownUnitTile(
            value = value,
            label = label,
            highlightColor = accentColor,
            compact = compact,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun CountdownUnitTile(
  value: Long,
  label: String,
  highlightColor: androidx.compose.ui.graphics.Color,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = if (compact) 5.dp else 7.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = String.format(Locale.US, "%02d", value),
        style =
          (if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
            .copy(fontFamily = MonoFontFamily),
        fontWeight = FontWeight.Bold,
        color = highlightColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
