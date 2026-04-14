package com.jaostr.hydromate.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.presentation.theme.MissedRed
import com.jaostr.hydromate.presentation.theme.SuccessGreen
import com.jaostr.hydromate.presentation.theme.WarningOrange
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun WeeklyChart(
    stats: List<DailyStats>,
    goalMl: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "This Week",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            val onSurfaceColor = MaterialTheme.colorScheme.onSurface

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(top = 16.dp)
            ) {
                if (stats.isEmpty()) return@Canvas

                val barCount = stats.size
                val spacing = 12.dp.toPx()
                val totalSpacing = spacing * (barCount + 1)
                val barWidth = (size.width - totalSpacing) / barCount
                val maxValue = maxOf(goalMl, stats.maxOf { it.totalMl }).toFloat()
                val chartHeight = size.height - 24.dp.toPx() // room for labels

                // Goal line
                val goalY = chartHeight * (1f - goalMl / maxValue)
                drawLine(
                    color = onSurfaceColor.copy(alpha = 0.3f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(8f, 8f)
                    )
                )

                stats.forEachIndexed { index, stat ->
                    val barHeight = if (maxValue > 0) {
                        (stat.totalMl / maxValue) * chartHeight
                    } else 0f

                    val x = spacing + index * (barWidth + spacing)
                    val y = chartHeight - barHeight

                    // Bar color based on goal progress
                    val barColor = when {
                        stat.totalMl >= goalMl -> SuccessGreen
                        stat.totalMl >= goalMl * 0.5f -> WarningOrange
                        stat.totalMl > 0 -> MissedRed.copy(alpha = 0.7f)
                        else -> Color.Gray.copy(alpha = 0.3f)
                    }

                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )

                    // Day label
                    val dayLabel = stat.date.dayOfWeek
                        .getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        .take(2)
                    drawContext.canvas.nativeCanvas.drawText(
                        dayLabel,
                        x + barWidth / 2,
                        size.height,
                        android.graphics.Paint().apply {
                            color = onSurfaceColor.copy(alpha = 0.6f).hashCode()
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = 10.dp.toPx()
                        }
                    )
                }
            }
        }
    }
}
