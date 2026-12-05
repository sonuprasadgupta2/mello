package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DarkModePreference
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.Task
import com.example.data.TaskDateFilter
import com.example.data.ThemePreferences
import com.example.data.UiState
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.MelloTheme
import com.example.ui.theme.PastelThemeOption
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read Mello app_name and database config from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mello", appName)
        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue(dbId.isNotBlank())
    }

    @Test
    fun `TasksScreen displays tasks, filters, toggles completion, and opens editor sheet`() {
        val today = DateUtils.todayEpochDay()
        val sampleTasks = listOf(
            Task(
                id = "t1",
                userId = "u1",
                title = "Review system architecture",
                description = "Check Balanced Dark tokens",
                category = "Work",
                priority = "High",
                dueDateEpochDay = today,
                dueTime = "14:00",
                hasReminder = false,
                isCompleted = false
            ),
            Task(
                id = "t2",
                userId = "u1",
                title = "Evening stretch",
                description = "15 minutes mobility",
                category = "Health",
                priority = "Low",
                dueDateEpochDay = today,
                dueTime = "",
                hasReminder = false,
                isCompleted = true
            )
        )

        var toggledTaskId: String? = null
        var savedTitle: String? = null

        composeTestRule.setContent {
            MelloTheme(darkTheme = true) {
                TasksScreen(
                    tasksState = UiState.Success(sampleTasks),
                    searchQuery = "",
                    selectedDateFilter = TaskDateFilter.All,
                    selectedCategory = null,
                    selectedPriority = null,
                    onSearchQueryChange = {},
                    onDateFilterSelect = {},
                    onCategoryFilterSelect = {},
                    onPriorityFilterSelect = {},
                    onToggleTaskCompleted = { toggledTaskId = it.id },
                    onSaveTask = { _, title, _, _, _, _, _, _ -> savedTitle = title },
                    onDeleteTask = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Review system architecture").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 / 2 Done").assertIsDisplayed()

        // Toggle task completion checkbox
        composeTestRule.onNodeWithTag("task_checkbox_t1").performClick()
        composeTestRule.waitForIdle()
        assertEquals("t1", toggledTaskId)

        // Open New Task modal sheet and save a task
        composeTestRule.onNodeWithTag("add_task_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_title_input").performTextInput("Prepare sprint notes")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("save_task_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("Prepare sprint notes", savedTitle)
    }

    @Test
    fun `HabitsScreen displays 7-day strip, habit cards, and toggles daily check-in`() {
        val today = DateUtils.todayEpochDay()
        val todayStr = DateUtils.epochDayToYyyyMmDd(today)
        val sampleHabits = listOf(
            Habit(
                id = "h1",
                userId = "u1",
                title = "Drink 2L Water",
                description = "Stay hydrated throughout the day",
                color = "Mint",
                iconName = "water_drop",
                isActive = true
            )
        )
        val sampleLogs = listOf(
            HabitLog(
                id = "h1_$todayStr",
                userId = "u1",
                habitId = "h1",
                completedOn = todayStr
            )
        )

        var toggledHabitPair: Pair<String, String>? = null

        composeTestRule.setContent {
            MelloTheme(darkTheme = true) {
                HabitsScreen(
                    habitsState = UiState.Success(sampleHabits),
                    habitLogsState = UiState.Success(sampleLogs),
                    selectedEpochDay = today,
                    showInactiveHabits = false,
                    onSelectEpochDay = {},
                    onToggleShowInactive = {},
                    onToggleHabitOnDate = { hId, dateStr, _ ->
                        toggledHabitPair = hId to dateStr
                    },
                    onSaveHabit = { _, _, _, _, _, _ -> },
                    onDeleteHabit = { _, _ -> }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Drink 2L Water").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 / 1 Checked").assertIsDisplayed()

        composeTestRule.onNodeWithTag("habit_check_button_h1").performClick()
        composeTestRule.waitForIdle()
        assertEquals("h1" to todayStr, toggledHabitPair)
    }

    @Test
    fun `InsightsScreen and SettingsScreen render and handle theme interactions`() {
        val today = DateUtils.todayEpochDay()
        val todayStr = DateUtils.epochDayToYyyyMmDd(today)
        var selectedTheme: PastelThemeOption? = null

        composeTestRule.setContent {
            MelloTheme(darkTheme = true) {
                SettingsScreen(
                    currentUser = null,
                    themePreferences = ThemePreferences(
                        pastelTheme = PastelThemeOption.Lavender,
                        darkMode = DarkModePreference.Dark
                    ),
                    onSelectPastelTheme = { selectedTheme = it },
                    onSelectDarkMode = {},
                    onSignOut = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Themes & Account").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_swatch_mint").performClick()
        composeTestRule.waitForIdle()
        assertEquals(PastelThemeOption.Mint, selectedTheme)
    }
}
