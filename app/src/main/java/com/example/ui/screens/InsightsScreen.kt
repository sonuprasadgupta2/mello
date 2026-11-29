package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitIconOption
import com.example.data.HabitLog
import com.example.data.Task
import com.example.data.UiState
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.PastelThemeOption
import com.example.util.DateUtils

@Composable
fun InsightsScreen(
    tasksState: UiState<List<Task>>,
    habitsState: UiState<List<Habit>>,
    habitLogsState: UiState<List<HabitLog>>,
    modifier: Modifier = Modifier
) {
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val habits = (habitsState as? UiState.Success)?.data.orEmpty()
    val habitLogs = (habitLogsState as? UiState.Success)?.data.orEmpty()
    val todayEpochDay = remember { DateUtils.todayEpochDay() }

    val logsByHabitId = remember(habitLogs) { habitLogs.groupBy { it.habitId } }
    val allCompletedDates = remember(habitLogs) { habitLogs.map { it.completedOn }.toSet() }
    val overallCurrentStreak = remember(allCompletedDates, todayEpochDay) {
        DateUtils.calculateCurrentStreak(allCompletedDates, todayEpochDay)
    }
    val overallBestStreak = remember(allCompletedDates) {
        DateUtils.calculateBestStreak(allCompletedDates)
    }

    val completedTasksCount = tasks.count { it.isCompleted }
    val totalTasksCount = tasks.size
    val taskCompletionRate = if (totalTasksCount > 0) {
        ((completedTasksCount * 100f) / totalTasksCount).toInt()
    } else 0

    val last28Days = remember(todayEpochDay) {
        (-27L..0L).map { offset -> todayEpochDay + offset }
    }
    val logsCountByDate = remember(habitLogs) {
        habitLogs.groupingBy { it.completedOn }.eachCount()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("insights_list"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Streaks & Insights",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your daily habit momentum and task completion summary",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    icon = Icons.Filled.LocalFireDepartment,
                    title = "Active Streak",
                    value = "$overallCurrentStreak days",
                    subtitle = "Consecutive check-ins",
                    pastelOption = PastelThemeOption.Peach,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Best Streak",
                    value = "$overallBestStreak days",
                    subtitle = "All-time record",
                    pastelOption = PastelThemeOption.Butter,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Habit Logs",
                    value = "${habitLogs.size}",
                    subtitle = "${habits.count { it.isActive }} active habits",
                    pastelOption = PastelThemeOption.Mint,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    icon = Icons.Filled.CheckCircle,
                    title = "Tasks Done",
                    value = "$completedTasksCount / $totalTasksCount",
                    subtitle = "$taskCompletionRate% completion rate",
                    pastelOption = PastelThemeOption.Lavender,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            HabitHeatmapCard(
                days = last28Days,
                logsCountByDate = logsCountByDate,
                activeHabitsCount = habits.count { it.isActive }.coerceAtLeast(1)
            )
        }

        item {
            HabitStreaksBreakdownCard(
                habits = habits,
                logsByHabitId = logsByHabitId,
                todayEpochDay = todayEpochDay
            )
        }

        item {
            TaskCategoryBreakdownCard(tasks = tasks)
        }
    }
}

@Composable
private fun MetricStatCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    pastelOption: PastelThemeOption,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bg = if (isDark) pastelOption.cardBgDark else pastelOption.cardBgLight
    val border = if (isDark) pastelOption.cardBorderDark else pastelOption.cardBorderLight
    val accent = if (isDark) pastelOption.cardAccentDark else pastelOption.cardAccentLight

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = modifier.border(1.dp, border, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HabitHeatmapCard(
    days: List<Long>,
    logsCountByDate: Map<String, Int>,
    activeHabitsCount: Int
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "28-Day Consistency Grid",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Darker pastel tiles indicate more habits completed that day",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            val weeks = days.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        week.forEach { dayEpoch ->
                            val dateStr = DateUtils.epochDayToYyyyMmDd(dayEpoch)
                            val count = logsCountByDate[dateStr] ?: 0
                            val intensity = (count.toFloat() / activeHabitsCount.toFloat()).coerceIn(0f, 1f)
                            val tileColor = if (count == 0) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.30f + (0.70f * intensity))
                            }
                            val textColor = if (intensity > 0.5f) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tileColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = DateUtils.dayOfMonthNumber(dayEpoch).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor,
                                    fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal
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
private fun HabitStreaksBreakdownCard(
    habits: List<Habit>,
    logsByHabitId: Map<String, List<HabitLog>>,
    todayEpochDay: Long
) {
    val isDark = LocalIsDarkTheme.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Habit Streak Leaderboard",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (habits.isEmpty()) {
                Text(
                    text = "Add a habit in the Habits tab to start tracking individual streaks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                habits.forEach { habit ->
                    val completedDates = logsByHabitId[habit.id].orEmpty().map { it.completedOn }.toSet()
                    val currentStreak = DateUtils.calculateCurrentStreak(completedDates, todayEpochDay)
                    val bestStreak = DateUtils.calculateBestStreak(completedDates)
                    val pastelOption = PastelThemeOption.fromKey(habit.color)
                    val accent = if (isDark) pastelOption.cardAccentDark else pastelOption.cardAccentLight
                    val bg = if (isDark) pastelOption.cardBgDark else pastelOption.cardBgLight
                    val iconOpt = HabitIconOption.fromKey(habit.iconName)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconOpt.icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${completedDates.size} total check-ins • Best: ${bestStreak}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accent.copy(alpha = 0.18f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentStreak}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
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
private fun TaskCategoryBreakdownCard(tasks: List<Task>) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tasks by Category",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (tasks.isEmpty()) {
                Text(
                    text = "Create tasks in the Tasks tab to see your category completion breakdown.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val grouped = tasks.groupBy { it.category.ifBlank { "Personal" } }
                grouped.entries.forEach { (category, catTasks) ->
                    val done = catTasks.count { it.isCompleted }
                    val total = catTasks.size
                    val ratio = if (total > 0) done.toFloat() / total.toFloat() else 0f

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$done / $total completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
