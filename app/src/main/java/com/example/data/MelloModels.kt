package com.example.data

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Task(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Personal",
    val priority: String = "Medium",
    val dueDateEpochDay: Long = 0L,
    val dueTime: String = "",
    @get:PropertyName("hasReminder")
    @PropertyName("hasReminder")
    val hasReminder: Boolean = false,
    @get:PropertyName("isCompleted")
    @PropertyName("isCompleted")
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Habit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val color: String = "Lavender",
    val iconName: String = "water_drop",
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HabitLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val habitId: String = "",
    val completedOn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class TaskPriorityOption(val key: String, val label: String, val sortWeight: Int) {
    High("High", "High", 3),
    Medium("Medium", "Medium", 2),
    Low("Low", "Low", 1);

    companion object {
        fun fromKey(key: String?): TaskPriorityOption {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: Medium
        }
    }
}

val DefaultTaskCategories = listOf("Personal", "Study", "Work", "Health", "Other")

enum class TaskDateFilter(val label: String) {
    All("All"),
    Today("Today"),
    Upcoming("Upcoming"),
    Overdue("Overdue"),
    Completed("Done")
}

enum class HabitIconOption(val key: String, val label: String, val icon: ImageVector) {
    WaterDrop("water_drop", "Hydrate", Icons.Filled.WaterDrop),
    Book("book", "Read", Icons.Filled.MenuBook),
    Fitness("fitness", "Move", Icons.Filled.FitnessCenter),
    Meditation("meditation", "Mindful", Icons.Filled.SelfImprovement),
    Sleep("sleep", "Sleep", Icons.Filled.Bedtime),
    Sun("sun", "Morning", Icons.Filled.WbSunny),
    Heart("heart", "Self-Care", Icons.Filled.Favorite),
    Music("music", "Practice", Icons.Filled.MusicNote),
    Code("code", "Create", Icons.Filled.Code),
    Leaf("leaf", "Nature", Icons.Filled.Eco),
    Sparkle("sparkle", "Focus", Icons.Filled.AutoAwesome);

    companion object {
        fun fromKey(key: String?): HabitIconOption {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: WaterDrop
        }
    }
}
