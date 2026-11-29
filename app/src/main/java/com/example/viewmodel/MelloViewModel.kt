package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.MelloRepository
import com.example.data.Task
import com.example.data.TaskDateFilter
import com.example.data.UiState
import com.example.util.DateUtils
import com.example.util.TaskReminderScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MelloViewModel(
    private val repository: MelloRepository,
    private val currentUserId: String
) : ViewModel() {

    val tasksState: StateFlow<UiState<List<Task>>> = repository.observeTasks(currentUserId)
        .map<List<Task>, UiState<List<Task>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing tasks", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load tasks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val habitsState: StateFlow<UiState<List<Habit>>> = repository.observeHabits(currentUserId)
        .map<List<Habit>, UiState<List<Habit>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing habits", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load habits"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val habitLogsState: StateFlow<UiState<List<HabitLog>>> = repository.observeHabitLogs(currentUserId)
        .map<List<HabitLog>, UiState<List<HabitLog>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing habit logs", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load habit logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDateFilter = MutableStateFlow(TaskDateFilter.All)
    val selectedDateFilter: StateFlow<TaskDateFilter> = _selectedDateFilter.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _selectedPriority = MutableStateFlow<String?>(null)
    val selectedPriority: StateFlow<String?> = _selectedPriority.asStateFlow()

    private val _selectedHabitEpochDay = MutableStateFlow(DateUtils.todayEpochDay())
    val selectedHabitEpochDay: StateFlow<Long> = _selectedHabitEpochDay.asStateFlow()

    private val _showInactiveHabits = MutableStateFlow(false)
    val showInactiveHabits: StateFlow<Boolean> = _showInactiveHabits.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDateFilter(filter: TaskDateFilter) {
        _selectedDateFilter.value = filter
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun setPriorityFilter(priority: String?) {
        _selectedPriority.value = if (_selectedPriority.value == priority) null else priority
    }

    fun selectHabitEpochDay(epochDay: Long) {
        _selectedHabitEpochDay.value = epochDay
    }

    fun toggleShowInactiveHabits() {
        _showInactiveHabits.value = !_showInactiveHabits.value
    }

    fun clearFeedbackMessage() {
        _feedbackMessage.value = null
    }

    fun saveTask(
        context: Context,
        existingTask: Task?,
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDateEpochDay: Long,
        dueTime: String,
        hasReminder: Boolean,
        onComplete: () -> Unit = {}
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            _feedbackMessage.value = "Please enter a task title"
            return
        }
        viewModelScope.launch {
            if (existingTask == null) {
                val result = repository.createTask(
                    title = trimmedTitle,
                    description = description,
                    category = category,
                    priority = priority,
                    dueDateEpochDay = dueDateEpochDay,
                    dueTime = dueTime,
                    hasReminder = hasReminder
                )
                result.onSuccess { newId ->
                    TaskReminderScheduler.scheduleOrCancelReminder(
                        context = context.applicationContext,
                        taskId = newId,
                        title = trimmedTitle,
                        category = category.trim().ifEmpty { "Personal" },
                        dueDateEpochDay = dueDateEpochDay,
                        dueTime = dueTime,
                        hasReminder = hasReminder,
                        isCompleted = false
                    )
                    _feedbackMessage.value = "Task added"
                    onComplete()
                }.onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not save task"
                }
            } else {
                val result = repository.updateTask(
                    taskId = existingTask.id,
                    title = trimmedTitle,
                    description = description,
                    category = category,
                    priority = priority,
                    dueDateEpochDay = dueDateEpochDay,
                    dueTime = dueTime,
                    hasReminder = hasReminder,
                    isCompleted = existingTask.isCompleted,
                    completedAtEpochMillis = existingTask.completedAtEpochMillis
                )
                result.onSuccess {
                    TaskReminderScheduler.scheduleOrCancelReminder(
                        context = context.applicationContext,
                        taskId = existingTask.id,
                        title = trimmedTitle,
                        category = category.trim().ifEmpty { "Personal" },
                        dueDateEpochDay = dueDateEpochDay,
                        dueTime = dueTime,
                        hasReminder = hasReminder,
                        isCompleted = existingTask.isCompleted
                    )
                    _feedbackMessage.value = "Task updated"
                    onComplete()
                }.onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not update task"
                }
            }
        }
    }

    fun toggleTaskCompleted(context: Context, task: Task) {
        val nextState = !task.isCompleted
        viewModelScope.launch {
            val result = repository.setTaskCompleted(task.id, nextState)
            result.onSuccess {
                TaskReminderScheduler.scheduleOrCancelReminder(
                    context = context.applicationContext,
                    taskId = task.id,
                    title = task.title,
                    category = task.category,
                    dueDateEpochDay = task.dueDateEpochDay,
                    dueTime = task.dueTime,
                    hasReminder = task.hasReminder,
                    isCompleted = nextState
                )
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not update task status"
            }
        }
    }

    fun deleteTask(context: Context, task: Task) {
        viewModelScope.launch {
            val result = repository.deleteTask(task.id)
            result.onSuccess {
                TaskReminderScheduler.scheduleOrCancelReminder(
                    context = context.applicationContext,
                    taskId = task.id,
                    title = task.title,
                    category = task.category,
                    dueDateEpochDay = task.dueDateEpochDay,
                    dueTime = task.dueTime,
                    hasReminder = false,
                    isCompleted = true
                )
                _feedbackMessage.value = "Task deleted"
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not delete task"
            }
        }
    }

    fun saveHabit(
        existingHabit: Habit?,
        title: String,
        description: String,
        color: String,
        iconName: String,
        isActive: Boolean,
        onComplete: () -> Unit = {}
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            _feedbackMessage.value = "Please enter a habit title"
            return
        }
        viewModelScope.launch {
            if (existingHabit == null) {
                val result = repository.createHabit(
                    title = trimmedTitle,
                    description = description,
                    color = color,
                    iconName = iconName,
                    isActive = isActive
                )
                result.onSuccess {
                    _feedbackMessage.value = "Habit created"
                    onComplete()
                }.onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not create habit"
                }
            } else {
                val result = repository.updateHabit(
                    habitId = existingHabit.id,
                    title = trimmedTitle,
                    description = description,
                    color = color,
                    iconName = iconName,
                    isActive = isActive
                )
                result.onSuccess {
                    _feedbackMessage.value = "Habit updated"
                    onComplete()
                }.onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Could not update habit"
                }
            }
        }
    }

    fun deleteHabit(habit: Habit, logsForHabit: List<HabitLog>) {
        viewModelScope.launch {
            val logIds = logsForHabit.map { it.id }
            val result = repository.deleteHabit(habit.id, logIds)
            result.onSuccess {
                _feedbackMessage.value = "Habit removed"
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not delete habit"
            }
        }
    }

    fun toggleHabitOnDate(habitId: String, dateYyyyMmDd: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            val result = repository.setHabitCompletedOnDate(
                habitId = habitId,
                completedOn = dateYyyyMmDd,
                shouldBeCompleted = !currentlyCompleted
            )
            result.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not update habit check-in"
            }
        }
    }

    private companion object {
        const val TAG = "MelloViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
