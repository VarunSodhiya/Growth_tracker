package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DailyProgressPoint
import com.example.ui.theme.MonoFontFamily
import com.example.util.DateUtils
import kotlin.math.roundToInt

@Composable
fun CompletionRingCanvas(
  progress: Float,
  modifier: Modifier = Modifier,
  size: Dp = 96.dp,
  strokeWidth: Dp = 10.dp,
  centerLabel: String,
  subLabel: String? = null,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = progress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
      label = "ring_progress",
    )
  val trackColor = MaterialTheme.colorScheme.outlineVariant
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = strokeWidth.toPx()
      val diameter = this.size.minDimension - strokePx
      val topLeft = Offset(strokePx / 2f, strokePx / 2f)
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      if (animatedProgress > 0.005f) {
        val brush =
          Brush.sweepGradient(
            colors = listOf(primaryColor, secondaryColor, primaryColor),
          )
        drawArc(
          brush = brush,
          startAngle = -90f,
          sweepAngle = animatedProgress * 360f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = centerLabel,
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (subLabel != null) {
        Text(
          text = subLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun DailyProgressBarChart(
  points: List<DailyProgressPoint>,
  modifier: Modifier = Modifier,
) {
  if (points.isEmpty()) return

  var selectedIndex by remember(points.size) { mutableIntStateOf(points.lastIndex) }
  val safeIndex = selectedIndex.coerceIn(0, points.lastIndex)
  val selectedPoint = points[safeIndex]

  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val tertiary = MaterialTheme.colorScheme.tertiary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val onSurface = MaterialTheme.colorScheme.onSurface

  Column(modifier = modifier.fillMaxWidth()) {
    // Interactive detail pill
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = DateUtils.formatFullDate(selectedPoint.epochDay),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text =
            if (selectedPoint.totalDueCount == 0) {
              "No habits tracked"
            } else {
              "${selectedPoint.completedCount}/${selectedPoint.totalDueCount} • ${selectedPoint.percentage}%"
            },
          style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(176.dp)
          .pointerInput(points) {
            detectTapGestures { offset ->
              val slotWidth = size.width.toFloat() / points.size.coerceAtLeast(1)
              val tapped = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
              selectedIndex = tapped
            }
          }
    ) {
      val leftPad = 4.dp.toPx()
      val rightPad = 4.dp.toPx()
      val topPad = 12.dp.toPx()
      val bottomPad = 8.dp.toPx()
      val chartWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
      val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

      // Dotted horizontal reference lines at 0%, 50%, 100%
      val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
      listOf(0f, 0.5f, 1f).forEach { level ->
        val y = topPad + chartHeight * (1f - level)
        drawLine(
          color = gridColor,
          start = Offset(leftPad, y),
          end = Offset(size.width - rightPad, y),
          strokeWidth = 1.dp.toPx(),
          pathEffect = dashEffect,
        )
      }

      val count = points.size
      val slotWidth = chartWidth / count
      val barWidth = (slotWidth * 0.54f).coerceIn(8.dp.toPx(), 26.dp.toPx())
      val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

      val nodeCenters = mutableListOf<Offset>()

      points.forEachIndexed { index, point ->
        val centerX = leftPad + slotWidth * index + slotWidth / 2f
        val barLeft = centerX - barWidth / 2f

        // Background track bar
        drawRoundRect(
          color = trackColor.copy(alpha = 0.65f),
          topLeft = Offset(barLeft, topPad),
          size = Size(barWidth, chartHeight),
          cornerRadius = corner,
        )

        val valueHeight = (chartHeight * point.fraction).coerceAtLeast(
          if (point.fraction > 0f) barWidth else 0f
        )
        val barTop = topPad + (chartHeight - valueHeight)
        nodeCenters.add(Offset(centerX, barTop))

        if (valueHeight > 0f) {
          val barColorTop =
            when {
              point.fraction >= 0.8f -> primary
              point.fraction >= 0.45f -> secondary
              else -> tertiary
            }
          val isSelected = index == safeIndex
          val alpha = if (isSelected) 1f else 0.72f
          drawRoundRect(
            brush =
              Brush.verticalGradient(
                colors = listOf(barColorTop.copy(alpha = alpha), barColorTop.copy(alpha = alpha * 0.65f)),
                startY = barTop,
                endY = topPad + chartHeight,
              ),
            topLeft = Offset(barLeft, barTop),
            size = Size(barWidth, valueHeight),
            cornerRadius = corner,
          )
        }

        if (index == safeIndex) {
          drawRoundRect(
            color = onSurface.copy(alpha = 0.35f),
            topLeft = Offset(barLeft - 2.dp.toPx(), topPad - 2.dp.toPx()),
            size = Size(barWidth + 4.dp.toPx(), chartHeight + 4.dp.toPx()),
            cornerRadius = CornerRadius(barWidth, barWidth),
            style = Stroke(width = 1.5.dp.toPx()),
          )
        }
      }

      // Smooth trend line overlay
      if (nodeCenters.size >= 2) {
        val path = Path().apply {
          moveTo(nodeCenters.first().x, nodeCenters.first().y)
          for (i in 1 until nodeCenters.size) {
            val prev = nodeCenters[i - 1]
            val curr = nodeCenters[i]
            val midX = (prev.x + curr.x) / 2f
            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
          }
        }
        drawPath(
          path = path,
          color = onSurface.copy(alpha = 0.55f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      nodeCenters.forEachIndexed { index, center ->
        val isSelected = index == safeIndex
        drawCircle(
          color = if (isSelected) secondary else primary,
          radius = if (isSelected) 5.dp.toPx() else 3.dp.toPx(),
          center = center,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Day axis labels
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      points.forEachIndexed { index, point ->
        val showLabel = points.size <= 7 || index % 2 == 0 || index == points.lastIndex
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
          if (showLabel) {
            Text(
              text =
                if (points.size <= 7) DateUtils.formatDayShort(point.epochDay)
                else DateUtils.formatShortDate(point.epochDay).substringAfter(" "),
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
              color =
                if (index == safeIndex) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = if (index == safeIndex) FontWeight.Bold else FontWeight.Normal,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ConsistencyHeatmapGrid(
  points: List<DailyProgressPoint>,
  modifier: Modifier = Modifier,
) {
  if (points.isEmpty()) return
  var selected by remember(points.size) { mutableIntStateOf(points.lastIndex) }
  val safeSelected = selected.coerceIn(0, points.lastIndex)
  val selectedPoint = points[safeSelected]

  val primary = MaterialTheme.colorScheme.primary
  val emptyColor = MaterialTheme.colorScheme.surfaceVariant

  Column(modifier = modifier.fillMaxWidth()) {
    // 30 days arranged in 3 rows of 10 tiles
    val rows = points.chunked(10)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      rows.forEachIndexed { rowIdx, rowItems ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          rowItems.forEachIndexed { colIdx, item ->
            val absoluteIndex = rowIdx * 10 + colIdx
            val isSelected = absoluteIndex == safeSelected
            val tileColor: Color =
              when {
                item.completedCount == 0 || item.totalDueCount == 0 -> emptyColor
                item.fraction >= 1f -> primary
                item.fraction >= 0.6f -> primary.copy(alpha = 0.72f)
                item.fraction >= 0.3f -> primary.copy(alpha = 0.45f)
                else -> primary.copy(alpha = 0.25f)
              }
            Box(
              modifier =
                Modifier.weight(1f)
                  .aspectRatio(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(tileColor)
                  .clickable { selected = absoluteIndex },
              contentAlignment = Alignment.Center,
            ) {
              if (isSelected) {
                Box(
                  modifier =
                    Modifier.size(6.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .background(MaterialTheme.colorScheme.onPrimary)
                )
              }
            }
          }
          repeat(10 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text =
          "${DateUtils.formatShortDate(selectedPoint.epochDay)}: ${selectedPoint.completedCount}/${selectedPoint.totalDueCount} (${(selectedPoint.fraction * 100).roundToInt()}%)",
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Less",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        listOf(0f, 0.25f, 0.55f, 0.8f, 1f).forEach { alpha ->
          Box(
            modifier =
              Modifier.size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (alpha == 0f) emptyColor else primary.copy(alpha = alpha))
          )
        }
        Text(
          text = "More",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
