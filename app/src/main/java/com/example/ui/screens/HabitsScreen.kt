package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Habit
import com.example.data.HabitIconOption
import com.example.data.HabitLog
import com.example.data.UiState
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.PastelThemeOption
import com.example.util.DateUtils

@Composable
fun HabitsScreen(
    habitsState: UiState<List<Habit>>,
    habitLogsState: UiState<List<HabitLog>>,
    selectedEpochDay: Long,
    showInactiveHabits: Boolean,
    onSelectEpochDay: (Long) -> Unit,
    onToggleShowInactive: () -> Unit,
    onToggleHabitOnDate: (habitId: String, dateYyyyMmDd: String, currentlyCompleted: Boolean) -> Unit,
    onSaveHabit: (
        existingHabit: Habit?,
        title: String,
        description: String,
        color: String,
        iconName: String,
        isActive: Boolean
    ) -> Unit,
    onDeleteHabit: (Habit, List<HabitLog>) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayEpochDay = remember { DateUtils.todayEpochDay() }
    val selectedDateStr = remember(selectedEpochDay) { DateUtils.epochDayToYyyyMmDd(selectedEpochDay) }
    val sevenDayStrip = remember(todayEpochDay) {
        (-6L..0L).map { offset -> todayEpochDay + offset }
    }

    var showHabitSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        when (habitsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.testTag("habits_loading_indicator"))
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = habitsState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is UiState.Success -> {
                val allHabits = habitsState.data
                val allLogs = (habitLogsState as? UiState.Success)?.data.orEmpty()
                val logsByHabitId by remember(allLogs) {
                    derivedStateOf {
                        allLogs.groupBy { it.habitId }
                    }
                }

                val visibleHabits by remember(allHabits, showInactiveHabits) {
                    derivedStateOf {
                        allHabits
                            .filter { showInactiveHabits || it.isActive }
                            .sortedBy { it.createdAt?.seconds ?: 0L }
                    }
                }

                val completedOnSelectedDayCount = visibleHabits.count { habit ->
                    logsByHabitId[habit.id]?.any { it.completedOn == selectedDateStr } == true
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("habits_list"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SevenDayCalendarStripCard(
                            days = sevenDayStrip,
                            selectedEpochDay = selectedEpochDay,
                            todayEpochDay = todayEpochDay,
                            completedCount = completedOnSelectedDayCount,
                            totalHabitsCount = visibleHabits.size,
                            onSelectDay = onSelectEpochDay
                        )
                    }

                    if (allHabits.any { !it.isActive }) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                FilterChip(
                                    selected = showInactiveHabits,
                                    onClick = onToggleShowInactive,
                                    label = { Text(if (showInactiveHabits) "Showing Archived" else "Show Archived") },
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }

                    if (visibleHabits.isEmpty()) {
                        item {
                            EmptyHabitsCard(
                                onCreateHabit = {
                                    editingHabit = null
                                    showHabitSheet = true
                                }
                            )
                        }
                    } else {
                        items(visibleHabits, key = { it.id }) { habit ->
                            val habitLogs = logsByHabitId[habit.id].orEmpty()
                            val completedDatesSet = remember(habitLogs) {
                                habitLogs.map { it.completedOn }.toSet()
                            }
                            val isCompletedOnSelected = completedDatesSet.contains(selectedDateStr)
                            val currentStreak = remember(completedDatesSet, todayEpochDay) {
                                DateUtils.calculateCurrentStreak(completedDatesSet, todayEpochDay)
                            }

                            PastelHabitCard(
                                habit = habit,
                                sevenDayStrip = sevenDayStrip,
                                completedDatesSet = completedDatesSet,
                                selectedDateStr = selectedDateStr,
                                isCompletedOnSelected = isCompletedOnSelected,
                                currentStreak = currentStreak,
                                onToggleSelectedDate = {
                                    onToggleHabitOnDate(habit.id, selectedDateStr, isCompletedOnSelected)
                                },
                                onToggleSpecificDate = { dateStr, isDone ->
                                    onToggleHabitOnDate(habit.id, dateStr, isDone)
                                },
                                onEdit = {
                                    editingHabit = habit
                                    showHabitSheet = true
                                }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingHabit = null
                showHabitSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_habit_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.new_habit))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.new_habit),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showHabitSheet) {
        val allLogs = (habitLogsState as? UiState.Success)?.data.orEmpty()
        HabitEditorBottomSheet(
            existingHabit = editingHabit,
            onDismiss = { showHabitSheet = false },
            onSave = { title, desc, color, iconName, isActive ->
                onSaveHabit(editingHabit, title, desc, color, iconName, isActive)
                showHabitSheet = false
            },
            onDelete = editingHabit?.let { habit ->
                {
                    val logsForHabit = allLogs.filter { it.habitId == habit.id }
                    onDeleteHabit(habit, logsForHabit)
                    showHabitSheet = false
                }
            }
        )
    }
}

@Composable
private fun SevenDayCalendarStripCard(
    days: List<Long>,
    selectedEpochDay: Long,
    todayEpochDay: Long,
    completedCount: Int,
    totalHabitsCount: Int,
    onSelectDay: (Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Rituals",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DateUtils.formatEpochDayFull(selectedEpochDay),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$completedCount / $totalHabitsCount Checked",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { dayEpoch ->
                    val isSelected = dayEpoch == selectedEpochDay
                    val isToday = dayEpoch == todayEpochDay
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            )
                            .clickable { onSelectDay(dayEpoch) }
                            .padding(vertical = 10.dp)
                            .testTag("habit_day_chip_${DateUtils.epochDayToYyyyMmDd(dayEpoch)}")
                    ) {
                        Text(
                            text = DateUtils.dayOfWeekShort(dayEpoch),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = DateUtils.dayOfMonthNumber(dayEpoch).toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PastelHabitCard(
    habit: Habit,
    sevenDayStrip: List<Long>,
    completedDatesSet: Set<String>,
    selectedDateStr: String,
    isCompletedOnSelected: Boolean,
    currentStreak: Int,
    onToggleSelectedDate: () -> Unit,
    onToggleSpecificDate: (dateStr: String, currentlyCompleted: Boolean) -> Unit,
    onEdit: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val pastelOption = PastelThemeOption.fromKey(habit.color)
    val cardBg = if (isDark) pastelOption.cardBgDark else pastelOption.cardBgLight
    val cardBorder = if (isDark) pastelOption.cardBorderDark else pastelOption.cardBorderLight
    val cardAccent = if (isDark) pastelOption.cardAccentDark else pastelOption.cardAccentLight
    val iconOption = HabitIconOption.fromKey(habit.iconName)

    val checkScale by animateFloatAsState(
        targetValue = if (isCompletedOnSelected) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "habit_check_bounce"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.5.dp, color = cardBorder, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onEdit)
            .testTag("habit_card_${habit.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconOption.icon,
                        contentDescription = iconOption.label,
                        tint = cardAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (currentStreak > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cardAccent.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = cardAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${currentStreak}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cardAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (habit.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .scale(checkScale)
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isCompletedOnSelected) cardAccent
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                        )
                        .border(
                            width = 2.dp,
                            color = cardAccent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(onClick = onToggleSelectedDate)
                        .testTag("habit_check_button_${habit.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = if (isCompletedOnSelected) "Completed on $selectedDateStr" else "Mark completed",
                        tint = if (isCompletedOnSelected) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            cardAccent.copy(alpha = 0.45f)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sevenDayStrip.forEach { dayEpoch ->
                    val dateStr = DateUtils.epochDayToYyyyMmDd(dayEpoch)
                    val isDone = completedDatesSet.contains(dateStr)
                    val isSelected = dateStr == selectedDateStr
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleSpecificDate(dateStr, isDone) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = DateUtils.dayOfWeekShort(dayEpoch).take(1),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) cardAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDone) cardAccent
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = cardAccent.copy(alpha = if (isSelected) 1f else 0.45f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.size(12.dp)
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
private fun EmptyHabitsCard(onCreateHabit: () -> Unit) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SelfImprovement,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.empty_habits_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.empty_habits_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onCreateHabit,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("empty_state_add_habit_button")
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.new_habit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorBottomSheet(
    existingHabit: Habit?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        color: String,
        iconName: String,
        isActive: Boolean
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existingHabit) { mutableStateOf(existingHabit?.title ?: "") }
    var description by remember(existingHabit) { mutableStateOf(existingHabit?.description ?: "") }
    var selectedColor by remember(existingHabit) { mutableStateOf(existingHabit?.color ?: "Lavender") }
    var selectedIconName by remember(existingHabit) { mutableStateOf(existingHabit?.iconName ?: "water_drop") }
    var isActive by remember(existingHabit) { mutableStateOf(existingHabit?.isActive ?: true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingHabit == null) stringResource(R.string.new_habit) else stringResource(R.string.edit_habit),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Habit title *") },
                supportingText = { Text("${title.length}/120") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 500) description = it },
                label = { Text("Daily cue or goal (optional)") },
                supportingText = { Text("${description.length}/500") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_description_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pastel Card Color",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PastelThemeOption.entries.forEach { option ->
                        val isSelected = selectedColor.equals(option.key, ignoreCase = true)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedColor = option.key }
                                .padding(6.dp)
                                .testTag("habit_color_${option.key.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(option.cardBgLight)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.5.dp,
                                        color = if (isSelected) option.lightPrimary else option.cardBorderLight,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = option.key,
                                        tint = option.lightPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.key,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Habit Icon",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HabitIconOption.entries.forEach { iconOpt ->
                        val isSelected = selectedIconName == iconOpt.key
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedIconName = iconOpt.key }
                                .testTag("habit_icon_${iconOpt.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = iconOpt.icon,
                                    contentDescription = iconOpt.label,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = iconOpt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (existingHabit != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Habit",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Pause or archive this habit without losing your past streak history",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = {
                        onSave(title, description, selectedColor, selectedIconName, isActive)
                    },
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_habit_button")
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
