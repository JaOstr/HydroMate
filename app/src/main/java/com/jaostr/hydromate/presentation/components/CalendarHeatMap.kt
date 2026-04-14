package com.jaostr.hydromate.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jaostr.hydromate.domain.model.DailyStats
import com.jaostr.hydromate.presentation.theme.MissedRed
import com.jaostr.hydromate.presentation.theme.SuccessGreen
import com.jaostr.hydromate.presentation.theme.WarningOrange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarHeatMap(
    stats: Map<LocalDate, DailyStats>,
    goalMl: Int,
    month: YearMonth = YearMonth.now(),
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()

    val daysInMonth = month.lengthOfMonth()
    val firstDayOfMonth = month.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value // 1=Monday

    // Build weeks grid
    val weeks = remember(month, stats) {
        val cells = mutableListOf<LocalDate?>()
        // Pad start
        repeat(firstDayOfWeek - 1) { cells.add(null) }
        for (day in 1..daysInMonth) {
            cells.add(month.atDay(day))
        }
        // Pad end to fill last week
        while (cells.size % 7 != 0) { cells.add(null) }
        cells.chunked(7)
    }

    val dayLabels = DayOfWeek.entries.map {
        it.getDisplayName(TextStyle.NARROW, Locale.getDefault())
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = month.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) +
                        " ${month.year}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // Day headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                dayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Calendar grid
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    week.forEach { date ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (date != null) {
                                val stat = stats[date]
                                val isFuture = date.isAfter(today)

                                val bgColor = when {
                                    isFuture -> MaterialTheme.colorScheme.surface
                                    stat == null || stat.totalMl == 0 ->
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    stat.totalMl >= goalMl -> SuccessGreen.copy(alpha = 0.7f)
                                    stat.totalMl >= goalMl * 0.5f -> WarningOrange.copy(alpha = 0.6f)
                                    else -> MissedRed.copy(alpha = 0.5f)
                                }

                                val textColor = when {
                                    isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                    stat != null && stat.totalMl > 0 ->
                                        MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${date.dayOfMonth}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
