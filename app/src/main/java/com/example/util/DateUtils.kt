package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")
    private const val MILLIS_PER_DAY = 86_400_000L

    /**
     * Returns current local date as epoch day (days since 1970-01-01),
     * matching LocalDate.now().toEpochDay() without requiring API 26.
     */
    fun todayEpochDay(): Long {
        val localCal = Calendar.getInstance()
        val year = localCal.get(Calendar.YEAR)
        val month = localCal.get(Calendar.MONTH)
        val day = localCal.get(Calendar.DAY_OF_MONTH)
        val utcCal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            set(year, month, day, 0, 0, 0)
        }
        return utcCal.timeInMillis / MILLIS_PER_DAY
    }

    fun epochMillisToEpochDay(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(utcTimeZone).apply {
            timeInMillis = utcMillis
        }
        val year = utcCal.get(Calendar.YEAR)
        val month = utcCal.get(Calendar.MONTH)
        val day = utcCal.get(Calendar.DAY_OF_MONTH)
        val normalized = Calendar.getInstance(utcTimeZone).apply {
            clear()
            set(year, month, day, 0, 0, 0)
        }
        return normalized.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    /**
     * Formats an epoch day as YYYY-MM-DD (10 characters, matching firestore.rules regex ^[0-9]{4}-[0-9]{2}-[0-9]{2}$).
     */
    fun epochDayToYyyyMmDd(epochDay: Long): String {
        val cal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun yyyyMmDdToEpochDay(dateStr: String): Long? {
        if (!dateStr.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) return null
        val parts = dateStr.split("-")
        val year = parts[0].toIntOrNull() ?: return null
        val month = (parts[1].toIntOrNull() ?: return null) - 1
        val day = parts[2].toIntOrNull() ?: return null
        val cal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            set(year, month, day, 0, 0, 0)
        }
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    fun formatEpochDayBadge(epochDay: Long, today: Long = todayEpochDay()): String {
        if (epochDay <= 0L) return ""
        return when (epochDay) {
            today -> "Today"
            today + 1L -> "Tomorrow"
            today - 1L -> "Yesterday"
            else -> {
                val cal = Calendar.getInstance(utcTimeZone).apply {
                    clear()
                    timeInMillis = epochDay * MILLIS_PER_DAY
                }
                val sdf = SimpleDateFormat("MMM d", Locale.getDefault()).apply {
                    timeZone = utcTimeZone
                }
                sdf.format(Date(cal.timeInMillis))
            }
        }
    }

    fun formatEpochDayFull(epochDay: Long): String {
        if (epochDay <= 0L) return "No due date"
        val cal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).apply {
            timeZone = utcTimeZone
        }
        return sdf.format(Date(cal.timeInMillis))
    }

    fun dayOfWeekShort(epochDay: Long): String {
        val cal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        val sdf = SimpleDateFormat("EEE", Locale.getDefault()).apply {
            timeZone = utcTimeZone
        }
        return sdf.format(Date(cal.timeInMillis))
    }

    fun dayOfMonthNumber(epochDay: Long): Int {
        val cal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * Computes the local trigger timestamp in epoch millis for a given dueDateEpochDay and HH:mm dueTime.
     */
    fun computeReminderTriggerMillis(dueDateEpochDay: Long, dueTime: String): Long? {
        if (dueDateEpochDay <= 0L) return null
        val utcCal = Calendar.getInstance(utcTimeZone).apply {
            clear()
            timeInMillis = dueDateEpochDay * MILLIS_PER_DAY
        }
        val year = utcCal.get(Calendar.YEAR)
        val month = utcCal.get(Calendar.MONTH)
        val day = utcCal.get(Calendar.DAY_OF_MONTH)

        var hour = 9
        var minute = 0
        if (dueTime.matches(Regex("^[0-2][0-9]:[0-5][0-9]$"))) {
            val parts = dueTime.split(":")
            hour = parts[0].toIntOrNull() ?: 9
            minute = parts[1].toIntOrNull() ?: 0
        }

        val localCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    /**
     * Computes the current active streak for a set of completed YYYY-MM-DD dates.
     * A streak continues if completed today or yesterday, counting consecutive days backwards.
     */
    fun calculateCurrentStreak(completedDates: Set<String>, todayEpochDay: Long = todayEpochDay()): Int {
        if (completedDates.isEmpty()) return 0
        val todayStr = epochDayToYyyyMmDd(todayEpochDay)
        val yesterdayStr = epochDayToYyyyMmDd(todayEpochDay - 1L)

        var cursorDay = when {
            completedDates.contains(todayStr) -> todayEpochDay
            completedDates.contains(yesterdayStr) -> todayEpochDay - 1L
            else -> return 0
        }

        var streak = 0
        while (completedDates.contains(epochDayToYyyyMmDd(cursorDay))) {
            streak++
            cursorDay--
        }
        return streak
    }

    /**
     * Computes the best all-time consecutive day streak from a set of YYYY-MM-DD dates.
     */
    fun calculateBestStreak(completedDates: Set<String>): Int {
        val sortedEpochDays = completedDates
            .mapNotNull { yyyyMmDdToEpochDay(it) }
            .distinct()
            .sorted()
        if (sortedEpochDays.isEmpty()) return 0

        var best = 1
        var current = 1
        for (i in 1 until sortedEpochDays.size) {
            if (sortedEpochDays[i] == sortedEpochDays[i - 1] + 1L) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
