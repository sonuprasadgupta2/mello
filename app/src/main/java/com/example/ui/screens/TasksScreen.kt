package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.DefaultTaskCategories
import com.example.data.Task
import com.example.data.TaskDateFilter
import com.example.data.TaskPriorityOption
import com.example.data.UiState
import com.example.ui.theme.LocalMelloColors
import com.example.util.DateUtils
import java.util.Locale

@Composable
fun TasksScreen(
    tasksState: UiState<List<Task>>,
    searchQuery: String,
    selectedDateFilter: TaskDateFilter,
    selectedCategory: String?,
    selectedPriority: String?,
    onSearchQueryChange: (String) -> Unit,
    onDateFilterSelect: (TaskDateFilter) -> Unit,
    onCategoryFilterSelect: (String?) -> Unit,
    onPriorityFilterSelect: (String?) -> Unit,
    onToggleTaskCompleted: (Task) -> Unit,
    onSaveTask: (
        existingTask: Task?,
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDateEpochDay: Long,
        dueTime: String,
        hasReminder: Boolean
    ) -> Unit,
    onDeleteTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val melloColors = LocalMelloColors.current
    val todayEpochDay = remember { DateUtils.todayEpochDay() }
    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(melloColors.mainBackground)
    ) {
        when (tasksState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = melloColors.primaryAccent,
                        modifier = Modifier.testTag("tasks_loading_indicator")
                    )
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
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = melloColors.errorContainer),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = melloColors.error.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(18.dp)
                        )
                    ) {
                        Text(
                            text = tasksState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = melloColors.error,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is UiState.Success -> {
                val allTasks = tasksState.data
                val allCategories by remember(allTasks) {
                    derivedStateOf {
                        (DefaultTaskCategories + allTasks.map { it.category }.filter { it.isNotBlank() }).distinct()
                    }
                }

                val filteredTasks by remember(
                    allTasks,
                    searchQuery,
                    selectedDateFilter,
                    selectedCategory,
                    selectedPriority,
                    todayEpochDay
                ) {
                    derivedStateOf {
                        allTasks.filter { task ->
                            val matchesSearch = searchQuery.isBlank() ||
                                task.title.contains(searchQuery, ignoreCase = true) ||
                                task.description.contains(searchQuery, ignoreCase = true) ||
                                task.category.contains(searchQuery, ignoreCase = true)

                            val matchesDate = when (selectedDateFilter) {
                                TaskDateFilter.All -> true
                                TaskDateFilter.Today -> !task.isCompleted && (task.dueDateEpochDay == todayEpochDay || task.dueDateEpochDay == 0L)
                                TaskDateFilter.Upcoming -> !task.isCompleted && task.dueDateEpochDay > todayEpochDay
                                TaskDateFilter.Overdue -> !task.isCompleted && task.dueDateEpochDay in 1 until todayEpochDay
                                TaskDateFilter.Completed -> task.isCompleted
                            }

                            val matchesCategory = selectedCategory == null ||
                                task.category.equals(selectedCategory, ignoreCase = true)

                            val matchesPriority = selectedPriority == null ||
                                task.priority.equals(selectedPriority, ignoreCase = true)

                            matchesSearch && matchesDate && matchesCategory && matchesPriority
                        }.sortedWith(
                            compareBy<Task> { it.isCompleted }
                                .thenBy { if (it.dueDateEpochDay > 0L) it.dueDateEpochDay else Long.MAX_VALUE }
                                .thenByDescending { TaskPriorityOption.fromKey(it.priority).sortWeight }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                    }
                }

                val completedCount = allTasks.count { it.isCompleted }
                val totalCount = allTasks.size

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tasks_list"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TasksHeaderCard(
                            completedCount = completedCount,
                            totalCount = totalCount,
                            todayEpochDay = todayEpochDay
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_tasks_hint),
                                    color = melloColors.secondaryText
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search tasks",
                                    tint = melloColors.secondaryText
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = "Clear search",
                                            tint = melloColors.secondaryText
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = melloColors.primaryText,
                                unfocusedTextColor = melloColors.primaryText,
                                focusedContainerColor = melloColors.primaryCardBackground,
                                unfocusedContainerColor = melloColors.primaryCardBackground,
                                focusedBorderColor = melloColors.primaryAccent,
                                unfocusedBorderColor = melloColors.borderColor,
                                cursorColor = melloColors.primaryAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_search_input")
                        )
                    }

                    item {
                        TaskFiltersSection(
                            categories = allCategories,
                            selectedDateFilter = selectedDateFilter,
                            selectedCategory = selectedCategory,
                            selectedPriority = selectedPriority,
                            onDateFilterSelect = onDateFilterSelect,
                            onCategoryFilterSelect = onCategoryFilterSelect,
                            onPriorityFilterSelect = onPriorityFilterSelect
                        )
                    }

                    if (filteredTasks.isEmpty()) {
                        item {
                            EmptyTasksCard(
                                hasActiveFilters = searchQuery.isNotBlank() ||
                                    selectedDateFilter != TaskDateFilter.All ||
                                    selectedCategory != null ||
                                    selectedPriority != null,
                                onClearFilters = {
                                    onSearchQueryChange("")
                                    onDateFilterSelect(TaskDateFilter.All)
                                    onCategoryFilterSelect(null)
                                    onPriorityFilterSelect(null)
                                },
                                onCreateTask = {
                                    editingTask = null
                                    showTaskSheet = true
                                }
                            )
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskItemCard(
                                task = task,
                                todayEpochDay = todayEpochDay,
                                onToggleComplete = { onToggleTaskCompleted(task) },
                                onClick = {
                                    editingTask = task
                                    showTaskSheet = true
                                },
                                onDelete = { onDeleteTask(task) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingTask = null
                showTaskSheet = true
            },
            containerColor = melloColors.primaryAccent,
            contentColor = melloColors.mainBackground,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_task_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.new_task))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.new_task),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showTaskSheet) {
        val customCategories = (tasksState as? UiState.Success)?.data
            ?.map { it.category }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        TaskEditorBottomSheet(
            existingTask = editingTask,
            availableCategories = (DefaultTaskCategories + customCategories).distinct(),
            onDismiss = { showTaskSheet = false },
            onSave = { title, desc, cat, prio, dueDay, dueTime, reminder ->
                onSaveTask(editingTask, title, desc, cat, prio, dueDay, dueTime, reminder)
                showTaskSheet = false
            },
            onDelete = editingTask?.let { task ->
                {
                    onDeleteTask(task)
                    showTaskSheet = false
                }
            }
        )
    }
}

@Composable
private fun TasksHeaderCard(
    completedCount: Int,
    totalCount: Int,
    todayEpochDay: Long
) {
    val melloColors = LocalMelloColors.current
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = melloColors.primaryCardBackground
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = melloColors.borderColor,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtils.formatEpochDayFull(todayEpochDay),
                        style = MaterialTheme.typography.labelMedium,
                        color = melloColors.secondaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Daily Workspace",
                        style = MaterialTheme.typography.headlineMedium,
                        color = melloColors.primaryText,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = melloColors.elevatedSurfaceBackground,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = melloColors.borderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
                ) {
                    Text(
                        text = "$completedCount / $totalCount Done",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (completedCount > 0 && completedCount == totalCount) {
                            melloColors.success
                        } else {
                            melloColors.primaryAccent
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = if (completedCount > 0 && completedCount == totalCount) {
                    melloColors.success
                } else {
                    melloColors.primaryAccent
                },
                trackColor = melloColors.elevatedSurfaceBackground,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TaskFiltersSection(
    categories: List<String>,
    selectedDateFilter: TaskDateFilter,
    selectedCategory: String?,
    selectedPriority: String?,
    onDateFilterSelect: (TaskDateFilter) -> Unit,
    onCategoryFilterSelect: (String?) -> Unit,
    onPriorityFilterSelect: (String?) -> Unit
) {
    val melloColors = LocalMelloColors.current
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = melloColors.primaryCardBackground,
        labelColor = melloColors.secondaryText,
        selectedContainerColor = melloColors.elevatedSurfaceBackground,
        selectedLabelColor = melloColors.primaryAccent
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskDateFilter.entries.forEach { filter ->
                val isSelected = selectedDateFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { onDateFilterSelect(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = melloColors.borderColor,
                        selectedBorderColor = melloColors.primaryAccent,
                        borderWidth = 1.dp,
                        selectedBorderWidth = 1.5.dp
                    ),
                    modifier = Modifier.testTag("date_filter_${filter.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskPriorityOption.entries.forEach { prio ->
                val isSelected = selectedPriority.equals(prio.key, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onPriorityFilterSelect(prio.key) },
                    label = {
                        Text(
                            text = "${prio.label} Priority",
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = melloColors.borderColor,
                        selectedBorderColor = melloColors.primaryAccent,
                        borderWidth = 1.dp,
                        selectedBorderWidth = 1.5.dp
                    ),
                    modifier = Modifier.testTag("priority_filter_${prio.key.lowercase()}")
                )
            }
            categories.forEach { cat ->
                val isSelected = selectedCategory.equals(cat, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategoryFilterSelect(cat) },
                    label = {
                        Text(
                            text = cat,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = melloColors.borderColor,
                        selectedBorderColor = melloColors.primaryAccent,
                        borderWidth = 1.dp,
                        selectedBorderWidth = 1.5.dp
                    ),
                    modifier = Modifier.testTag("category_filter_${cat.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    task: Task,
    todayEpochDay: Long,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val melloColors = LocalMelloColors.current
    val checkScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "task_check_bounce"
    )

    val (prioBg, prioText) = when (TaskPriorityOption.fromKey(task.priority)) {
        TaskPriorityOption.High -> melloColors.errorContainer to melloColors.error
        TaskPriorityOption.Medium -> melloColors.warningContainer to melloColors.warning
        TaskPriorityOption.Low -> melloColors.successContainer to melloColors.success
    }

    val isOverdue = !task.isCompleted && task.dueDateEpochDay in 1 until todayEpochDay
    val isDueToday = !task.isCompleted && task.dueDateEpochDay == todayEpochDay

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) {
                melloColors.sidebarBackground
            } else {
                melloColors.primaryCardBackground
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = when {
                    isOverdue -> melloColors.error.copy(alpha = 0.65f)
                    task.isCompleted -> melloColors.borderColor.copy(alpha = 0.6f)
                    else -> melloColors.borderColor
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("task_item_card_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .scale(checkScale)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted) melloColors.success
                        else melloColors.elevatedSurfaceBackground
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (task.isCompleted) melloColors.success else melloColors.primaryAccent,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleComplete)
                    .testTag("task_checkbox_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Completed",
                        tint = melloColors.mainBackground,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isCompleted) {
                        melloColors.secondaryText
                    } else {
                        melloColors.primaryText
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = melloColors.secondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = melloColors.elevatedSurfaceBackground,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = melloColors.borderColor,
                            shape = RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = task.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = melloColors.primaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = prioBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = prioText.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = task.priority,
                            style = MaterialTheme.typography.labelSmall,
                            color = prioText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    if (task.dueDateEpochDay > 0L) {
                        val badgeLabel = buildString {
                            append(DateUtils.formatEpochDayBadge(task.dueDateEpochDay, todayEpochDay))
                            if (task.dueTime.isNotBlank()) {
                                append(" • ")
                                append(task.dueTime)
                            }
                        }
                        val dueBg = when {
                            isOverdue -> melloColors.errorContainer
                            isDueToday -> melloColors.warningContainer
                            else -> melloColors.elevatedSurfaceBackground
                        }
                        val dueText = when {
                            isOverdue -> melloColors.error
                            isDueToday -> melloColors.warning
                            else -> melloColors.secondaryText
                        }
                        Surface(
                            color = dueBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = if (isOverdue || isDueToday) dueText.copy(alpha = 0.35f) else melloColors.borderColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (task.hasReminder) Icons.Filled.NotificationsActive else Icons.Filled.CalendarToday,
                                    contentDescription = null,
                                    tint = dueText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = dueText,
                                    fontWeight = if (isOverdue || isDueToday) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_task_button_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.delete),
                    tint = melloColors.secondaryText
                )
            }
        }
    }
}

@Composable
private fun EmptyTasksCard(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    onCreateTask: () -> Unit
) {
    val melloColors = LocalMelloColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = melloColors.primaryCardBackground
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .border(
                width = 1.dp,
                color = melloColors.borderColor,
                shape = RoundedCornerShape(20.dp)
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
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(melloColors.elevatedSurfaceBackground)
                    .border(1.dp, melloColors.borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = melloColors.primaryAccent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (hasActiveFilters) "No matching tasks" else stringResource(R.string.empty_tasks_title),
                style = MaterialTheme.typography.titleLarge,
                color = melloColors.primaryText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasActiveFilters) {
                    "Try clearing your active search or category filters."
                } else {
                    stringResource(R.string.empty_tasks_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = melloColors.secondaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (hasActiveFilters) {
                OutlinedButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, melloColors.borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = melloColors.elevatedSurfaceBackground,
                        contentColor = melloColors.primaryText
                    )
                ) {
                    Text("Reset Filters")
                }
            } else {
                Button(
                    onClick = onCreateTask,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = melloColors.primaryAccent,
                        contentColor = melloColors.mainBackground
                    ),
                    modifier = Modifier.testTag("empty_state_add_task_button")
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.new_task),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorBottomSheet(
    existingTask: Task?,
    availableCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDateEpochDay: Long,
        dueTime: String,
        hasReminder: Boolean
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    val melloColors = LocalMelloColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existingTask) { mutableStateOf(existingTask?.title ?: "") }
    var description by remember(existingTask) { mutableStateOf(existingTask?.description ?: "") }
    var selectedCategory by remember(existingTask) { mutableStateOf(existingTask?.category ?: "Personal") }
    val initialIsCustom = existingTask != null &&
        existingTask.category.isNotBlank() &&
        DefaultTaskCategories.none { it.equals(existingTask.category, ignoreCase = true) }
    var customCategoryText by remember(existingTask) {
        mutableStateOf(if (initialIsCustom) existingTask.category else "")
    }
    var showCustomCategoryInput by remember(existingTask) { mutableStateOf(false) }
    var priority by remember(existingTask) { mutableStateOf(existingTask?.priority ?: "Medium") }
    var dueDateEpochDay by remember(existingTask) { mutableLongStateOf(existingTask?.dueDateEpochDay ?: DateUtils.todayEpochDay()) }
    var dueTime by remember(existingTask) { mutableStateOf(existingTask?.dueTime ?: "") }
    var hasReminder by remember(existingTask) { mutableStateOf(existingTask?.hasReminder ?: false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasReminder = isGranted
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = melloColors.primaryText,
        unfocusedTextColor = melloColors.primaryText,
        focusedContainerColor = melloColors.elevatedSurfaceBackground,
        unfocusedContainerColor = melloColors.elevatedSurfaceBackground,
        focusedBorderColor = melloColors.primaryAccent,
        unfocusedBorderColor = melloColors.borderColor,
        focusedLabelColor = melloColors.primaryAccent,
        unfocusedLabelColor = melloColors.secondaryText,
        focusedSupportingTextColor = melloColors.secondaryText,
        unfocusedSupportingTextColor = melloColors.secondaryText,
        cursorColor = melloColors.primaryAccent
    )

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = melloColors.elevatedSurfaceBackground,
        labelColor = melloColors.secondaryText,
        selectedContainerColor = melloColors.primaryAccent.copy(alpha = 0.18f),
        selectedLabelColor = melloColors.primaryAccent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = melloColors.primaryCardBackground,
        contentColor = melloColors.primaryText,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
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
                    text = if (existingTask == null) stringResource(R.string.new_task) else stringResource(R.string.edit_task),
                    style = MaterialTheme.typography.headlineSmall,
                    color = melloColors.primaryText,
                    fontWeight = FontWeight.Bold
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            tint = melloColors.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.delete),
                            color = melloColors.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 200) title = it },
                label = { Text("Task title *") },
                supportingText = { Text("${title.length}/200") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 1000) description = it },
                label = { Text("Notes (optional)") },
                supportingText = { Text("${description.length}/1000") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_description_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Priority",
                    style = MaterialTheme.typography.titleSmall,
                    color = melloColors.primaryText,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TaskPriorityOption.entries.forEach { option ->
                        val selected = priority.equals(option.key, ignoreCase = true)
                        val prioAccent = when (option) {
                            TaskPriorityOption.High -> melloColors.error
                            TaskPriorityOption.Medium -> melloColors.warning
                            TaskPriorityOption.Low -> melloColors.success
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { priority = option.key },
                            label = {
                                Text(
                                    text = option.label,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = melloColors.elevatedSurfaceBackground,
                                labelColor = melloColors.secondaryText,
                                selectedContainerColor = prioAccent.copy(alpha = 0.18f),
                                selectedLabelColor = prioAccent
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = melloColors.borderColor,
                                selectedBorderColor = prioAccent,
                                borderWidth = 1.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("task_priority_chip_${option.key.lowercase()}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = melloColors.primaryText,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategories.forEach { category ->
                        val isSelected = !showCustomCategoryInput && selectedCategory.equals(category, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                showCustomCategoryInput = false
                                selectedCategory = category
                            },
                            label = {
                                Text(
                                    text = category,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = melloColors.borderColor,
                                selectedBorderColor = melloColors.primaryAccent,
                                borderWidth = 1.dp,
                                selectedBorderWidth = 1.5.dp
                            )
                        )
                    }
                    FilterChip(
                        selected = showCustomCategoryInput,
                        onClick = { showCustomCategoryInput = !showCustomCategoryInput },
                        label = {
                            Text(
                                text = "+ Custom",
                                fontWeight = if (showCustomCategoryInput) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = chipColors,
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = showCustomCategoryInput,
                            borderColor = melloColors.borderColor,
                            selectedBorderColor = melloColors.primaryAccent,
                            borderWidth = 1.dp,
                            selectedBorderWidth = 1.5.dp
                        ),
                        modifier = Modifier.testTag("custom_category_chip")
                    )
                }

                AnimatedVisibility(visible = showCustomCategoryInput) {
                    OutlinedTextField(
                        value = customCategoryText,
                        onValueChange = { if (it.length <= 40) customCategoryText = it },
                        label = { Text("Custom category name (up to 40 chars)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_category_input")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Due Date & Time",
                    style = MaterialTheme.typography.titleSmall,
                    color = melloColors.primaryText,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, melloColors.borderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = melloColors.elevatedSurfaceBackground,
                            contentColor = melloColors.primaryText
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = melloColors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (dueDateEpochDay > 0L) {
                                DateUtils.formatEpochDayBadge(dueDateEpochDay)
                            } else {
                                "No Date"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        enabled = dueDateEpochDay > 0L,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, melloColors.borderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = melloColors.elevatedSurfaceBackground,
                            contentColor = melloColors.primaryText,
                            disabledContainerColor = melloColors.sidebarBackground,
                            disabledContentColor = melloColors.secondaryText
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = if (dueDateEpochDay > 0L) melloColors.primaryAccent else melloColors.secondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = dueTime.ifBlank { "Set Time" })
                    }
                }

                if (dueDateEpochDay > 0L) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                dueDateEpochDay = 0L
                                dueTime = ""
                                hasReminder = false
                            }
                        ) {
                            Text("Clear due date", color = melloColors.secondaryText)
                        }
                        if (dueTime.isNotBlank()) {
                            TextButton(onClick = { dueTime = "" }) {
                                Text("Clear time", color = melloColors.secondaryText)
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = melloColors.elevatedSurfaceBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, melloColors.borderColor, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = melloColors.primaryAccent
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Local Notification Reminder",
                                style = MaterialTheme.typography.titleSmall,
                                color = melloColors.primaryText
                            )
                            Text(
                                text = if (dueDateEpochDay <= 0L) {
                                    "Pick a due date to enable reminders"
                                } else {
                                    "Remind me on ${DateUtils.formatEpochDayBadge(dueDateEpochDay)} at ${dueTime.ifBlank { "09:00" }}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = melloColors.secondaryText
                            )
                        }
                    }
                    Switch(
                        checked = hasReminder && dueDateEpochDay > 0L,
                        enabled = dueDateEpochDay > 0L,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = melloColors.mainBackground,
                            checkedTrackColor = melloColors.primaryAccent,
                            uncheckedThumbColor = melloColors.secondaryText,
                            uncheckedTrackColor = melloColors.primaryCardBackground,
                            uncheckedBorderColor = melloColors.borderColor
                        ),
                        onCheckedChange = { wantReminder ->
                            if (wantReminder && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    hasReminder = true
                                }
                            } else {
                                hasReminder = wantReminder
                            }
                        },
                        modifier = Modifier.testTag("task_reminder_switch")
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
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, melloColors.borderColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = melloColors.elevatedSurfaceBackground,
                        contentColor = melloColors.primaryText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = {
                        val finalCategory = if (showCustomCategoryInput && customCategoryText.isNotBlank()) {
                            customCategoryText.trim()
                        } else {
                            selectedCategory
                        }
                        onSave(
                            title,
                            description,
                            finalCategory,
                            priority,
                            dueDateEpochDay,
                            dueTime,
                            hasReminder && dueDateEpochDay > 0L
                        )
                    },
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = melloColors.primaryAccent,
                        contentColor = melloColors.mainBackground,
                        disabledContainerColor = melloColors.elevatedSurfaceBackground,
                        disabledContentColor = melloColors.secondaryText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_task_button")
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = if (dueDateEpochDay > 0L) {
            DateUtils.epochDayToUtcMillis(dueDateEpochDay)
        } else {
            DateUtils.epochDayToUtcMillis(DateUtils.todayEpochDay())
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(
                containerColor = melloColors.primaryCardBackground
            ),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDateEpochDay = DateUtils.epochMillisToEpochDay(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = melloColors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel), color = melloColors.secondaryText)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = melloColors.primaryCardBackground,
                    titleContentColor = melloColors.secondaryText,
                    headlineContentColor = melloColors.primaryText,
                    weekdayContentColor = melloColors.secondaryText,
                    dayContentColor = melloColors.primaryText,
                    selectedDayContainerColor = melloColors.primaryAccent,
                    selectedDayContentColor = melloColors.mainBackground,
                    todayContentColor = melloColors.primaryAccent,
                    todayDateBorderColor = melloColors.primaryAccent
                )
            )
        }
    }

    if (showTimePicker) {
        val parts = dueTime.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val initMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = melloColors.primaryCardBackground,
            titleContentColor = melloColors.primaryText,
            textContentColor = melloColors.primaryText,
            confirmButton = {
                TextButton(
                    onClick = {
                        dueTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("OK", color = melloColors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel), color = melloColors.secondaryText)
                }
            },
            title = { Text("Select Due Time") },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = melloColors.elevatedSurfaceBackground,
                        clockDialSelectedContentColor = melloColors.mainBackground,
                        clockDialUnselectedContentColor = melloColors.primaryText,
                        selectorColor = melloColors.primaryAccent,
                        timeSelectorSelectedContainerColor = melloColors.elevatedSurfaceBackground,
                        timeSelectorUnselectedContainerColor = melloColors.sidebarBackground,
                        timeSelectorSelectedContentColor = melloColors.primaryAccent,
                        timeSelectorUnselectedContentColor = melloColors.secondaryText
                    )
                )
            }
        )
    }
}
