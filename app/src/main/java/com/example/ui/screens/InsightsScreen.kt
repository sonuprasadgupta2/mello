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
import com.example.ui.theme.LocalMelloColors
import com.example.ui.theme.PastelThemeOption
import com.example.util.DateUtils

@Composable
fun InsightsScreen(
    tasksState: UiState<List<Task>>,
    habitsState: UiState<List<Habit>>,
    habitLogsState: UiState<List<HabitLog>>,
    modifier: Modifier = Modifier
) {
    val melloColors = LocalMelloColors.current
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val habits = (habitsState as? UiState.Success)?.data.orEmpty()
    val rawHabitLogs = (habitLogsState as? UiState.Success)?.data.orEmpty()
    val validHabitIds = remember(habits) { habits.map { it.id }.toSet() }
    val habitLogs = remember(rawHabitLogs, validHabitIds) {
        if (validHabitIds.isEmpty()) rawHabitLogs else rawHabitLogs.filter { it.habitId in validHabitIds }
    }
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
            .background(melloColors.mainBackground)
            .testTag("insights_list"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Streaks & Insights",
                    style = MaterialTheme.typography.headlineMedium,
                    color = melloColors.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your daily habit momentum and task completion summary",
                    style = MaterialTheme.typography.bodyMedium,
                    color = melloColors.secondaryText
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
                    accentColor = melloColors.warning,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Best Streak",
                    value = "$overallBestStreak days",
                    subtitle = "All-time record",
                    accentColor = melloColors.primaryAccent,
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
                    accentColor = melloColors.success,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    icon = Icons.Filled.CheckCircle,
                    title = "Tasks Done",
                    value = "$completedTasksCount / $totalTasksCount",
                    subtitle = "$taskCompletionRate% completion rate",
                    accentColor = melloColors.primaryAccent,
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
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val melloColors = LocalMelloColors.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = melloColors.primaryCardBackground),
        modifier = modifier.border(1.dp, melloColors.borderColor, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(melloColors.elevatedSurfaceBackground)
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = melloColors.primaryText
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = melloColors.secondaryText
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
    val melloColors = LocalMelloColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = melloColors.primaryCardBackground),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = melloColors.borderColor,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "28-Day Consistency Grid",
                style = MaterialTheme.typography.titleLarge,
                color = melloColors.primaryText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Highlighted tiles indicate more daily rituals completed on that date",
                style = MaterialTheme.typography.bodySmall,
                color = melloColors.secondaryText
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
                                melloColors.elevatedSurfaceBackground
                            } else {
                                melloColors.primaryAccent.copy(alpha = 0.28f + (0.72f * intensity))
                            }
                            val tileBorderColor = if (count == 0) {
                                melloColors.borderColor
                            } else {
                                melloColors.primaryAccent
                            }
                            val textColor = if (intensity > 0.55f) {
                                melloColors.mainBackground
                            } else if (count > 0) {
                                melloColors.primaryText
                            } else {
                                melloColors.secondaryText
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tileColor)
                                    .border(1.dp, tileBorderColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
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
    val melloColors = LocalMelloColors.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = melloColors.primaryCardBackground),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = melloColors.borderColor,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Habit Streak Leaderboard",
                style = MaterialTheme.typography.titleLarge,
                color = melloColors.primaryText,
                fontWeight = FontWeight.Bold
            )

            if (habits.isEmpty()) {
                Text(
                    text = "Add a habit in the Habits tab to start tracking individual streaks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = melloColors.secondaryText
                )
            } else {
                habits.forEach { habit ->
                    val completedDates = logsByHabitId[habit.id].orEmpty().map { it.completedOn }.toSet()
                    val currentStreak = DateUtils.calculateCurrentStreak(completedDates, todayEpochDay)
                    val bestStreak = DateUtils.calculateBestStreak(completedDates)
                    val pastelOption = PastelThemeOption.fromKey(habit.color)
                    val accent = if (isDark) pastelOption.cardAccentDark else pastelOption.cardAccentLight
                    val iconOpt = HabitIconOption.fromKey(habit.iconName)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(melloColors.elevatedSurfaceBackground)
                            .border(1.dp, melloColors.borderColor, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(melloColors.primaryCardBackground)
                                .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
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
                                color = melloColors.primaryText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${completedDates.size} total check-ins • Best: ${bestStreak}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = melloColors.secondaryText
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = melloColors.warningContainer,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = melloColors.warning.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = melloColors.warning,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentStreak}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = melloColors.warning,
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
    val melloColors = LocalMelloColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = melloColors.primaryCardBackground),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = melloColors.borderColor,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tasks by Category",
                style = MaterialTheme.typography.titleLarge,
                color = melloColors.primaryText,
                fontWeight = FontWeight.Bold
            )

            if (tasks.isEmpty()) {
                Text(
                    text = "Create tasks in the Tasks tab to see your category completion breakdown.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = melloColors.secondaryText
                )
            } else {
                val grouped = tasks.groupBy { it.category.ifBlank { "Personal" } }
                grouped.entries.forEach { (category, catTasks) ->
                    val done = catTasks.count { it.isCompleted }
                    val total = catTasks.size
                    val ratio = if (total > 0) done.toFloat() / total.toFloat() else 0f

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall,
                                color = melloColors.primaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$done / $total completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = melloColors.secondaryText
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = if (done > 0 && done == total) melloColors.success else melloColors.primaryAccent,
                            trackColor = melloColors.elevatedSurfaceBackground,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
