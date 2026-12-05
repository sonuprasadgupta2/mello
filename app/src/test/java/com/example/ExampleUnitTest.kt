package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.DarkModePreference
import com.example.data.HabitIconOption
import com.example.data.MelloRepository
import com.example.data.TaskPriorityOption
import com.example.data.ThemePreferences
import com.example.ui.theme.MelloDarkTokens
import com.example.ui.theme.PastelThemeOption
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `balanced dark tokens match specification exactly`() {
        assertEquals(Color(0xFF171A23), MelloDarkTokens.MainBackground)
        assertEquals(Color(0xFF1D2230), MelloDarkTokens.SidebarBackground)
        assertEquals(Color(0xFF252B38), MelloDarkTokens.PrimaryCardBackground)
        assertEquals(Color(0xFF303849), MelloDarkTokens.ElevatedSurfaceBackground)
        assertEquals(Color(0xFFF1F2F6), MelloDarkTokens.PrimaryText)
        assertEquals(Color(0xFFA1A8B8), MelloDarkTokens.SecondaryText)
        assertEquals(Color(0xFFA78BFA), MelloDarkTokens.PrimaryAccent)
        assertEquals(Color(0xFF8B70E8), MelloDarkTokens.AccentHover)
        assertEquals(Color(0xFF363D4D), MelloDarkTokens.BorderColor)
        assertEquals(Color(0xFF4ADE80), MelloDarkTokens.Success)
        assertEquals(Color(0xFFFBBF24), MelloDarkTokens.Warning)
        assertEquals(Color(0xFFF87171), MelloDarkTokens.Error)
    }

    @Test
    fun `theme preferences default to Balanced Dark and Lavender`() {
        val defaults = ThemePreferences()
        assertEquals(DarkModePreference.Dark, defaults.darkMode)
        assertEquals(PastelThemeOption.Lavender, defaults.pastelTheme)
        assertEquals(DarkModePreference.Dark, DarkModePreference.fromKey(null))
        assertEquals(PastelThemeOption.Lavender, PastelThemeOption.fromKey(null))
    }

    @Test
    fun `date utils epoch day and YYYY-MM-DD round trip`() {
        val sampleDay = 20786L // 2026-11-29
        val formatted = DateUtils.epochDayToYyyyMmDd(sampleDay)
        assertEquals("2026-11-29", formatted)
        assertTrue(formatted.matches(MelloRepository.VALID_DATE_REGEX))
        assertEquals(sampleDay, DateUtils.yyyyMmDdToEpochDay(formatted))
        assertNull(DateUtils.yyyyMmDdToEpochDay("invalid-date"))
    }

    @Test
    fun `streak calculation handles active, yesterday-bridged, and broken streaks`() {
        val today = 20786L
        val dates = setOf(
            DateUtils.epochDayToYyyyMmDd(today),
            DateUtils.epochDayToYyyyMmDd(today - 1L),
            DateUtils.epochDayToYyyyMmDd(today - 2L),
            DateUtils.epochDayToYyyyMmDd(today - 5L),
            DateUtils.epochDayToYyyyMmDd(today - 6L),
            DateUtils.epochDayToYyyyMmDd(today - 7L),
            DateUtils.epochDayToYyyyMmDd(today - 8L)
        )
        assertEquals(3, DateUtils.calculateCurrentStreak(dates, today))
        assertEquals(4, DateUtils.calculateBestStreak(dates))

        // If today is not yet checked off, streak still holds from yesterday
        val yesterdayOnly = setOf(
            DateUtils.epochDayToYyyyMmDd(today - 1L),
            DateUtils.epochDayToYyyyMmDd(today - 2L)
        )
        assertEquals(2, DateUtils.calculateCurrentStreak(yesterdayOnly, today))

        // If neither today nor yesterday is checked off, current streak is 0
        val broken = setOf(DateUtils.epochDayToYyyyMmDd(today - 3L))
        assertEquals(0, DateUtils.calculateCurrentStreak(broken, today))
        assertEquals(1, DateUtils.calculateBestStreak(broken))
    }

    @Test
    fun `priority and habit icon enums parse safely`() {
        assertEquals(TaskPriorityOption.High, TaskPriorityOption.fromKey("High"))
        assertEquals(TaskPriorityOption.Medium, TaskPriorityOption.fromKey("Unknown"))
        assertEquals(HabitIconOption.Book, HabitIconOption.fromKey("book"))
        assertEquals(HabitIconOption.WaterDrop, HabitIconOption.fromKey("invalid_icon"))
    }
}
